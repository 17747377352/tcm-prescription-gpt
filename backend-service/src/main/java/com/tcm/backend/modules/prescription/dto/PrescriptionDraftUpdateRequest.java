package com.tcm.backend.modules.prescription.dto;

import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;

public class PrescriptionDraftUpdateRequest {

    @Size(max = 128, message = "证型长度不能超过128")
    private String syndrome;

    @Size(max = 255, message = "治则长度不能超过255")
    private String treatmentPrinciple;

    @Size(max = 32, message = "风险等级长度不能超过32")
    private String riskLevel;

    @Size(max = 500, message = "审核摘要长度不能超过500")
    private String auditSummary;

    @Size(max = 500, message = "煎煮方法长度不能超过500")
    private String decoctionMethod;

    @Size(max = 500, message = "服药建议长度不能超过500")
    private String medicationAdvice;

    @Valid
    @NotEmpty(message = "处方明细不能为空")
    private List<PrescriptionItemRequest> items;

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

    public List<PrescriptionItemRequest> getItems() {
        return items;
    }

    public void setItems(List<PrescriptionItemRequest> items) {
        this.items = items;
    }
}
