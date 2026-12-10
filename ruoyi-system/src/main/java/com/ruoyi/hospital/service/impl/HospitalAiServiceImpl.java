package com.ruoyi.hospital.service.impl;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.hospital.config.HospitalAiProperties;
import com.ruoyi.hospital.domain.HospitalDepartment;
import com.ruoyi.hospital.domain.HospitalPatient;
import com.ruoyi.hospital.domain.HospitalRegistration;
import com.ruoyi.hospital.domain.HospitalTriageRecord;
import com.ruoyi.hospital.domain.ai.AiTriageRequest;
import com.ruoyi.hospital.domain.ai.AiTriageResponse;
import com.ruoyi.hospital.domain.ai.AiTriageResponse.DepartmentRecommendation;
import com.ruoyi.hospital.domain.ai.AiVisitDraftRequest;
import com.ruoyi.hospital.domain.ai.AiVisitDraftResponse;
import com.ruoyi.hospital.domain.ai.HospitalAiStatus;
import com.ruoyi.hospital.provider.AiProvider;
import com.ruoyi.hospital.service.IHospitalAiService;
import com.ruoyi.hospital.service.IHospitalDepartmentService;
import com.ruoyi.hospital.service.IHospitalPatientService;
import com.ruoyi.hospital.service.IHospitalRegistrationService;
import com.ruoyi.hospital.service.IHospitalTriageService;
import com.ruoyi.hospital.support.TriageRuleEngine;

/**
 * 医院 AI 服务实现。
 */
@Service
public class HospitalAiServiceImpl implements IHospitalAiService
{
    private static final Logger log = LoggerFactory.getLogger(HospitalAiServiceImpl.class);

    private static final String REGISTRATION_STATUS_BOOKED = "0";

    /** 导诊只从正常状态的临床科室中推荐 */
    private static final String DEPARTMENT_STATUS_NORMAL = "0";

    private static final String DEPARTMENT_TYPE_CLINICAL = "临床科室";

    /** 导诊最多展示的科室数 */
    private static final int MAX_TRIAGE_DEPARTMENTS = 2;

    @Autowired
    private HospitalAiProperties aiProperties;

    @Autowired
    private AiProvider aiProvider;

    @Autowired
    private IHospitalRegistrationService hospitalRegistrationService;

    @Autowired
    private IHospitalDepartmentService hospitalDepartmentService;

    @Autowired
    private IHospitalPatientService hospitalPatientService;

    @Autowired
    private IHospitalTriageService hospitalTriageService;

    @Override
    public HospitalAiStatus getStatus()
    {
        HospitalAiStatus status = new HospitalAiStatus();
        status.setEnabled(Boolean.TRUE.equals(aiProperties.getEnabled()));
        status.setProvider(aiProperties.getProvider());
        status.setBaseUrl(aiProperties.getBaseUrl());
        status.setModel(aiProperties.getModel());
        status.setApiKeyConfigured(StringUtils.isNotBlank(aiProperties.getApiKey()));
        return status;
    }

    @Override
    public AiVisitDraftResponse generateVisitDraft(AiVisitDraftRequest request)
    {
        HospitalRegistration registration = hospitalRegistrationService
            .selectHospitalRegistrationByRegistrationId(request.getRegistrationId());
        if (StringUtils.isNull(registration))
        {
            throw new ServiceException("AI辅助生成失败，挂号记录不存在或无权访问");
        }
        if (!REGISTRATION_STATUS_BOOKED.equals(registration.getStatus()))
        {
            throw new ServiceException("AI辅助生成失败，只有已预约状态的挂号记录可以接诊");
        }
        if (!Boolean.TRUE.equals(aiProperties.getEnabled()))
        {
            throw new ServiceException("AI辅助功能未启用");
        }
        if (StringUtils.isBlank(aiProperties.getApiKey()))
        {
            throw new ServiceException("真实大模型API Key未配置，请先设置环境变量HOSPITAL_AI_API_KEY");
        }
        return aiProvider.generateVisitDraft(request);
    }

    @Override
    public AiTriageResponse generateTriage(AiTriageRequest request)
    {
        if (!Boolean.TRUE.equals(aiProperties.getEnabled()))
        {
            throw new ServiceException("AI辅助功能未启用");
        }
        if (StringUtils.isBlank(aiProperties.getApiKey()))
        {
            throw new ServiceException("真实大模型API Key未配置，请先设置环境变量HOSPITAL_AI_API_KEY");
        }

        String patientContext = buildPatientContext(request.getPatientId());
        List<HospitalDepartment> departments = loadClinicalDepartments();
        if (departments.isEmpty())
        {
            throw new ServiceException("暂无可用临床科室，请先在科室管理中维护科室");
        }

        long startedAt = System.currentTimeMillis();
        AiTriageResponse response;
        // 急危重症前置判断：命中红旗症状不调用大模型
        if (TriageRuleEngine.isEmergency(request.getChiefComplaint()))
        {
            response = TriageRuleEngine.emergency(departments);
        }
        else
        {
            response = generateByModelOrFallback(request, departments, patientContext);
        }

        recordTriage(request, response, System.currentTimeMillis() - startedAt);
        return response;
    }

