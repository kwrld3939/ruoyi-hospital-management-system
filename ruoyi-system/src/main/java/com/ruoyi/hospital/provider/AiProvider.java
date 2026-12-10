package com.ruoyi.hospital.provider;

import java.util.List;
import com.ruoyi.hospital.domain.HospitalDepartment;
import com.ruoyi.hospital.domain.ai.AiTriageRequest;
import com.ruoyi.hospital.domain.ai.AiTriageResponse;
import com.ruoyi.hospital.domain.ai.AiVisitDraftRequest;
import com.ruoyi.hospital.domain.ai.AiVisitDraftResponse;

/**
 * AI 服务提供方接口。
 *
 * <p>业务层只依赖该接口，后续可替换 DeepSeek、OpenAI 或本地模型实现。</p>
 */
public interface AiProvider
{
    /**
     * 提供方名称。
     */
    String name();

    /**
     * 生成接诊辅助建议。
     *
     * @param request 接诊辅助请求
     * @return 接诊辅助建议
     */
    AiVisitDraftResponse generateVisitDraft(AiVisitDraftRequest request);

    /**
     * 生成导诊建议。
     *
     * @param request        导诊请求（患者ID + 主诉）
     * @param departments    可推荐的临床科室白名单
     * @param patientContext 患者上下文（年龄、性别），可为空
     * @return 导诊建议
     */
    AiTriageResponse generateTriage(AiTriageRequest request, List<HospitalDepartment> departments, String patientContext);
}
