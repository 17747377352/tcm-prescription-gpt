package com.tcm.backend.modules.prescription.vo;

import com.tcm.backend.modules.prescription.entity.Prescription;

public class PrescriptionListVO extends Prescription {

    private String patientName;
    private String chiefComplaint;

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getChiefComplaint() {
        return chiefComplaint;
    }

    public void setChiefComplaint(String chiefComplaint) {
        this.chiefComplaint = chiefComplaint;
    }
}
