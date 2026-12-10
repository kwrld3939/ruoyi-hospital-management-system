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
import com.ruoyi.hospital.domain.ai.TriageConfirmRequest;
import com.ruoyi.hospital.service.IHospitalAiService;
import com.ruoyi.hospital.service.IHospitalTriageService;

/**
 * AI辅助接诊Controller。
 */
@RestController
@RequestMapping("/hospital/ai")
public class HospitalAiController extends BaseController
{
    @Autowired
    private IHospitalAiService hospitalAiService;

    @Autowired
    private IHospitalTriageService hospitalTriageService;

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

    /**
     * 回填实际挂号科室，用于统计导诊采纳情况。
     *
     * <p>前端在「去挂号」提交成功后调用，失败不影响挂号结果。</p>
     */
    @PreAuthorize("@ss.hasPermi('hospital:registration:add')")
    @Log(title = "AI智能导诊采纳", businessType = BusinessType.UPDATE)
    @PostMapping("/triage/confirm")
    public AjaxResult confirmTriage(@Validated @RequestBody TriageConfirmRequest request)
    {
        return toAjax(hospitalTriageService.confirmTriage(request.getTriageId(), request.getDepartmentId(),
            request.getDepartmentName()));
    }

    /**
     * 导诊效果统计：总数、采纳、未采纳、待确认、急诊提示、规则兜底、平均耗时。
     */
    @PreAuthorize("@ss.hasPermi('hospital:registration:list')")
    @GetMapping("/triage/stats")
    public AjaxResult triageStats()
    {
        return success(hospitalTriageService.getTriageStats());
    }
}
