package com.tcm.backend.modules.intake.vo;

import java.util.List;

public class PatientManualFormulaCheckVO {

    private String riskLevel;
    private List<ManualFormulaWarningVO> warnings;

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public List<ManualFormulaWarningVO> getWarnings() {
        return warnings;
    }

    public void setWarnings(List<ManualFormulaWarningVO> warnings) {
        this.warnings = warnings;
    }
}
