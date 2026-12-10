package com.ruoyi.hospital.service;

import java.util.Map;
import com.ruoyi.hospital.domain.HospitalTriageRecord;
import com.ruoyi.hospital.domain.ai.AiTriageResponse;

/**
 * AI智能导诊记录服务接口
 *
 * @author ruoyi
 */
public interface IHospitalTriageService
{
    /**
     * 记录一次导诊（推荐结果与耗时）
     *
     * @param patientId      患者ID
     * @param chiefComplaint 主诉
     * @param response       导诊结果
     * @param durationMs     处理耗时（毫秒）
     * @return 已落库的记录（含自增ID）
     */
    public HospitalTriageRecord recordTriage(Long patientId, String chiefComplaint, AiTriageResponse response, long durationMs);

    /**
     * 回填实际挂号科室，并判定是否采纳推荐
     *
     * @param triageId       导诊记录ID
     * @param departmentId   实际挂号科室ID
     * @param departmentName 实际挂号科室名称
     * @return 影响行数
     */
    public int confirmTriage(Long triageId, Long departmentId, String departmentName);

    /**
     * 导诊统计：总数、采纳数、未采纳数、待确认数、急诊数、兜底数、平均耗时
     */
    public Map<String, Object> getTriageStats();
}
