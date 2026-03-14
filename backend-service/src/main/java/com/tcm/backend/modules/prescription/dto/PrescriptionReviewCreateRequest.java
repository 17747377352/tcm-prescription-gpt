package com.tcm.backend.modules.prescription.dto;

import java.math.BigDecimal;
import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class PrescriptionReviewCreateRequest {

    @NotBlank(message = "审核类型不能为空")
    @Size(max = 32, message = "审核类型长度不能超过32")
    private String reviewType;

    @DecimalMin(value = "0", message = "安全性评分不能小于0")
    @DecimalMax(value = "100", message = "安全性评分不能大于100")
    private BigDecimal safetyScore;

    @DecimalMin(value = "0", message = "合理性评分不能小于0")
    @DecimalMax(value = "100", message = "合理性评分不能大于100")
    private BigDecimal rationalityScore;

    @DecimalMin(value = "0", message = "有效性评分不能小于0")
    @DecimalMax(value = "100", message = "有效性评分不能大于100")
    private BigDecimal effectivenessScore;

    @DecimalMin(value = "0", message = "个性化评分不能小于0")
    @DecimalMax(value = "100", message = "个性化评分不能大于100")
    private BigDecimal personalizationScore;

    @Size(max = 500, message = "结论长度不能超过500")
    private String conclusion;

    @Size(max = 1000, message = "风险提示长度不能超过1000")
    private String riskAlerts;

    @Size(max = 1000, message = "证据引用长度不能超过1000")
    private String evidenceRefs;

    private Long reviewerId;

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
