package com.ruoyi.hospital.domain;

import java.io.Serializable;
import java.util.Date;

/**
 * AI智能导诊记录对象 hospital_triage_record
 *
 * @author ruoyi
 */
public class HospitalTriageRecord implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 导诊记录ID */
    private Long triageId;

    /** 患者ID */
    private Long patientId;

    /** 主诉 */
    private String chiefComplaint;

    /** 推荐科室ID */
    private Long recommendedDepartmentId;

    /** 推荐科室名称 */
    private String recommendedDepartmentName;

    /** 实际挂号科室ID */
    private Long actualDepartmentId;

    /** 实际挂号科室名称 */
    private String actualDepartmentName;

    /** 采纳情况（0待确认 1采纳 2未采纳） */
    private String adopted;

    /** 是否急危重症提示（0否 1是） */
    private String emergency;

    /** 是否规则兜底（0否 1是） */
    private String fallbackUsed;

    /** 模型响应耗时（毫秒） */
    private Integer durationMs;

    /** 操作人用户ID */
    private Long operatorId;

    /** 操作人姓名 */
    private String operatorName;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    public Long getTriageId()
    {
        return triageId;
    }

    public void setTriageId(Long triageId)
    {
        this.triageId = triageId;
    }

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

    public Long getRecommendedDepartmentId()
    {
        return recommendedDepartmentId;
    }

    public void setRecommendedDepartmentId(Long recommendedDepartmentId)
    {
        this.recommendedDepartmentId = recommendedDepartmentId;
    }

    public String getRecommendedDepartmentName()
    {
        return recommendedDepartmentName;
    }

    public void setRecommendedDepartmentName(String recommendedDepartmentName)
    {
        this.recommendedDepartmentName = recommendedDepartmentName;
    }

    public Long getActualDepartmentId()
    {
        return actualDepartmentId;
    }

    public void setActualDepartmentId(Long actualDepartmentId)
    {
        this.actualDepartmentId = actualDepartmentId;
    }

    public String getActualDepartmentName()
    {
        return actualDepartmentName;
    }

    public void setActualDepartmentName(String actualDepartmentName)
    {
        this.actualDepartmentName = actualDepartmentName;
    }

    public String getAdopted()
    {
        return adopted;
    }

    public void setAdopted(String adopted)
    {
        this.adopted = adopted;
    }

    public String getEmergency()
    {
        return emergency;
    }

    public void setEmergency(String emergency)
    {
        this.emergency = emergency;
    }

    public String getFallbackUsed()
    {
        return fallbackUsed;
    }

    public void setFallbackUsed(String fallbackUsed)
    {
        this.fallbackUsed = fallbackUsed;
    }

    public Integer getDurationMs()
    {
        return durationMs;
    }

    public void setDurationMs(Integer durationMs)
    {
        this.durationMs = durationMs;
    }

    public Long getOperatorId()
    {
        return operatorId;
    }

    public void setOperatorId(Long operatorId)
    {
        this.operatorId = operatorId;
    }

    public String getOperatorName()
    {
        return operatorName;
    }

    public void setOperatorName(String operatorName)
    {
        this.operatorName = operatorName;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    public Date getUpdateTime()
    {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime)
    {
        this.updateTime = updateTime;
    }
}
