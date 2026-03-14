package com.tcm.backend.modules.prescription.entity;

import com.tcm.backend.common.model.BaseEntity;
import java.math.BigDecimal;

public class Prescription extends BaseEntity {

    private String prescriptionNo;
    private String sourceType;
    private Long patientId;
    private Long consultationRecordId;
    private String syndrome;
    private String treatmentPrinciple;
    private String status;
    private Integer totalHerbCount;
    private BigDecimal totalDoseG;
    private String riskLevel;
    private String auditSummary;
    private String decoctionMethod;
    private String medicationAdvice;
    private Long createdBy;

    public String getPrescriptionNo() {
        return prescriptionNo;
    }

    public void setPrescriptionNo(String prescriptionNo) {
        this.prescriptionNo = prescriptionNo;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getConsultationRecordId() {
        return consultationRecordId;
    }

    public void setConsultationRecordId(Long consultationRecordId) {
        this.consultationRecordId = consultationRecordId;
    }

    public String getSyndrome() {
        return syndrome;
    }

    public void setSyndrome(String syndrome) {
        this.syndrome = syndrome;
    }

    public String getTreatmentPrinciple() {
        return treatmentPrinciple;
    }

    public void setTreatmentPrinciple(String treatmentPrinciple) {
        this.treatmentPrinciple = treatmentPrinciple;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getTotalHerbCount() {
        return totalHerbCount;
    }

    public void setTotalHerbCount(Integer totalHerbCount) {
        this.totalHerbCount = totalHerbCount;
    }

    public BigDecimal getTotalDoseG() {
        return totalDoseG;
    }

    public void setTotalDoseG(BigDecimal totalDoseG) {
        this.totalDoseG = totalDoseG;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getAuditSummary() {
        return auditSummary;
    }

    public void setAuditSummary(String auditSummary) {
        this.auditSummary = auditSummary;
    }

    public String getDecoctionMethod() {
        return decoctionMethod;
    }

    public void setDecoctionMethod(String decoctionMethod) {
        this.decoctionMethod = decoctionMethod;
    }

    public String getMedicationAdvice() {
        return medicationAdvice;
    }

    public void setMedicationAdvice(String medicationAdvice) {
        this.medicationAdvice = medicationAdvice;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }
}
