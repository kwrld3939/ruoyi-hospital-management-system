package com.ruoyi.hospital.service;

import com.ruoyi.hospital.domain.ai.AiTriageRequest;
import com.ruoyi.hospital.domain.ai.AiTriageResponse;
import com.ruoyi.hospital.domain.ai.AiVisitDraftRequest;
import com.ruoyi.hospital.domain.ai.AiVisitDraftResponse;
import com.ruoyi.hospital.domain.ai.HospitalAiStatus;

/**
 * 医院 AI 服务接口。
 */
public interface IHospitalAiService
{
    /**
     * 获取 AI 配置状态，不返回真实 API Key。
     */
    HospitalAiStatus getStatus();

    /**
     * 生成接诊辅助建议。
     */
    AiVisitDraftResponse generateVisitDraft(AiVisitDraftRequest request);

    /**
     * 智能导诊：根据患者年龄、性别与主诉推荐科室。
     */
    AiTriageResponse generateTriage(AiTriageRequest request);
}
