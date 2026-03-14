package com.tcm.backend.modules.consultation.controller;

import com.tcm.backend.common.model.ApiResponse;
import com.tcm.backend.modules.consultation.dto.ConsultationCreateRequest;
import com.tcm.backend.modules.consultation.dto.ConsultationQueryRequest;
import com.tcm.backend.modules.consultation.dto.ConsultationSaveRequest;
import com.tcm.backend.modules.consultation.vo.ConsultationDetailVO;
import com.tcm.backend.modules.consultation.service.ConsultationService;
import com.tcm.backend.modules.consultation.vo.ConsultationListVO;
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
@RequestMapping("/api/consultations")
public class ConsultationController {

    private final ConsultationService consultationService;

    public ConsultationController(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    @AdminPermissionRequired("consultation:view")
    @GetMapping
    public ApiResponse<List<ConsultationListVO>> listConsultations(ConsultationQueryRequest request) {
        return ApiResponse.success(consultationService.listConsultations(request));
    }

    @AdminPermissionRequired("consultation:edit")
    @PostMapping("/admin")
    public ApiResponse<Long> createConsultationByAdmin(@Valid @RequestBody ConsultationSaveRequest request) {
        return ApiResponse.success("问诊记录创建成功", consultationService.createConsultationByAdmin(request));
    }

    @AdminPermissionRequired("consultation:edit")
    @PutMapping("/{id}")
    public ApiResponse<Void> updateConsultation(@PathVariable("id") Long id,
                                                @Valid @RequestBody ConsultationSaveRequest request) {
        consultationService.updateConsultation(id, request);
        return ApiResponse.success("问诊记录更新成功", (Void) null);
    }

    @PostMapping
    public ApiResponse<Long> createConsultation(@Valid @RequestBody ConsultationCreateRequest request) {
        return ApiResponse.success("问诊记录创建成功", consultationService.createConsultation(request));
    }

    @AdminPermissionRequired("consultation:view")
    @GetMapping("/{id}")
    public ApiResponse<ConsultationDetailVO> getConsultation(@PathVariable("id") Long id) {
        return ApiResponse.success(consultationService.getConsultationDetail(id));
    }
}
