package com.tcm.backend.modules.intake.vo;

public class PatientManualFormulaSubmitVO {

    private Long prescriptionId;
    private String prescriptionNo;
    private String prescriptionStatus;
    private String riskLevel;
    private String reviewConclusion;
    private String reviewRiskAlerts;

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

    public String getPrescriptionStatus() {
        return prescriptionStatus;
    }

    public void setPrescriptionStatus(String prescriptionStatus) {
        this.prescriptionStatus = prescriptionStatus;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getReviewConclusion() {
        return reviewConclusion;
    }

    public void setReviewConclusion(String reviewConclusion) {
        this.reviewConclusion = reviewConclusion;
    }

    public String getReviewRiskAlerts() {
        return reviewRiskAlerts;
    }

    public void setReviewRiskAlerts(String reviewRiskAlerts) {
        this.reviewRiskAlerts = reviewRiskAlerts;
    }
}
