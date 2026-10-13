package com.ruoyi.hospital.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.hospital.domain.HospitalDoctor;
import com.ruoyi.hospital.domain.HospitalRegistration;
import com.ruoyi.hospital.domain.HospitalVisitRecord;
import com.ruoyi.hospital.mapper.HospitalDoctorMapper;
import com.ruoyi.hospital.mapper.HospitalRegistrationMapper;
import com.ruoyi.hospital.mapper.HospitalVisitRecordMapper;
import com.ruoyi.hospital.service.IHospitalVisitRecordService;

/**
 * 就诊记录Service业务层处理
 *
 * @author ruoyi
 */
@Service
public class HospitalVisitRecordServiceImpl implements IHospitalVisitRecordService
{
    private static final String REGISTRATION_STATUS_BOOKED = "0";

    private static final String REGISTRATION_STATUS_VISITED = "2";

    private static final String VISIT_STATUS_DONE = "0";

    private static final Long NO_BOUND_DOCTOR_ID = -1L;

    @Autowired
    private HospitalVisitRecordMapper hospitalVisitRecordMapper;

    @Autowired
    private HospitalRegistrationMapper hospitalRegistrationMapper;

    @Autowired
    private HospitalDoctorMapper hospitalDoctorMapper;

    @Override
    public HospitalVisitRecord selectHospitalVisitRecordByVisitId(Long visitId)
    {
        HospitalVisitRecord visitRecord = hospitalVisitRecordMapper.selectHospitalVisitRecordByVisitId(visitId);
        checkDoctorDataScope(visitRecord);
        return visitRecord;
    }

