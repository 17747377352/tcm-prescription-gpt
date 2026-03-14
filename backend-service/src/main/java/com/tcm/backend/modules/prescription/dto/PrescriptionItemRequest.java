package com.tcm.backend.modules.prescription.dto;

import java.math.BigDecimal;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class PrescriptionItemRequest {

    @NotNull(message = "药材ID不能为空")
    private Long herbId;

    @NotNull(message = "药材剂量不能为空")
    @DecimalMin(value = "0.1", message = "药材剂量必须大于0")
    private BigDecimal dosageG;

    @Size(max = 32, message = "君臣佐使标记长度不能超过32")
    private String roleType;

    private Integer decoctionSequence;

    @Size(max = 255, message = "备注长度不能超过255")
    private String notes;

    public Long getHerbId() {
        return herbId;
    }

    public void setHerbId(Long herbId) {
        this.herbId = herbId;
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
