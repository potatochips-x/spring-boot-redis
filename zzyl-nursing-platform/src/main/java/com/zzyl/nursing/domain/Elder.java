package com.zzyl.nursing.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.zzyl.common.core.domain.BaseEntity;

/**
 * 老人档案（含健康档案字段）
 */
public class Elder extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    /** 0男 1女 */
    private Integer gender;
    private Date birthday;
    private String idCard;
    private String phone;
    private String address;
    private String bloodType;
    /** 健康标签，逗号分隔 */
    private String healthTag;
    private String emergencyContact;
    private String emergencyPhone;
    private Long bedId;
    private Date checkInDate;
    /** 0未入住 1在住 2待退 3已退住 */
    private Integer status;

    /** 健康档案 */
    private String pastHistory;
    private String allergyHistory;
    private String medicationHistory;
    private String bloodPressure;
    private BigDecimal bloodSugar;
    private Integer heartRate;
    private BigDecimal temperature;
    private Date healthTime;

    /** 关联展示字段 */
    private String bedNo;
    private String roomNo;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getGender() { return gender; }
    public void setGender(Integer gender) { this.gender = gender; }
    public Date getBirthday() { return birthday; }
    public void setBirthday(Date birthday) { this.birthday = birthday; }
    public String getIdCard() { return idCard; }
    public void setIdCard(String idCard) { this.idCard = idCard; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getBloodType() { return bloodType; }
    public void setBloodType(String bloodType) { this.bloodType = bloodType; }
    public String getHealthTag() { return healthTag; }
    public void setHealthTag(String healthTag) { this.healthTag = healthTag; }
    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }
    public String getEmergencyPhone() { return emergencyPhone; }
    public void setEmergencyPhone(String emergencyPhone) { this.emergencyPhone = emergencyPhone; }
    public Long getBedId() { return bedId; }
    public void setBedId(Long bedId) { this.bedId = bedId; }
    public Date getCheckInDate() { return checkInDate; }
    public void setCheckInDate(Date checkInDate) { this.checkInDate = checkInDate; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getPastHistory() { return pastHistory; }
    public void setPastHistory(String pastHistory) { this.pastHistory = pastHistory; }
    public String getAllergyHistory() { return allergyHistory; }
    public void setAllergyHistory(String allergyHistory) { this.allergyHistory = allergyHistory; }
    public String getMedicationHistory() { return medicationHistory; }
    public void setMedicationHistory(String medicationHistory) { this.medicationHistory = medicationHistory; }
    public String getBloodPressure() { return bloodPressure; }
    public void setBloodPressure(String bloodPressure) { this.bloodPressure = bloodPressure; }
    public BigDecimal getBloodSugar() { return bloodSugar; }
    public void setBloodSugar(BigDecimal bloodSugar) { this.bloodSugar = bloodSugar; }
    public Integer getHeartRate() { return heartRate; }
    public void setHeartRate(Integer heartRate) { this.heartRate = heartRate; }
    public BigDecimal getTemperature() { return temperature; }
    public void setTemperature(BigDecimal temperature) { this.temperature = temperature; }
    public Date getHealthTime() { return healthTime; }
    public void setHealthTime(Date healthTime) { this.healthTime = healthTime; }
    public String getBedNo() { return bedNo; }
    public void setBedNo(String bedNo) { this.bedNo = bedNo; }
    public String getRoomNo() { return roomNo; }
    public void setRoomNo(String roomNo) { this.roomNo = roomNo; }
}
