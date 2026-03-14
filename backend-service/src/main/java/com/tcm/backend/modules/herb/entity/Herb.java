package com.tcm.backend.modules.herb.entity;

import com.tcm.backend.common.model.BaseEntity;
import java.math.BigDecimal;

public class Herb extends BaseEntity {

    private String herbCode;
    private String name;
    private String aliasName;
    private String pinyin;
    private String latinName;
    private String categoryName;
    private String source;
    private String processingSpec;
    private String natureProperty;
    private String flavor;
    private String meridian;
    private String efficacy;
    private String indications;
    private String usageGuidance;
    private Integer toxicityLevel;
    private BigDecimal dosageMinG;
    private BigDecimal dosageMaxG;
    private Integer pregnancyContraindication;
    private String contraindicationNotes;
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
