package com.ruoyi.hospital.provider;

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
}
