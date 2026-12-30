package com.zzyl.nursing.domain;

import java.util.List;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.zzyl.common.annotation.Excel;
import com.zzyl.common.core.domain.BaseEntity;

/**
 * 护理计划对象 nursing_plan
 * 
 * @author ruoyi
 * @date 2026-11-13
 */
public class NursingPlan extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @Excel(name = "主键ID")
    private Long id;

    /** 计划名称 */
    @Excel(name = "计划名称")
    private String planName;

    /** 老人id */
    @Excel(name = "老人id")
    private Long elderId;

    /** 护理内容 */
    @Excel(name = "护理内容")
    private String planContent;

    /** 执行周期 */
    @Excel(name = "执行周期")
    private String planCycle;

    /** 状态 */
    @Excel(name = "状态")
    private String status;

    /** 排序号 */
    private Integer sortNo;

    /** 护理项目列表 */
    private List<NursingPlanProject> projectPlans;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setPlanName(String planName) 
    {
        this.planName = planName;
    }

    public String getPlanName() 
    {
        return planName;
    }

    public void setElderId(Long elderId) 
    {
        this.elderId = elderId;
    }

    public Long getElderId() 
    {
        return elderId;
    }

    public void setPlanContent(String planContent) 
    {
        this.planContent = planContent;
    }

    public String getPlanContent() 
    {
        return planContent;
    }

    public void setPlanCycle(String planCycle) 
    {
        this.planCycle = planCycle;
    }

    public String getPlanCycle() 
    {
        return planCycle;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    public void setSortNo(Integer sortNo) 
    {
        this.sortNo = sortNo;
    }

    public Integer getSortNo() 
    {
        return sortNo;
    }

    public void setProjectPlans(List<NursingPlanProject> projectPlans) 
    {
        this.projectPlans = projectPlans;
    }

    public List<NursingPlanProject> getProjectPlans() 
    {
        return projectPlans;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("planName", getPlanName())
            .append("elderId", getElderId())
            .append("planContent", getPlanContent())
            .append("planCycle", getPlanCycle())
            .append("status", getStatus())
            .append("sortNo", getSortNo())
            .append("projectPlans", getProjectPlans())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
