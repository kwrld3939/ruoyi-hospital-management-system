package com.ruoyi.hospital.service.impl;

import java.util.List;
import java.util.Date;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.hospital.domain.HospitalDepartment;
import com.ruoyi.hospital.domain.HospitalDoctor;
import com.ruoyi.hospital.domain.HospitalSchedule;
import com.ruoyi.hospital.mapper.HospitalDepartmentMapper;
import com.ruoyi.hospital.mapper.HospitalDoctorMapper;
import com.ruoyi.hospital.mapper.HospitalRegistrationMapper;
import com.ruoyi.hospital.mapper.HospitalScheduleMapper;
import com.ruoyi.hospital.mapper.HospitalScheduleSourceMapper;
import com.ruoyi.hospital.service.IHospitalScheduleService;

/**
 * 医生排班Service业务层处理
 *
 * @author ruoyi
 */
@Service
public class HospitalScheduleServiceImpl implements IHospitalScheduleService
{
    @Autowired
    private HospitalScheduleMapper hospitalScheduleMapper;

    @Autowired
    private HospitalDepartmentMapper hospitalDepartmentMapper;

    @Autowired
    private HospitalDoctorMapper hospitalDoctorMapper;

    @Autowired
    private HospitalScheduleSourceMapper hospitalScheduleSourceMapper;

    @Autowired
    private HospitalRegistrationMapper hospitalRegistrationMapper;

    @Override
    public HospitalSchedule selectHospitalScheduleByScheduleId(Long scheduleId)
    {
        return hospitalScheduleMapper.selectHospitalScheduleByScheduleId(scheduleId);
    }

    @Override
    public List<HospitalSchedule> selectHospitalScheduleList(HospitalSchedule hospitalSchedule)
    {
        return hospitalScheduleMapper.selectHospitalScheduleList(hospitalSchedule);
    }

    @Override
    public int insertHospitalSchedule(HospitalSchedule hospitalSchedule)
    {
        if (StringUtils.isEmpty(hospitalSchedule.getStatus()))
        {
            hospitalSchedule.setStatus(UserConstants.NORMAL);
        }
        return hospitalScheduleMapper.insertHospitalSchedule(hospitalSchedule);
    }

    @Override
    @Transactional
    public int updateHospitalSchedule(HospitalSchedule hospitalSchedule)
    {
        HospitalSchedule oldSchedule = hospitalScheduleMapper.selectHospitalScheduleByScheduleId(hospitalSchedule.getScheduleId());
        int rows = hospitalScheduleMapper.updateHospitalSchedule(hospitalSchedule);
        if (rows > 0)
        {
            syncScheduleSourceStatus(oldSchedule, hospitalSchedule);
        }
        return rows;
    }

    @Override
    public int deleteHospitalScheduleByScheduleIds(Long[] scheduleIds)
    {
        hospitalScheduleSourceMapper.deleteHospitalScheduleSourceByScheduleIds(scheduleIds);
        return hospitalScheduleMapper.deleteHospitalScheduleByScheduleIds(scheduleIds);
    }

    @Override
    public int deleteHospitalScheduleByScheduleId(Long scheduleId)
    {
        hospitalScheduleSourceMapper.deleteHospitalScheduleSourceByScheduleId(scheduleId);
        return hospitalScheduleMapper.deleteHospitalScheduleByScheduleId(scheduleId);
    }

    @Override
    @Transactional
    public int disableExpiredScheduleAndSource()
    {
        int registrationRows = hospitalRegistrationMapper.cancelExpiredBookedRegistrationsWithoutVisit();
        int sourceRows = hospitalScheduleSourceMapper.disableExpiredScheduleSources();
        int scheduleRows = hospitalScheduleMapper.disableExpiredSchedules();
        return registrationRows + sourceRows + scheduleRows;
    }

    @Override
    public boolean checkScheduleUnique(HospitalSchedule hospitalSchedule)
    {
        Long scheduleId = StringUtils.isNull(hospitalSchedule.getScheduleId()) ? -1L : hospitalSchedule.getScheduleId();
        HospitalSchedule info = hospitalScheduleMapper.checkScheduleUnique(hospitalSchedule);
        if (StringUtils.isNotNull(info) && info.getScheduleId().longValue() != scheduleId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    @Override
    public String checkScheduleBaseInfo(HospitalSchedule hospitalSchedule)
    {
        HospitalDepartment department = hospitalDepartmentMapper.selectHospitalDepartmentByDepartmentId(hospitalSchedule.getDepartmentId());
        if (StringUtils.isNull(department))
        {
            return "所属科室不存在";
        }
        if (!UserConstants.NORMAL.equals(department.getStatus()))
        {
            return "所属科室已停用";
        }

        HospitalDoctor doctor = hospitalDoctorMapper.selectHospitalDoctorByDoctorId(hospitalSchedule.getDoctorId());
        if (StringUtils.isNull(doctor))
        {
            return "出诊医生不存在";
        }
        if (!UserConstants.NORMAL.equals(doctor.getStatus()))
        {
            return "出诊医生已停用";
        }
        if (!hospitalSchedule.getDepartmentId().equals(doctor.getDepartmentId()))
        {
            return "出诊医生不属于所选科室";
        }
        return null;
    }

    private void syncScheduleSourceStatus(HospitalSchedule oldSchedule, HospitalSchedule newSchedule)
    {
        if (StringUtils.isNull(newSchedule) || StringUtils.isNull(newSchedule.getScheduleId()))
        {
            return;
        }

        String oldStatus = StringUtils.isNotNull(oldSchedule) ? oldSchedule.getStatus() : null;
        Date oldDate = StringUtils.isNotNull(oldSchedule) ? oldSchedule.getScheduleDate() : null;
        String newStatus = StringUtils.isNotEmpty(newSchedule.getStatus()) ? newSchedule.getStatus() : oldStatus;
        Date newDate = StringUtils.isNotNull(newSchedule.getScheduleDate()) ? newSchedule.getScheduleDate() : oldDate;

        boolean newAvailable = UserConstants.NORMAL.equals(newStatus) && !isBeforeToday(newDate);
        if (!newAvailable)
        {
            hospitalScheduleSourceMapper.deleteHospitalScheduleSourceByScheduleId(newSchedule.getScheduleId());
        }
        else
        {
            hospitalScheduleSourceMapper.restoreHospitalScheduleSourceByScheduleId(newSchedule.getScheduleId());
        }
    }

    private boolean isBeforeToday(Date date)
    {
        if (StringUtils.isNull(date))
        {
            return true;
        }
        return DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD, date).compareTo(DateUtils.getDate()) < 0;
    }
}
