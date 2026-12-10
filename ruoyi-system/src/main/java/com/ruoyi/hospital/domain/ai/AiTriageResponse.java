package com.ruoyi.hospital.domain.ai;

import java.util.List;

/**
 * AI 智能导诊响应。
 */
public class AiTriageResponse
{
    /** 固定风险提示文案 */
    public static final String DEFAULT_RISK_WARNING = "AI建议仅供参考，不能替代医生诊断，最终以现场分诊为准。";

    /** 是否命中急危重症红旗症状 */
    private Boolean emergency;

    /** 急诊提示语 */
    private String emergencyAdvice;

    /** 推荐科室，按可能性降序 */
    private List<DepartmentRecommendation> departments;

    /** 分诊时可追问的问题 */
    private List<String> followUpQuestions;

    /** 是否使用了规则兜底（大模型不可用时为 true） */
    private Boolean fallbackUsed;

    /** 风险提示 */
    private String riskWarning;

    /** 导诊记录ID，用于后续回填实际挂号科室与采纳情况 */
    private Long triageId;

    public Long getTriageId()
    {
        return triageId;
    }

    public void setTriageId(Long triageId)
    {
        this.triageId = triageId;
    }

    public Boolean getEmergency()
    {
        return emergency;
    }

    public void setEmergency(Boolean emergency)
    {
        this.emergency = emergency;
    }

    public String getEmergencyAdvice()
    {
        return emergencyAdvice;
    }

    public void setEmergencyAdvice(String emergencyAdvice)
    {
        this.emergencyAdvice = emergencyAdvice;
    }

    public List<DepartmentRecommendation> getDepartments()
    {
        return departments;
    }

    public void setDepartments(List<DepartmentRecommendation> departments)
    {
        this.departments = departments;
    }

    public List<String> getFollowUpQuestions()
    {
        return followUpQuestions;
    }

    public void setFollowUpQuestions(List<String> followUpQuestions)
    {
        this.followUpQuestions = followUpQuestions;
    }

    public Boolean getFallbackUsed()
    {
        return fallbackUsed;
    }

    public void setFallbackUsed(Boolean fallbackUsed)
    {
        this.fallbackUsed = fallbackUsed;
    }

    public String getRiskWarning()
    {
        return riskWarning;
    }

    public void setRiskWarning(String riskWarning)
    {
        this.riskWarning = riskWarning;
    }

    /**
     * 推荐科室条目。
     */
    public static class DepartmentRecommendation
    {
        /** 科室ID，用于后续筛选号源 */
        private Long departmentId;

        /** 科室名称 */
        private String departmentName;

        /** 推荐理由 */
        private String reason;

        public Long getDepartmentId()
        {
            return departmentId;
        }

        public void setDepartmentId(Long departmentId)
        {
            this.departmentId = departmentId;
        }

        public String getDepartmentName()
        {
            return departmentName;
        }

        public void setDepartmentName(String departmentName)
        {
            this.departmentName = departmentName;
        }

        public String getReason()
        {
            return reason;
        }

        public void setReason(String reason)
        {
            this.reason = reason;
        }
    }
}
