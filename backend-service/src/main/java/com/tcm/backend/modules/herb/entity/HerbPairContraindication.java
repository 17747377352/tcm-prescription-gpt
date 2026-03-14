package com.tcm.backend.modules.herb.entity;

import com.tcm.backend.common.model.BaseEntity;

public class HerbPairContraindication extends BaseEntity {

    private Long herbId;
    private Long conflictHerbId;
    private String herbName;
    private String conflictHerbName;
    private String conflictType;
    private String riskLevel;
    private String notes;

    public Long getHerbId() {
        return herbId;
    }

    public void setHerbId(Long herbId) {
        this.herbId = herbId;
    }

    public Long getConflictHerbId() {
        return conflictHerbId;
    }

    public void setConflictHerbId(Long conflictHerbId) {
        this.conflictHerbId = conflictHerbId;
    }

    public String getHerbName() {
        return herbName;
    }

    public void setHerbName(String herbName) {
        this.herbName = herbName;
    }

    public String getConflictHerbName() {
        return conflictHerbName;
    }

    public void setConflictHerbName(String conflictHerbName) {
        this.conflictHerbName = conflictHerbName;
    }

    public String getConflictType() {
        return conflictType;
    }

    public void setConflictType(String conflictType) {
        this.conflictType = conflictType;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
