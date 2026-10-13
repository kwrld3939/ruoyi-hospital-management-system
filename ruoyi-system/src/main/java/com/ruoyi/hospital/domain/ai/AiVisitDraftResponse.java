package com.ruoyi.hospital.domain.ai;

import java.util.List;

/**
 * AI 接诊辅助响应。
 */
public class AiVisitDraftResponse
{
    /** 现病史草稿 */
    private String presentIllnessDraft;

    /** 建议追问问题 */
    private List<String> followUpQuestions;

    /** 可能诊断方向 */
    private String diagnosisSuggestion;

    /** 检查/处理建议 */
    private String treatmentSuggestion;

    /** 风险提示 */
    private String riskWarning;

    public String getPresentIllnessDraft()
    {
        return presentIllnessDraft;
    }

    public void setPresentIllnessDraft(String presentIllnessDraft)
    {
        this.presentIllnessDraft = presentIllnessDraft;
    }

    public List<String> getFollowUpQuestions()
    {
        return followUpQuestions;
    }

    public void setFollowUpQuestions(List<String> followUpQuestions)
    {
        this.followUpQuestions = followUpQuestions;
    }

    public String getDiagnosisSuggestion()
    {
        return diagnosisSuggestion;
    }

    public void setDiagnosisSuggestion(String diagnosisSuggestion)
    {
        this.diagnosisSuggestion = diagnosisSuggestion;
    }

    public String getTreatmentSuggestion()
    {
        return treatmentSuggestion;
    }

    public void setTreatmentSuggestion(String treatmentSuggestion)
    {
        this.treatmentSuggestion = treatmentSuggestion;
    }

    public String getRiskWarning()
    {
        return riskWarning;
    }

    public void setRiskWarning(String riskWarning)
    {
        this.riskWarning = riskWarning;
    }
}
