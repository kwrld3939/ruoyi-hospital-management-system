package com.ruoyi.hospital.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.hospital.domain.HospitalPatient;
import com.ruoyi.hospital.mapper.HospitalPatientMapper;
import com.ruoyi.hospital.mapper.HospitalRegistrationMapper;
import com.ruoyi.hospital.service.IHospitalPatientService;

/**
 * 患者管理Service业务层处理
 *
 * @author ruoyi
 */
@Service
public class HospitalPatientServiceImpl implements IHospitalPatientService
{
    @Autowired
    private HospitalPatientMapper hospitalPatientMapper;

    @Autowired
    private HospitalRegistrationMapper hospitalRegistrationMapper;

    @Override
    public HospitalPatient selectHospitalPatientByPatientId(Long patientId)
    {
        return hospitalPatientMapper.selectHospitalPatientByPatientId(patientId);
    }

    @Override
    public List<HospitalPatient> selectHospitalPatientList(HospitalPatient hospitalPatient)
    {
        return hospitalPatientMapper.selectHospitalPatientList(hospitalPatient);
    }

    @Override
    public List<HospitalPatient> selectArchivedHospitalPatientList(HospitalPatient hospitalPatient)
    {
        return hospitalPatientMapper.selectArchivedHospitalPatientList(hospitalPatient);
    }

    @Override
    public int insertHospitalPatient(HospitalPatient hospitalPatient)
    {
        if (StringUtils.isEmpty(hospitalPatient.getStatus()))
        {
            hospitalPatient.setStatus(UserConstants.NORMAL);
        }
        return hospitalPatientMapper.insertHospitalPatient(hospitalPatient);
    }

    @Override
    public int updateHospitalPatient(HospitalPatient hospitalPatient)
    {
        hospitalPatient.setDelFlag(null);
        return hospitalPatientMapper.updateHospitalPatient(hospitalPatient);
    }

    @Override
    public int deleteHospitalPatientByPatientIds(Long[] patientIds)
    {
        for (Long patientId : patientIds)
        {
            checkPatientCanStopOrArchive(patientId, "停用");
        }
        return hospitalPatientMapper.deleteHospitalPatientByPatientIds(patientIds);
    }

    @Override
    public int deleteHospitalPatientByPatientId(Long patientId)
    {
        checkPatientCanStopOrArchive(patientId, "停用");
        return hospitalPatientMapper.deleteHospitalPatientByPatientId(patientId);
    }

    @Override
    public int archiveHospitalPatientByPatientIds(Long[] patientIds)
    {
        int rows = 0;
        for (Long patientId : patientIds)
        {
            checkPatientCanStopOrArchive(patientId, "归档");
            rows += hospitalPatientMapper.archiveHospitalPatientByPatientId(patientId);
        }
        return rows;
    }

    @Override
    public int restoreHospitalPatientByPatientIds(Long[] patientIds)
    {
        int rows = 0;
        for (Long patientId : patientIds)
        {
            rows += hospitalPatientMapper.restoreHospitalPatientByPatientId(patientId);
        }
        return rows;
    }

    @Override
    public boolean checkPatientCodeUnique(HospitalPatient hospitalPatient)
    {
        Long patientId = StringUtils.isNull(hospitalPatient.getPatientId()) ? -1L : hospitalPatient.getPatientId();
        HospitalPatient info = hospitalPatientMapper.checkPatientCodeUnique(hospitalPatient.getPatientCode());
        if (StringUtils.isNotNull(info) && info.getPatientId().longValue() != patientId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    @Override
    public boolean checkIdCardUnique(HospitalPatient hospitalPatient)
    {
        if (StringUtils.isEmpty(hospitalPatient.getIdCard()))
        {
            return UserConstants.UNIQUE;
        }
        Long patientId = StringUtils.isNull(hospitalPatient.getPatientId()) ? -1L : hospitalPatient.getPatientId();
        HospitalPatient info = hospitalPatientMapper.checkIdCardUnique(hospitalPatient.getIdCard());
        if (StringUtils.isNotNull(info) && info.getPatientId().longValue() != patientId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    private void checkPatientCanStopOrArchive(Long patientId, String action)
    {
        if (hospitalRegistrationMapper.countBookedRegistrationByPatientId(patientId) > 0)
        {
            throw new ServiceException("患者存在未完成预约，不能" + action);
        }
    }

}
