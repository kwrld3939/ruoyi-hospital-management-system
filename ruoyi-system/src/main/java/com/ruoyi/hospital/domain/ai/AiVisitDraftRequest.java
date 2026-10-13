package com.ruoyi.hospital.domain.ai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * AI 接诊辅助请求。
 */
public class AiVisitDraftRequest
{
    /** 挂号记录ID，可用于后续校验医生数据边界 */
    @NotNull(message = "挂号记录不能为空")
    private Long registrationId;

    /** 患者主诉 */
    @NotBlank(message = "主诉不能为空")
    @Size(max = 500, message = "主诉长度不能超过500个字符")
    private String chiefComplaint;

    public Long getRegistrationId()
    {
        return registrationId;
    }

    public void setRegistrationId(Long registrationId)
    {
        this.registrationId = registrationId;
    }

    public String getChiefComplaint()
    {
        return chiefComplaint;
    }

    public void setChiefComplaint(String chiefComplaint)
    {
        this.chiefComplaint = chiefComplaint;
    }
}
