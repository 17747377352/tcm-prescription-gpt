package com.tcm.backend.modules.ai.kimi.vo;

import java.math.BigDecimal;
import java.util.List;

public class KimiPrescriptionReviewVO {

    private BigDecimal safetyScore;
    private BigDecimal rationalityScore;
    private BigDecimal effectivenessScore;
    private BigDecimal personalizationScore;
    private String riskLevel;
    private String conclusion;
    private List<String> riskAlerts;
    private List<String> evidenceRefs;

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

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getConclusion() {
        return conclusion;
    }

    public void setConclusion(String conclusion) {
        this.conclusion = conclusion;
    }

    public List<String> getRiskAlerts() {
        return riskAlerts;
    }

    public void setRiskAlerts(List<String> riskAlerts) {
        this.riskAlerts = riskAlerts;
    }

    public List<String> getEvidenceRefs() {
        return evidenceRefs;
    }

    public void setEvidenceRefs(List<String> evidenceRefs) {
        this.evidenceRefs = evidenceRefs;
    }
}
