package com.tcm.backend.modules.prescription.vo;

import com.tcm.backend.modules.prescription.entity.Prescription;
import com.tcm.backend.modules.prescription.entity.PrescriptionItem;
import com.tcm.backend.modules.prescription.entity.PrescriptionReview;
import java.util.List;

public class PrescriptionDetailVO extends Prescription {

    private String patientName;
    private String chiefComplaint;
    private List<PrescriptionItem> items;
    private List<PrescriptionReview> reviews;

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

    public List<PrescriptionItem> getItems() {
        return items;
    }

    public void setItems(List<PrescriptionItem> items) {
        this.items = items;
    }

    public List<PrescriptionReview> getReviews() {
        return reviews;
    }

    public void setReviews(List<PrescriptionReview> reviews) {
        this.reviews = reviews;
    }
}
