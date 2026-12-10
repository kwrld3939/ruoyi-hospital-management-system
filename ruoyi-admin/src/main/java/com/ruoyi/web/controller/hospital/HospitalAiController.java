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
import com.ruoyi.hospital.domain.ai.AiTriageRequest;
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

    /**
     * 智能导诊：根据患者年龄、性别与主诉推荐科室。
     *
     * <p>入口在预约挂号页，权限沿用「新增挂号」，不单独建菜单。</p>
     */
    @PreAuthorize("@ss.hasPermi('hospital:registration:add')")
    @Log(title = "AI智能导诊", businessType = BusinessType.OTHER)
    @PostMapping("/triage")
    public AjaxResult triage(@Validated @RequestBody AiTriageRequest request)
    {
        return success(hospitalAiService.generateTriage(request));
    }
}
