package com.tcm.backend.modules.consultation.vo;

import com.tcm.backend.modules.consultation.entity.ConsultationRecord;

public class ConsultationListVO extends ConsultationRecord {

    private String patientName;

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }
}
