package com.tcm.backend.modules.intake.vo;

public class PatientPrescriptionSummaryVO {

    private Long prescriptionId;
    private String prescriptionNo;
    private String sourceType;
    private String status;
    private Integer totalHerbCount;
    private String riskLevel;
    private String auditSummary;
    private String latestReviewType;
    private String latestReviewConclusion;
    private String latestRiskAlerts;

    public Long getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(Long prescriptionId) {
        this.prescriptionId = prescriptionId;
    }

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

    public String getLatestReviewType() {
        return latestReviewType;
    }

    public void setLatestReviewType(String latestReviewType) {
        this.latestReviewType = latestReviewType;
    }

    public String getLatestReviewConclusion() {
        return latestReviewConclusion;
    }

    public void setLatestReviewConclusion(String latestReviewConclusion) {
        this.latestReviewConclusion = latestReviewConclusion;
    }

    public String getLatestRiskAlerts() {
        return latestRiskAlerts;
    }

    public void setLatestRiskAlerts(String latestRiskAlerts) {
        this.latestRiskAlerts = latestRiskAlerts;
    }
}
