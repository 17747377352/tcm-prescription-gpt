package com.tcm.backend.modules.intake.dto;

import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;

public class PatientManualFormulaSubmitRequest {

    @Valid
    @NotEmpty(message = "自配药材不能为空")
    private List<PatientManualFormulaItemRequest> items;

    public List<PatientManualFormulaItemRequest> getItems() {
        return items;
    }

    public void setItems(List<PatientManualFormulaItemRequest> items) {
        this.items = items;
    }
}
