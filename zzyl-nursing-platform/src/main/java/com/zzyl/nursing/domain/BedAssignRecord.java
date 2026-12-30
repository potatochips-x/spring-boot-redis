package com.zzyl.nursing.domain;

import java.util.Date;

/**
 * 床位分配记录
 */
public class BedAssignRecord
{
    private Long id;
    private Long bedId;
    private Long elderId;
    private Date assignTime;
    private Date releaseTime;
    /** 0使用中 1已释放 */
    private Integer status;
    private String remark;

    /** 展示用 */
    private String elderName;
    private String roomNo;
    private String bedNo;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getBedId() { return bedId; }
    public void setBedId(Long bedId) { this.bedId = bedId; }
    public Long getElderId() { return elderId; }
    public void setElderId(Long elderId) { this.elderId = elderId; }
    public Date getAssignTime() { return assignTime; }
    public void setAssignTime(Date assignTime) { this.assignTime = assignTime; }
    public Date getReleaseTime() { return releaseTime; }
    public void setReleaseTime(Date releaseTime) { this.releaseTime = releaseTime; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public String getElderName() { return elderName; }
    public void setElderName(String elderName) { this.elderName = elderName; }
    public String getRoomNo() { return roomNo; }
    public void setRoomNo(String roomNo) { this.roomNo = roomNo; }
    public String getBedNo() { return bedNo; }
    public void setBedNo(String bedNo) { this.bedNo = bedNo; }
}
