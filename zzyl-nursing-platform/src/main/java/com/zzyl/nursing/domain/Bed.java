package com.zzyl.nursing.domain;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 床位
 */
public class Bed
{
    private Long id;
    private String roomNo;
    private Integer floor;
    private String roomType;
    private BigDecimal price;
    private String bedNo;
    /** 0空闲 1入住 2待退 */
    private Integer status;
    private Long elderId;
    private Date createTime;
    private Date updateTime;

    /** 展示用 */
    private String elderName;
    private String elderPhone;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRoomNo() { return roomNo; }
    public void setRoomNo(String roomNo) { this.roomNo = roomNo; }
    public Integer getFloor() { return floor; }
    public void setFloor(Integer floor) { this.floor = floor; }
    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getBedNo() { return bedNo; }
    public void setBedNo(String bedNo) { this.bedNo = bedNo; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Long getElderId() { return elderId; }
    public void setElderId(Long elderId) { this.elderId = elderId; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
    public String getElderName() { return elderName; }
    public void setElderName(String elderName) { this.elderName = elderName; }
    public String getElderPhone() { return elderPhone; }
    public void setElderPhone(String elderPhone) { this.elderPhone = elderPhone; }
}
