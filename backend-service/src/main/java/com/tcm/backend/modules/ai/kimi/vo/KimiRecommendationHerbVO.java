package com.tcm.backend.modules.ai.kimi.vo;

import java.math.BigDecimal;

public class KimiRecommendationHerbVO {

    private String name;
    private BigDecimal dosageG;
    private String effect;
    private String caution;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getDosageG() {
        return dosageG;
    }

    public void setDosageG(BigDecimal dosageG) {
        this.dosageG = dosageG;
    }

    public String getEffect() {
        return effect;
    }

    public void setEffect(String effect) {
        this.effect = effect;
    }

    public String getCaution() {
        return caution;
    }

    public void setCaution(String caution) {
        this.caution = caution;
    }
}
