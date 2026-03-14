package com.tcm.backend.modules.consultation.dto;

import java.math.BigDecimal;
import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class ConsultationSaveRequest {

    @NotNull(message = "患者ID不能为空")
    private Long patientId;

    @NotBlank(message = "主诉不能为空")
    @Size(max = 500, message = "主诉长度不能超过500")
    private String chiefComplaint;

    @Size(max = 500, message = "症状标签长度不能超过500")
    private String symptomTags;

    @Size(max = 255, message = "舌象图片地址长度不能超过255")
    private String tongueImageUrl;

    @Size(max = 64, message = "脉象类型长度不能超过64")
    private String pulseType;

    @Size(max = 128, message = "AI证型长度不能超过128")
    private String aiSyndrome;

    @Size(max = 255, message = "AI治则长度不能超过255")
    private String aiTreatmentPrinciple;

    @DecimalMin(value = "0", message = "AI置信度不能小于0")
    @DecimalMax(value = "100", message = "AI置信度不能大于100")
    private BigDecimal aiConfidence;

    private Integer emergencyFlag;

    @Size(max = 32, message = "状态长度不能超过32")
    private String status;

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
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

    public String getAiSyndrome() {
        return aiSyndrome;
    }

    public void setAiSyndrome(String aiSyndrome) {
        this.aiSyndrome = aiSyndrome;
    }

    public String getAiTreatmentPrinciple() {
        return aiTreatmentPrinciple;
    }

    public void setAiTreatmentPrinciple(String aiTreatmentPrinciple) {
        this.aiTreatmentPrinciple = aiTreatmentPrinciple;
    }

    public BigDecimal getAiConfidence() {
        return aiConfidence;
    }

    public void setAiConfidence(BigDecimal aiConfidence) {
        this.aiConfidence = aiConfidence;
    }

    public Integer getEmergencyFlag() {
        return emergencyFlag;
    }

    public void setEmergencyFlag(Integer emergencyFlag) {
        this.emergencyFlag = emergencyFlag;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
