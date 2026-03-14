package com.tcm.backend.modules.herb.dto;

import java.math.BigDecimal;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class HerbSaveRequest {

    @NotBlank(message = "药材编码不能为空")
    @Size(max = 64, message = "药材编码长度不能超过64")
    private String herbCode;

    @NotBlank(message = "药材名称不能为空")
    @Size(max = 64, message = "药材名称长度不能超过64")
    private String name;

    @Size(max = 128, message = "别名长度不能超过128")
    private String aliasName;

    @Size(max = 64, message = "拼音长度不能超过64")
    private String pinyin;

    @Size(max = 255, message = "拉丁名长度不能超过255")
    private String latinName;

    @Size(max = 64, message = "分类长度不能超过64")
    private String categoryName;

    @Size(max = 255, message = "来源长度不能超过255")
    private String source;

    @Size(max = 128, message = "炮制规格长度不能超过128")
    private String processingSpec;

    @Size(max = 64, message = "四气长度不能超过64")
    private String natureProperty;

    @Size(max = 64, message = "五味长度不能超过64")
    private String flavor;

    @Size(max = 128, message = "归经长度不能超过128")
    private String meridian;

    @Size(max = 500, message = "功效长度不能超过500")
    private String efficacy;

    @Size(max = 500, message = "主治长度不能超过500")
    private String indications;

    @Size(max = 500, message = "用法说明长度不能超过500")
    private String usageGuidance;

    @NotNull(message = "毒性等级不能为空")
    private Integer toxicityLevel;

    @DecimalMin(value = "0", message = "最小剂量不能小于0")
    private BigDecimal dosageMinG;

    @DecimalMin(value = "0", message = "最大剂量不能小于0")
    private BigDecimal dosageMaxG;

    @NotNull(message = "妊娠禁忌不能为空")
    private Integer pregnancyContraindication;

    @Size(max = 500, message = "禁忌说明长度不能超过500")
    private String contraindicationNotes;

    @Size(max = 32, message = "状态长度不能超过32")
    private String status;

    public String getHerbCode() {
        return herbCode;
    }

    public void setHerbCode(String herbCode) {
        this.herbCode = herbCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAliasName() {
        return aliasName;
    }

    public void setAliasName(String aliasName) {
        this.aliasName = aliasName;
    }

    public String getPinyin() {
        return pinyin;
    }

    public void setPinyin(String pinyin) {
        this.pinyin = pinyin;
    }

    public String getLatinName() {
        return latinName;
    }

    public void setLatinName(String latinName) {
        this.latinName = latinName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getProcessingSpec() {
        return processingSpec;
    }

    public void setProcessingSpec(String processingSpec) {
        this.processingSpec = processingSpec;
    }

    public String getNatureProperty() {
        return natureProperty;
    }

    public void setNatureProperty(String natureProperty) {
        this.natureProperty = natureProperty;
    }

    public String getFlavor() {
        return flavor;
    }

    public void setFlavor(String flavor) {
        this.flavor = flavor;
    }

    public String getMeridian() {
        return meridian;
    }

    public void setMeridian(String meridian) {
        this.meridian = meridian;
    }

    public String getEfficacy() {
        return efficacy;
    }

    public void setEfficacy(String efficacy) {
        this.efficacy = efficacy;
    }

    public String getIndications() {
        return indications;
    }

    public void setIndications(String indications) {
        this.indications = indications;
    }

    public String getUsageGuidance() {
        return usageGuidance;
    }

    public void setUsageGuidance(String usageGuidance) {
        this.usageGuidance = usageGuidance;
    }

    public Integer getToxicityLevel() {
        return toxicityLevel;
    }

    public void setToxicityLevel(Integer toxicityLevel) {
        this.toxicityLevel = toxicityLevel;
    }

    public BigDecimal getDosageMinG() {
        return dosageMinG;
    }

    public void setDosageMinG(BigDecimal dosageMinG) {
        this.dosageMinG = dosageMinG;
    }

    public BigDecimal getDosageMaxG() {
        return dosageMaxG;
    }

    public void setDosageMaxG(BigDecimal dosageMaxG) {
        this.dosageMaxG = dosageMaxG;
    }

    public Integer getPregnancyContraindication() {
        return pregnancyContraindication;
    }

    public void setPregnancyContraindication(Integer pregnancyContraindication) {
        this.pregnancyContraindication = pregnancyContraindication;
    }

    public String getContraindicationNotes() {
        return contraindicationNotes;
    }

    public void setContraindicationNotes(String contraindicationNotes) {
        this.contraindicationNotes = contraindicationNotes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
