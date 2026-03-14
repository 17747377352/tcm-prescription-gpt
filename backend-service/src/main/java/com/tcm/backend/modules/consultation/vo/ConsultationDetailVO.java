package com.tcm.backend.modules.consultation.vo;

import com.tcm.backend.modules.consultation.entity.ConsultationRecord;

public class ConsultationDetailVO extends ConsultationRecord {

    private String patientName;
    private ConsultationAnalysisDetailVO analysis;

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public ConsultationAnalysisDetailVO getAnalysis() {
        return analysis;
    }

    public void setAnalysis(ConsultationAnalysisDetailVO analysis) {
        this.analysis = analysis;
    }
}
