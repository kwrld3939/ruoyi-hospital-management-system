package com.ruoyi.hospital.domain.ai;

import jakarta.validation.constraints.NotNull;

/**
 * 导诊采纳回填请求：用户点击「去挂号」并提交成功后，回填实际挂号科室。
 */
public class TriageConfirmRequest
{
    /** 导诊记录ID */
    @NotNull(message = "导诊记录不能为空")
    private Long triageId;

    /** 实际挂号科室ID */
    @NotNull(message = "科室不能为空")
    private Long departmentId;

    /** 实际挂号科室名称 */
    private String departmentName;

    public Long getTriageId()
    {
        return triageId;
    }

    public void setTriageId(Long triageId)
    {
        this.triageId = triageId;
    }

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
}
