package com.tcm.backend.modules.prescription.entity;

import com.tcm.backend.common.model.BaseEntity;
import java.math.BigDecimal;

public class PrescriptionItem extends BaseEntity {

    private Long prescriptionId;
    private Long herbId;
    private String herbNameSnapshot;
    private BigDecimal dosageG;
    private String roleType;
    private Integer decoctionSequence;
    private String notes;

    public Long getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(Long prescriptionId) {
        this.prescriptionId = prescriptionId;
    }

    public Long getHerbId() {
        return herbId;
    }

    public void setHerbId(Long herbId) {
        this.herbId = herbId;
    }

    public String getHerbNameSnapshot() {
        return herbNameSnapshot;
    }

    public void setHerbNameSnapshot(String herbNameSnapshot) {
        this.herbNameSnapshot = herbNameSnapshot;
    }

    public BigDecimal getDosageG() {
        return dosageG;
    }

    public void setDosageG(BigDecimal dosageG) {
        this.dosageG = dosageG;
    }

    public String getRoleType() {
        return roleType;
    }

    public void setRoleType(String roleType) {
        this.roleType = roleType;
    }

    public Integer getDecoctionSequence() {
        return decoctionSequence;
    }

    public void setDecoctionSequence(Integer decoctionSequence) {
        this.decoctionSequence = decoctionSequence;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
