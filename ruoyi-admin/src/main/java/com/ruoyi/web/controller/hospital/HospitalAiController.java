package com.ruoyi.web.controller.hospital;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.hospital.domain.ai.AiVisitDraftRequest;
import com.ruoyi.hospital.service.IHospitalAiService;

/**
 * AI辅助接诊Controller。
 */
@RestController
@RequestMapping("/hospital/ai")
public class HospitalAiController extends BaseController
{
    @Autowired
    private IHospitalAiService hospitalAiService;

    /**
     * 获取AI配置状态，不返回真实API Key。
     */
    @PreAuthorize("@ss.hasPermi('hospital:visit:list')")
    @GetMapping("/status")
    public AjaxResult status()
    {
        return success(hospitalAiService.getStatus());
    }

    /**
     * 生成接诊辅助建议。
     */
    @PreAuthorize("@ss.hasPermi('hospital:visit:add')")
    @Log(title = "AI辅助接诊", businessType = BusinessType.OTHER)
    @PostMapping("/visitDraft")
    public AjaxResult visitDraft(@Validated @RequestBody AiVisitDraftRequest request)
    {
        return success(hospitalAiService.generateVisitDraft(request));
    }
}
