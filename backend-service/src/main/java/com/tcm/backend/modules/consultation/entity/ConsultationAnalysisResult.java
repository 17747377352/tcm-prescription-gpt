package com.tcm.backend.modules.consultation.entity;

import com.tcm.backend.common.model.BaseEntity;
import java.math.BigDecimal;

public class ConsultationAnalysisResult extends BaseEntity {

    private Long consultationId;
    private String provider;
    private String modelName;
    private String syndrome;
    private String treatmentPrinciple;
    private String recommendedFormulaName;
    private String formulaSummary;
    private String herbsJson;
    private String decoctionMethod;
    private String medicationAdvice;
    private String cautionsJson;
    private BigDecimal confidence;
    private String disclaimer;
    private String rawResponse;

    public Long getConsultationId() {
        return consultationId;
    }

    public void setConsultationId(Long consultationId) {
        this.consultationId = consultationId;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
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

    public String getRecommendedFormulaName() {
        return recommendedFormulaName;
    }

    public void setRecommendedFormulaName(String recommendedFormulaName) {
        this.recommendedFormulaName = recommendedFormulaName;
    }

    public String getFormulaSummary() {
        return formulaSummary;
    }

    public void setFormulaSummary(String formulaSummary) {
        this.formulaSummary = formulaSummary;
    }

    public String getHerbsJson() {
        return herbsJson;
    }

    public void setHerbsJson(String herbsJson) {
        this.herbsJson = herbsJson;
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

    public String getCautionsJson() {
        return cautionsJson;
    }

    public void setCautionsJson(String cautionsJson) {
        this.cautionsJson = cautionsJson;
    }

    public BigDecimal getConfidence() {
        return confidence;
    }

    public void setConfidence(BigDecimal confidence) {
        this.confidence = confidence;
    }

    public String getDisclaimer() {
        return disclaimer;
    }

    public void setDisclaimer(String disclaimer) {
        this.disclaimer = disclaimer;
    }

    public String getRawResponse() {
        return rawResponse;
    }

    public void setRawResponse(String rawResponse) {
        this.rawResponse = rawResponse;
    }
}
