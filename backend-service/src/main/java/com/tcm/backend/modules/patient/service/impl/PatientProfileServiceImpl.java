package com.tcm.backend.modules.patient.service.impl;

import com.tcm.backend.common.exception.BusinessException;
import com.tcm.backend.modules.patient.dto.PatientCreateRequest;
import com.tcm.backend.modules.patient.dto.PatientQueryRequest;
import com.tcm.backend.modules.patient.dto.PatientSaveRequest;
import com.tcm.backend.modules.patient.entity.PatientProfile;
import com.tcm.backend.modules.patient.mapper.PatientProfileMapper;
import com.tcm.backend.modules.patient.service.PatientProfileService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class PatientProfileServiceImpl implements PatientProfileService {

    private final PatientProfileMapper patientProfileMapper;

    public PatientProfileServiceImpl(PatientProfileMapper patientProfileMapper) {
        this.patientProfileMapper = patientProfileMapper;
    }

    @Override
    public Long createPatient(PatientCreateRequest request) {
        PatientProfile patientProfile = new PatientProfile();
        patientProfile.setName(request.getName());
        patientProfile.setGender(request.getGender());
        patientProfile.setAge(request.getAge());
        patientProfile.setPhone(request.getPhone());
        patientProfile.setConstitutionType(request.getConstitutionType());
        patientProfile.setPregnancyStatus(request.getPregnancyStatus());
        patientProfile.setAllergyHistory(request.getAllergyHistory());
        patientProfile.setCurrentMedications(request.getCurrentMedications());
        patientProfile.setRemark(request.getRemark());
        patientProfile.setStatus("ACTIVE");
        patientProfileMapper.insert(patientProfile);
        return patientProfile.getId();
    }

    @Override
    public Long createPatientByAdmin(PatientSaveRequest request) {
        PatientProfile patientProfile = buildPatient(request);
        patientProfileMapper.insert(patientProfile);
        return patientProfile.getId();
    }

    @Override
    public void updatePatient(Long id, PatientSaveRequest request) {
        PatientProfile current = patientProfileMapper.selectById(id);
        if (current == null) {
            throw new BusinessException(404, "患者不存在");
        }
        PatientProfile patientProfile = buildPatient(request);
        patientProfile.setId(id);
        patientProfileMapper.updateById(patientProfile);
    }

    @Override
    public List<PatientProfile> listPatients(PatientQueryRequest request) {
        return patientProfileMapper.selectList(request);
    }

    @Override
    public PatientProfile getPatient(Long id) {
        PatientProfile patientProfile = patientProfileMapper.selectById(id);
        if (patientProfile == null) {
            throw new BusinessException(404, "患者不存在");
        }
        return patientProfile;
    }

    @Override
    public boolean exists(Long id) {
        return patientProfileMapper.countById(id) > 0;
    }

    private PatientProfile buildPatient(PatientSaveRequest request) {
        PatientProfile patientProfile = new PatientProfile();
        patientProfile.setName(request.getName());
        patientProfile.setGender(request.getGender());
        patientProfile.setAge(request.getAge());
        patientProfile.setPhone(request.getPhone());
        patientProfile.setConstitutionType(request.getConstitutionType());
        patientProfile.setPregnancyStatus(request.getPregnancyStatus());
        patientProfile.setAllergyHistory(request.getAllergyHistory());
        patientProfile.setCurrentMedications(request.getCurrentMedications());
        patientProfile.setRemark(request.getRemark());
        patientProfile.setStatus(StringUtils.hasText(request.getStatus()) ? request.getStatus() : "ACTIVE");
        return patientProfile;
    }
}
