package com.zzyl.nursing.domain;

/**
 * 护理计划-护理项目关联对象 nursing_plan_project
 * 
 * @author ruoyi
 * @date 2026-11-16
 */
public class NursingPlanProject
{
    /** 主键 */
    private Long id;

    /** 护理计划ID */
    private Long planId;

    /** 护理项目ID */
    private Long projectId;

    /** 期望服务时间 */
    private String executeTime;

    /** 执行周期 */
    private String executeCycle;

    /** 执行频次 */
    private Integer executeFrequency;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setPlanId(Long planId) 
    {
        this.planId = planId;
    }

    public Long getPlanId() 
    {
        return planId;
    }

    public void setProjectId(Long projectId) 
    {
        this.projectId = projectId;
    }

    public Long getProjectId() 
    {
        return projectId;
    }

    public void setExecuteTime(String executeTime) 
    {
        this.executeTime = executeTime;
    }

    public String getExecuteTime() 
    {
        return executeTime;
    }

    public void setExecuteCycle(String executeCycle) 
    {
        this.executeCycle = executeCycle;
    }

    public String getExecuteCycle() 
    {
        return executeCycle;
    }

    public void setExecuteFrequency(Integer executeFrequency) 
    {
        this.executeFrequency = executeFrequency;
    }

    public Integer getExecuteFrequency() 
    {
        return executeFrequency;
    }
}
