package com.tcm.backend.modules.patient.service;

import com.tcm.backend.modules.patient.dto.PatientCreateRequest;
import com.tcm.backend.modules.patient.dto.PatientQueryRequest;
import com.tcm.backend.modules.patient.dto.PatientSaveRequest;
import com.tcm.backend.modules.patient.entity.PatientProfile;
import java.util.List;

public interface PatientProfileService {

    Long createPatient(PatientCreateRequest request);

    Long createPatientByAdmin(PatientSaveRequest request);

    void updatePatient(Long id, PatientSaveRequest request);

    List<PatientProfile> listPatients(PatientQueryRequest request);

    PatientProfile getPatient(Long id);

    boolean exists(Long id);
}
