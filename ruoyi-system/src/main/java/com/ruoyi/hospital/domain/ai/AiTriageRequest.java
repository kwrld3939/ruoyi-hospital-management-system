package com.ruoyi.hospital.domain.ai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * AI 智能导诊请求。
 *
 * <p>年龄、性别不接收前端传值，由服务端按患者档案补齐。</p>
 */
public class AiTriageRequest
{
    /** 患者ID */
    @NotNull(message = "患者不能为空")
    private Long patientId;

    /** 主诉 */
    @NotBlank(message = "主诉不能为空")
    @Size(max = 500, message = "主诉长度不能超过500个字符")
    private String chiefComplaint;

    public Long getPatientId()
    {
        return patientId;
    }

    public void setPatientId(Long patientId)
    {
        this.patientId = patientId;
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
