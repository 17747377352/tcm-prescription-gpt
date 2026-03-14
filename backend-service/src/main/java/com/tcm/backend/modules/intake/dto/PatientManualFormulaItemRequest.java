package com.tcm.backend.modules.intake.dto;

import java.math.BigDecimal;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class PatientManualFormulaItemRequest {

    @NotNull(message = "药材ID不能为空")
    private Long herbId;

    @NotNull(message = "剂量不能为空")
    @DecimalMin(value = "0.1", message = "剂量必须大于0")
    private BigDecimal dosageG;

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

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
