package com.ruoyi.hospital.service.impl;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.hospital.domain.HospitalTriageRecord;
import com.ruoyi.hospital.domain.ai.AiTriageResponse;
import com.ruoyi.hospital.domain.ai.AiTriageResponse.DepartmentRecommendation;
import com.ruoyi.hospital.mapper.HospitalTriageRecordMapper;
import com.ruoyi.hospital.service.IHospitalTriageService;

/**
 * AI智能导诊记录服务实现
 *
 * @author ruoyi
 */
@Service
public class HospitalTriageServiceImpl implements IHospitalTriageService
{
    /** 主诉入库长度上限，与请求校验保持一致 */
    private static final int CHIEF_COMPLAINT_MAX_LENGTH = 500;

    @Autowired
    private HospitalTriageRecordMapper hospitalTriageRecordMapper;

    @Override
    public HospitalTriageRecord recordTriage(Long patientId, String chiefComplaint, AiTriageResponse response, long durationMs)
    {
        HospitalTriageRecord record = new HospitalTriageRecord();
        record.setPatientId(patientId);
        record.setChiefComplaint(StringUtils.substring(chiefComplaint, 0, CHIEF_COMPLAINT_MAX_LENGTH));

        List<DepartmentRecommendation> departments = response == null ? null : response.getDepartments();
        if (departments != null && !departments.isEmpty() && departments.get(0) != null)
        {
            DepartmentRecommendation first = departments.get(0);
            record.setRecommendedDepartmentId(first.getDepartmentId());
            record.setRecommendedDepartmentName(first.getDepartmentName());
        }

        record.setAdopted("0");
        record.setEmergency(Boolean.TRUE.equals(response == null ? null : response.getEmergency()) ? "1" : "0");
        record.setFallbackUsed(Boolean.TRUE.equals(response == null ? null : response.getFallbackUsed()) ? "1" : "0");
        record.setDurationMs(durationMs > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) durationMs);
        fillOperator(record);

        hospitalTriageRecordMapper.insertHospitalTriageRecord(record);
        return record;
    }

    @Override
    public int confirmTriage(Long triageId, Long departmentId, String departmentName)
    {
        HospitalTriageRecord record = new HospitalTriageRecord();
        record.setTriageId(triageId);
        record.setActualDepartmentId(departmentId);
        record.setActualDepartmentName(departmentName);
        return hospitalTriageRecordMapper.confirmHospitalTriageRecord(record);
    }

    @Override
    public Map<String, Object> getTriageStats()
    {
        return hospitalTriageRecordMapper.selectHospitalTriageStats();
    }

    /**
     * 记录操作人，用于统计各分诊/挂号人员的导诊使用情况
     */
    private void fillOperator(HospitalTriageRecord record)
    {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null || loginUser.getUser() == null)
        {
            return;
        }
        record.setOperatorId(loginUser.getUserId());
        String nickName = loginUser.getUser().getNickName();
        record.setOperatorName(StringUtils.isNotBlank(nickName) ? nickName : loginUser.getUsername());
    }
}
