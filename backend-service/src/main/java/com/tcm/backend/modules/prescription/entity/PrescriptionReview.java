package com.tcm.backend.modules.prescription.entity;

import com.tcm.backend.common.model.BaseEntity;
import java.math.BigDecimal;

public class PrescriptionReview extends BaseEntity {

    private Long prescriptionId;
    private String reviewType;
    private BigDecimal safetyScore;
    private BigDecimal rationalityScore;
    private BigDecimal effectivenessScore;
    private BigDecimal personalizationScore;
    private String conclusion;
    private String riskAlerts;
    private String evidenceRefs;
    private Long reviewerId;

    public Long getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(Long prescriptionId) {
        this.prescriptionId = prescriptionId;
    }

    public String getReviewType() {
        return reviewType;
    }

    public void setReviewType(String reviewType) {
        this.reviewType = reviewType;
    }

    public BigDecimal getSafetyScore() {
        return safetyScore;
    }

    public void setSafetyScore(BigDecimal safetyScore) {
        this.safetyScore = safetyScore;
    }

    public BigDecimal getRationalityScore() {
        return rationalityScore;
    }

    public void setRationalityScore(BigDecimal rationalityScore) {
        this.rationalityScore = rationalityScore;
    }

    public BigDecimal getEffectivenessScore() {
        return effectivenessScore;
    }

    public void setEffectivenessScore(BigDecimal effectivenessScore) {
        this.effectivenessScore = effectivenessScore;
    }

    public BigDecimal getPersonalizationScore() {
        return personalizationScore;
    }

    public void setPersonalizationScore(BigDecimal personalizationScore) {
        this.personalizationScore = personalizationScore;
    }

    public String getConclusion() {
        return conclusion;
    }

    public void setConclusion(String conclusion) {
        this.conclusion = conclusion;
    }

    public String getRiskAlerts() {
        return riskAlerts;
    }

    public void setRiskAlerts(String riskAlerts) {
        this.riskAlerts = riskAlerts;
    }

    public String getEvidenceRefs() {
        return evidenceRefs;
    }

    public void setEvidenceRefs(String evidenceRefs) {
        this.evidenceRefs = evidenceRefs;
    }

    public Long getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(Long reviewerId) {
        this.reviewerId = reviewerId;
    }
}
