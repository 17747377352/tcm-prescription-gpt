package com.tcm.backend.modules.patient.mapper;

import com.tcm.backend.modules.patient.dto.PatientQueryRequest;
import com.tcm.backend.modules.patient.entity.PatientProfile;
import java.util.List;

public interface PatientProfileMapper {

    int insert(PatientProfile patientProfile);

    int updateById(PatientProfile patientProfile);

    List<PatientProfile> selectList(PatientQueryRequest request);

    PatientProfile selectById(Long id);

    int countById(Long id);
}
