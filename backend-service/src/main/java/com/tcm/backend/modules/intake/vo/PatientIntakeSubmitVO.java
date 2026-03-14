package com.tcm.backend.modules.intake.vo;

import com.tcm.backend.modules.ai.kimi.vo.KimiRecommendationHerbVO;
import java.time.LocalDateTime;
import java.util.List;

public class PatientIntakeSubmitVO {

    private Long patientId;
    private Long consultationId;
    private String resultToken;
    private String patientName;
    private Integer age;
    private String constitutionType;
    private String chiefComplaint;
    private String symptomTags;
    private String pulseType;
    private Integer emergencyFlag;
    private String consultationStatus;
    private String analysisStatus;
    private String analysisMessage;
    private String syndrome;
    private String treatmentPrinciple;
    private String recommendedFormulaName;
    private String formulaSummary;
    private List<KimiRecommendationHerbVO> herbs;
    private String decoctionMethod;
    private String medicationAdvice;
    private List<String> cautions;
    private java.math.BigDecimal confidence;
    private String disclaimer;
    private PatientPrescriptionSummaryVO prescription;
    private PatientPrescriptionSummaryVO manualPrescription;
    private LocalDateTime submittedAt;

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getConsultationId() {
        return consultationId;
    }

    public void setConsultationId(Long consultationId) {
        this.consultationId = consultationId;
    }

    public String getResultToken() {
        return resultToken;
    }

    public void setResultToken(String resultToken) {
        this.resultToken = resultToken;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getConstitutionType() {
        return constitutionType;
    }

    public void setConstitutionType(String constitutionType) {
        this.constitutionType = constitutionType;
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

    public String getPulseType() {
        return pulseType;
    }

    public void setPulseType(String pulseType) {
        this.pulseType = pulseType;
    }

    public Integer getEmergencyFlag() {
        return emergencyFlag;
    }

    public void setEmergencyFlag(Integer emergencyFlag) {
        this.emergencyFlag = emergencyFlag;
    }

    public String getConsultationStatus() {
        return consultationStatus;
    }

    public void setConsultationStatus(String consultationStatus) {
        this.consultationStatus = consultationStatus;
    }

    public String getAnalysisStatus() {
        return analysisStatus;
    }

    public void setAnalysisStatus(String analysisStatus) {
        this.analysisStatus = analysisStatus;
    }

    public String getAnalysisMessage() {
        return analysisMessage;
    }

    public void setAnalysisMessage(String analysisMessage) {
        this.analysisMessage = analysisMessage;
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

    public java.math.BigDecimal getConfidence() {
        return confidence;
    }

    public void setConfidence(java.math.BigDecimal confidence) {
        this.confidence = confidence;
    }

    public String getDisclaimer() {
        return disclaimer;
    }

    public void setDisclaimer(String disclaimer) {
        this.disclaimer = disclaimer;
    }

    public PatientPrescriptionSummaryVO getPrescription() {
        return prescription;
    }

    public void setPrescription(PatientPrescriptionSummaryVO prescription) {
        this.prescription = prescription;
    }

    public PatientPrescriptionSummaryVO getManualPrescription() {
        return manualPrescription;
    }

    public void setManualPrescription(PatientPrescriptionSummaryVO manualPrescription) {
        this.manualPrescription = manualPrescription;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }
}
