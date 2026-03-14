package com.tcm.backend.modules.patient.controller;

import com.tcm.backend.common.model.ApiResponse;
import com.tcm.backend.modules.patient.dto.PatientCreateRequest;
import com.tcm.backend.modules.patient.dto.PatientQueryRequest;
import com.tcm.backend.modules.patient.dto.PatientSaveRequest;
import com.tcm.backend.modules.patient.entity.PatientProfile;
import com.tcm.backend.modules.patient.service.PatientProfileService;
import com.tcm.backend.modules.system.auth.AdminPermissionRequired;
import java.util.List;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/patients")
public class PatientProfileController {

    private final PatientProfileService patientProfileService;

    public PatientProfileController(PatientProfileService patientProfileService) {
        this.patientProfileService = patientProfileService;
    }

    @AdminPermissionRequired("patient:view")
    @GetMapping
    public ApiResponse<List<PatientProfile>> listPatients(PatientQueryRequest request) {
        return ApiResponse.success(patientProfileService.listPatients(request));
    }

    @AdminPermissionRequired("patient:edit")
    @PostMapping("/admin")
    public ApiResponse<Long> createPatientByAdmin(@Valid @RequestBody PatientSaveRequest request) {
        return ApiResponse.success("患者创建成功", patientProfileService.createPatientByAdmin(request));
    }

    @AdminPermissionRequired("patient:edit")
    @PutMapping("/{id}")
    public ApiResponse<Void> updatePatient(@PathVariable("id") Long id, @Valid @RequestBody PatientSaveRequest request) {
        patientProfileService.updatePatient(id, request);
        return ApiResponse.success("患者更新成功", (Void) null);
    }

    @PostMapping
    public ApiResponse<Long> createPatient(@Valid @RequestBody PatientCreateRequest request) {
        return ApiResponse.success("患者创建成功", patientProfileService.createPatient(request));
    }

    @AdminPermissionRequired("patient:view")
    @GetMapping("/{id}")
    public ApiResponse<PatientProfile> getPatient(@PathVariable("id") Long id) {
        return ApiResponse.success(patientProfileService.getPatient(id));
    }
}
