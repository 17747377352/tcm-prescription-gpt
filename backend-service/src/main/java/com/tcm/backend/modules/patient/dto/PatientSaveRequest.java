package com.tcm.backend.modules.patient.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class PatientSaveRequest {

    @NotBlank(message = "患者姓名不能为空")
    @Size(max = 64, message = "患者姓名长度不能超过64")
    private String name;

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

    @Size(max = 32, message = "状态长度不能超过32")
    private String status;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
