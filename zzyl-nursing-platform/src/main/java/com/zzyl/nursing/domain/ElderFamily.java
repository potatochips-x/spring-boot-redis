package com.zzyl.nursing.domain;

import java.util.Date;

/**
 * 老人家属
 */
public class ElderFamily
{
    private Long id;
    private Long elderId;
    private String name;
    private String relation;
    private String phone;
    /** 探视权限 0禁止 1允许 */
    private Integer visitPermission;
    /** 消息推送 0关闭 1开启 */
    private Integer pushEnabled;
    private String remark;
    private Date createTime;
    private Date updateTime;

    /** 展示用 */
    private String elderName;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getElderId() { return elderId; }
    public void setElderId(Long elderId) { this.elderId = elderId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRelation() { return relation; }
    public void setRelation(String relation) { this.relation = relation; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Integer getVisitPermission() { return visitPermission; }
    public void setVisitPermission(Integer visitPermission) { this.visitPermission = visitPermission; }
    public Integer getPushEnabled() { return pushEnabled; }
    public void setPushEnabled(Integer pushEnabled) { this.pushEnabled = pushEnabled; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
    public String getElderName() { return elderName; }
    public void setElderName(String elderName) { this.elderName = elderName; }
}