    /**
     * 优先调用大模型；超时、异常或输出非法时退回关键词规则。
     */
    private AiTriageResponse generateByModelOrFallback(AiTriageRequest request, List<HospitalDepartment> departments,
            String patientContext)
    {
        try
        {
            AiTriageResponse response = aiProvider.generateTriage(request, departments, patientContext);
            List<DepartmentRecommendation> filtered = filterByWhitelist(response.getDepartments(), departments);
            if (filtered.isEmpty())
            {
                throw new ServiceException("大模型未返回有效科室");
            }
            response.setDepartments(filtered);
            response.setFallbackUsed(Boolean.FALSE);
            if (StringUtils.isBlank(response.getRiskWarning()))
            {
                response.setRiskWarning(AiTriageResponse.DEFAULT_RISK_WARNING);
            }
            return response;
        }
        catch (Exception e)
        {
            log.warn("智能导诊调用失败，使用关键词规则兜底：{}", e.getMessage());
            AiTriageResponse fallback = TriageRuleEngine.fallback(request.getChiefComplaint(), departments);
            fallback.setFallbackUsed(Boolean.TRUE);
            return fallback;
        }
    }

    /**
     * 写入导诊记录，失败不阻断导诊结果返回。
     */
    private void recordTriage(AiTriageRequest request, AiTriageResponse response, long durationMs)
    {
        try
        {
            HospitalTriageRecord record = hospitalTriageService.recordTriage(request.getPatientId(),
                request.getChiefComplaint(), response, durationMs);
            if (record != null)
            {
                response.setTriageId(record.getTriageId());
            }
        }
        catch (Exception e)
        {
            log.warn("导诊记录写入失败，不影响本次导诊结果：{}", e.getMessage());
        }
    }

    /**
     * 组装患者上下文（年龄、性别），供大模型判断儿科、妇科等方向。
     */
    private String buildPatientContext(Long patientId)
    {
        HospitalPatient patient = hospitalPatientService.selectHospitalPatientByPatientId(patientId);
        if (StringUtils.isNull(patient))
        {
            throw new ServiceException("患者不存在，请先在患者管理中建档");
        }
        List<String> parts = new ArrayList<>();
        String genderText = genderText(patient.getGender());
        if (StringUtils.isNotBlank(genderText))
        {
            parts.add("性别" + genderText);
        }
        Integer age = calcAge(patient.getBirthDate());
        if (age != null)
        {
            parts.add("年龄" + age + "岁");
        }
        return String.join("，", parts);
    }

    private String genderText(String gender)
    {
        if ("0".equals(gender))
        {
            return "男";
        }
        if ("1".equals(gender))
        {
            return "女";
        }
        return null;
    }

    private Integer calcAge(Date birthDate)
    {
        if (birthDate == null)
        {
            return null;
        }
        LocalDate birth;
        if (birthDate instanceof java.sql.Date)
        {
            birth = ((java.sql.Date) birthDate).toLocalDate();
        }
        else
        {
            birth = birthDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        LocalDate today = LocalDate.now();
        if (birth.isAfter(today))
        {
            return null;
        }
        int age = Period.between(birth, today).getYears();
        return age >= 0 && age <= 150 ? age : null;
    }

    /**
     * 导诊候选科室：正常状态、未删除、类型为临床科室。
     */
    private List<HospitalDepartment> loadClinicalDepartments()
    {
        HospitalDepartment query = new HospitalDepartment();
        query.setStatus(DEPARTMENT_STATUS_NORMAL);
        query.setDepartmentType(DEPARTMENT_TYPE_CLINICAL);
        List<HospitalDepartment> departments = hospitalDepartmentService.selectHospitalDepartmentList(query);
        return departments == null ? new ArrayList<>() : departments;
    }

    /**
     * 只保留科室字典中存在的推荐项，避免模型编造科室。
     */
    private List<DepartmentRecommendation> filterByWhitelist(List<DepartmentRecommendation> recommendations,
            List<HospitalDepartment> departments)
    {
        List<DepartmentRecommendation> result = new ArrayList<>();
        if (recommendations == null)
        {
            return result;
        }
        for (DepartmentRecommendation recommendation : recommendations)
        {
            if (result.size() >= MAX_TRIAGE_DEPARTMENTS)
            {
                break;
            }
            if (recommendation == null)
            {
                continue;
            }
            HospitalDepartment matched = matchDepartment(recommendation, departments);
            if (matched == null || containsDepartment(result, matched.getDepartmentId()))
            {
                continue;
            }
            recommendation.setDepartmentId(matched.getDepartmentId());
            recommendation.setDepartmentName(matched.getDepartmentName());
            result.add(recommendation);
        }
        return result;
    }

    private HospitalDepartment matchDepartment(DepartmentRecommendation recommendation, List<HospitalDepartment> departments)
    {
        if (recommendation.getDepartmentId() != null)
        {
            for (HospitalDepartment department : departments)
            {
                if (department.getDepartmentId().equals(recommendation.getDepartmentId()))
                {
                    return department;
                }
            }
        }
        String name = StringUtils.trim(recommendation.getDepartmentName());
        if (StringUtils.isBlank(name))
        {
            return null;
        }
        for (HospitalDepartment department : departments)
        {
            if (name.equals(StringUtils.trim(department.getDepartmentName())))
            {
                return department;
            }
        }
        return null;
    }

    private boolean containsDepartment(List<DepartmentRecommendation> recommendations, Long departmentId)
    {
        for (DepartmentRecommendation recommendation : recommendations)
        {
            if (departmentId.equals(recommendation.getDepartmentId()))
            {
                return true;
            }
        }
        return false;
    }
}
