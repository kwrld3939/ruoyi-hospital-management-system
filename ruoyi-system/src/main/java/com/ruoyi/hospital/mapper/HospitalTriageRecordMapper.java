package com.ruoyi.hospital.mapper;

import java.util.Map;
import com.ruoyi.hospital.domain.HospitalTriageRecord;

/**
 * AI智能导诊记录Mapper接口
 *
 * @author ruoyi
 */
public interface HospitalTriageRecordMapper
{
    /**
     * 新增导诊记录
     */
    public int insertHospitalTriageRecord(HospitalTriageRecord record);

    /**
     * 确认实际挂号科室并回填采纳情况
     */
    public int confirmHospitalTriageRecord(HospitalTriageRecord record);

    /**
     * 导诊效果统计
     */
    public Map<String, Object> selectHospitalTriageStats();
}
