package com.tcm.backend.modules.consultation.entity;

import com.tcm.backend.common.model.BaseEntity;
import java.math.BigDecimal;

public class ConsultationRecord extends BaseEntity {

    private Long patientId;
    private String chiefComplaint;
    private String symptomTags;
    private String tongueImageUrl;
    private String pulseType;
    private String resultToken;
    private String aiSyndrome;
    private String aiTreatmentPrinciple;
    private BigDecimal aiConfidence;
    private Integer emergencyFlag;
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

    public String getResultToken() {
        return resultToken;
    }

    public void setResultToken(String resultToken) {
        this.resultToken = resultToken;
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
