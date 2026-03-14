package com.tcm.backend.modules.consultation.vo;

import com.tcm.backend.modules.ai.kimi.vo.KimiRecommendationHerbVO;
import java.math.BigDecimal;
import java.util.List;

public class ConsultationAnalysisDetailVO {

    private String provider;
    private String modelName;
    private String syndrome;
    private String treatmentPrinciple;
    private String recommendedFormulaName;
    private String formulaSummary;
    private List<KimiRecommendationHerbVO> herbs;
    private String decoctionMethod;
    private String medicationAdvice;
    private List<String> cautions;
    private BigDecimal confidence;
    private String disclaimer;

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

    public List<KimiRecommendationHerbVO> getHerbs() {
        return herbs;
    }

    public void setHerbs(List<KimiRecommendationHerbVO> herbs) {
        this.herbs = herbs;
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

    public List<String> getCautions() {
        return cautions;
    }

    public void setCautions(List<String> cautions) {
        this.cautions = cautions;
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
}
