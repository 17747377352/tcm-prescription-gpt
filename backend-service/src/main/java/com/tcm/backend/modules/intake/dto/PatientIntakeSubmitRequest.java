package com.tcm.backend.modules.intake.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class PatientIntakeSubmitRequest {

    @NotBlank(message = "患者姓名不能为空")
    @Size(max = 64, message = "患者姓名长度不能超过64")
    private String patientName;

    @NotNull(message = "性别不能为空")
    private Integer gender;

    @NotNull(message = "年龄不能为空")
    @Min(value = 0, message = "年龄不能小于0")
    @Max(value = 150, message = "年龄不能大于150")
    private Integer age;

    @Size(max = 32, message = "手机号长度不能超过32")
    private String phone;

    @Size(max = 64, message = "体质类型长度不能超过64")
    private String constitutionType;

    private Integer pregnancyStatus;

    @Size(max = 500, message = "过敏史长度不能超过500")
    private String allergyHistory;

    @Size(max = 500, message = "当前用药长度不能超过500")
    private String currentMedications;

    @Size(max = 500, message = "备注长度不能超过500")
    private String remark;

    @NotBlank(message = "主诉不能为空")
    @Size(max = 500, message = "主诉长度不能超过500")
    private String chiefComplaint;

    @Size(max = 500, message = "症状标签长度不能超过500")
    private String symptomTags;

    @Size(max = 255, message = "舌象图片地址长度不能超过255")
    private String tongueImageUrl;

    @Size(max = 64, message = "脉象类型长度不能超过64")
    private String pulseType;

    private Integer emergencyFlag;

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getConstitutionType() {
        return constitutionType;
    }

    public void setConstitutionType(String constitutionType) {
        this.constitutionType = constitutionType;
    }

    public Integer getPregnancyStatus() {
        return pregnancyStatus;
    }

    public void setPregnancyStatus(Integer pregnancyStatus) {
        this.pregnancyStatus = pregnancyStatus;
    }

    public String getAllergyHistory() {
        return allergyHistory;
    }

    public void setAllergyHistory(String allergyHistory) {
        this.allergyHistory = allergyHistory;
    }

    public String getCurrentMedications() {
        return currentMedications;
    }

    public void setCurrentMedications(String currentMedications) {
        this.currentMedications = currentMedications;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getChiefComplaint() {
        return chiefComplaint;
    }

    public void setChiefComplaint(String chiefComplaint) {
        this.chiefComplaint = chiefComplaint;
    }

    public String getSymptomTags() {
        return symptomTags;
    }

    public void setSymptomTags(String symptomTags) {
        this.symptomTags = symptomTags;
    }

    public String getTongueImageUrl() {
        return tongueImageUrl;
    }

    public void setTongueImageUrl(String tongueImageUrl) {
        this.tongueImageUrl = tongueImageUrl;
    }

    public String getPulseType() {
        return pulseType;
    }

    public void setPulseType(String pulseType) {
        this.pulseType = pulseType;
    }

    public Integer getEmergencyFlag() {
        return emergencyFlag;
    }

    public void setEmergencyFlag(Integer emergencyFlag) {
        this.emergencyFlag = emergencyFlag;
    }
}