    @Override
    public List<HospitalVisitRecord> selectHospitalVisitRecordList(HospitalVisitRecord hospitalVisitRecord)
    {
        if (StringUtils.isNotNull(hospitalVisitRecord)
            && Boolean.TRUE.equals(hospitalVisitRecord.getArchivedOnly())
            && !SecurityUtils.isAdmin())
        {
            throw new ServiceException("无权查看归档诊疗记录");
        }
        applyDoctorDataScope(hospitalVisitRecord);
        return hospitalVisitRecordMapper.selectHospitalVisitRecordList(hospitalVisitRecord);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertHospitalVisitRecord(HospitalVisitRecord hospitalVisitRecord)
    {
        String baseInfoError = checkVisitRecordBaseInfo(hospitalVisitRecord);
        if (StringUtils.isNotEmpty(baseInfoError))
        {
            throw new ServiceException("新增诊疗记录失败，" + baseInfoError);
        }
        if (!checkRegistrationVisitUnique(hospitalVisitRecord))
        {
            throw new ServiceException("新增诊疗记录失败，该挂号记录已有就诊记录");
        }
        fillRegistrationInfo(hospitalVisitRecord);
        hospitalVisitRecord.setVisitTime(new Date());
        hospitalVisitRecord.setStatus(VISIT_STATUS_DONE);
        int rows = hospitalVisitRecordMapper.insertHospitalVisitRecord(hospitalVisitRecord);

        HospitalRegistration registration = new HospitalRegistration();
        registration.setRegistrationId(hospitalVisitRecord.getRegistrationId());
        registration.setStatus(REGISTRATION_STATUS_VISITED);
        registration.setUpdateBy(hospitalVisitRecord.getCreateBy());
        hospitalRegistrationMapper.updateHospitalRegistration(registration);
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateHospitalVisitRecord(HospitalVisitRecord hospitalVisitRecord)
    {
        HospitalVisitRecord oldVisitRecord = hospitalVisitRecordMapper.selectHospitalVisitRecordByVisitId(hospitalVisitRecord.getVisitId());
        if (StringUtils.isNull(oldVisitRecord))
        {
            throw new RuntimeException("就诊记录不存在");
        }
        checkDoctorDataScope(oldVisitRecord);
        hospitalVisitRecord.setRegistrationId(oldVisitRecord.getRegistrationId());
        hospitalVisitRecord.setPatientId(oldVisitRecord.getPatientId());
        hospitalVisitRecord.setDepartmentId(oldVisitRecord.getDepartmentId());
        hospitalVisitRecord.setDoctorId(oldVisitRecord.getDoctorId());
        hospitalVisitRecord.setVisitTime(null);
        hospitalVisitRecord.setStatus(null);
        hospitalVisitRecord.setDelFlag(null);
        return hospitalVisitRecordMapper.updateHospitalVisitRecord(hospitalVisitRecord);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteHospitalVisitRecordByVisitIds(Long[] visitIds)
    {
        for (Long visitId : visitIds)
        {
            HospitalVisitRecord oldVisitRecord = hospitalVisitRecordMapper.selectHospitalVisitRecordByVisitId(visitId);
            if (StringUtils.isNull(oldVisitRecord))
            {
                throw new ServiceException("就诊记录不存在");
            }
            checkDoctorDataScope(oldVisitRecord);
        }
        return hospitalVisitRecordMapper.deleteHospitalVisitRecordByVisitIds(visitIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteHospitalVisitRecordByVisitId(Long visitId)
    {
        HospitalVisitRecord oldVisitRecord = hospitalVisitRecordMapper.selectHospitalVisitRecordByVisitId(visitId);
        if (StringUtils.isNull(oldVisitRecord))
        {
            throw new ServiceException("就诊记录不存在");
        }
        checkDoctorDataScope(oldVisitRecord);
        return hospitalVisitRecordMapper.deleteHospitalVisitRecordByVisitId(visitId);
    }

    @Override
    public boolean checkRegistrationVisitUnique(HospitalVisitRecord hospitalVisitRecord)
    {
        Long visitId = StringUtils.isNull(hospitalVisitRecord.getVisitId()) ? -1L : hospitalVisitRecord.getVisitId();
        hospitalVisitRecord.setStatus(VISIT_STATUS_DONE);
        HospitalVisitRecord info = hospitalVisitRecordMapper.checkRegistrationVisitUnique(hospitalVisitRecord);
        if (StringUtils.isNotNull(info) && info.getVisitId().longValue() != visitId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    @Override
    public String checkVisitRecordBaseInfo(HospitalVisitRecord hospitalVisitRecord)
    {
        HospitalRegistration registration = hospitalRegistrationMapper.selectHospitalRegistrationByRegistrationId(hospitalVisitRecord.getRegistrationId());
        if (StringUtils.isNull(registration))
        {
            return "挂号记录不存在";
        }
        if (!REGISTRATION_STATUS_BOOKED.equals(registration.getStatus()))
        {
            return "只有已预约状态的挂号记录可以生成就诊记录";
        }
        checkDoctorDataScope(registration.getDoctorId(), "无权为其他医生的预约生成就诊记录");
        return null;
    }

    private void fillRegistrationInfo(HospitalVisitRecord hospitalVisitRecord)
    {
        HospitalRegistration registration = hospitalRegistrationMapper.selectHospitalRegistrationByRegistrationId(hospitalVisitRecord.getRegistrationId());
        if (StringUtils.isNotNull(registration))
        {
            hospitalVisitRecord.setPatientId(registration.getPatientId());
            hospitalVisitRecord.setDepartmentId(registration.getDepartmentId());
            hospitalVisitRecord.setDoctorId(registration.getDoctorId());
        }
    }

    private void applyDoctorDataScope(HospitalVisitRecord hospitalVisitRecord)
    {
        if (StringUtils.isNull(hospitalVisitRecord) || SecurityUtils.isAdmin())
        {
            return;
        }
        HospitalDoctor boundDoctor = hospitalDoctorMapper.selectHospitalDoctorByUserId(SecurityUtils.getUserId());
        if (StringUtils.isNotNull(boundDoctor))
        {
            hospitalVisitRecord.setDoctorId(boundDoctor.getDoctorId());
            return;
        }
        hospitalVisitRecord.setDoctorId(NO_BOUND_DOCTOR_ID);
    }

    private void checkDoctorDataScope(HospitalVisitRecord visitRecord)
    {
        if (StringUtils.isNull(visitRecord))
        {
            return;
        }
        checkDoctorDataScope(visitRecord.getDoctorId(), "无权操作其他医生的就诊记录数据");
    }

    private void checkDoctorDataScope(Long doctorId, String message)
    {
        if (SecurityUtils.isAdmin())
        {
            return;
        }
        HospitalDoctor boundDoctor = hospitalDoctorMapper.selectHospitalDoctorByUserId(SecurityUtils.getUserId());
        if (StringUtils.isNull(boundDoctor))
        {
            throw new ServiceException("当前账号未绑定医生身份，无法访问医生业务数据");
        }
        if (!boundDoctor.getDoctorId().equals(doctorId))
        {
            throw new ServiceException(message);
        }
    }
}
