package com.tcm.backend.modules.prescription.controller;

import com.tcm.backend.common.model.ApiResponse;
import com.tcm.backend.modules.prescription.dto.PrescriptionCreateRequest;
import com.tcm.backend.modules.prescription.dto.PrescriptionDraftUpdateRequest;
import com.tcm.backend.modules.prescription.dto.PrescriptionQueryRequest;
import com.tcm.backend.modules.prescription.dto.PrescriptionReviewCreateRequest;
import com.tcm.backend.modules.prescription.service.PrescriptionService;
import com.tcm.backend.modules.prescription.vo.PrescriptionDetailVO;
import com.tcm.backend.modules.prescription.vo.PrescriptionDraftGenerateVO;
import com.tcm.backend.modules.prescription.vo.PrescriptionListVO;
import com.tcm.backend.modules.system.auth.AdminAuthContext;
import com.tcm.backend.modules.system.auth.AdminAuthContextHolder;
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
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @AdminPermissionRequired("prescription:view")
    @GetMapping
    public ApiResponse<List<PrescriptionListVO>> listPrescriptions(PrescriptionQueryRequest request) {
        return ApiResponse.success(prescriptionService.listPrescriptions(request));
    }

    @AdminPermissionRequired("prescription:review")
    @PostMapping("/generate-from-consultation/{consultationId}")
    public ApiResponse<PrescriptionDraftGenerateVO> generateFromConsultation(@PathVariable("consultationId") Long consultationId) {
        AdminAuthContext context = AdminAuthContextHolder.get();
        Long createdBy = context == null ? null : context.getUserId();
        return ApiResponse.success(
            prescriptionService.generateDraftFromConsultation(consultationId, createdBy)
        );
    }

    @PostMapping
    public ApiResponse<Long> createPrescription(@Valid @RequestBody PrescriptionCreateRequest request) {
        return ApiResponse.success("处方创建成功", prescriptionService.createPrescription(request));
    }

    @AdminPermissionRequired("prescription:review")
    @PutMapping("/{id}/draft")
    public ApiResponse<Void> updateDraft(@PathVariable("id") Long id,
                                         @Valid @RequestBody PrescriptionDraftUpdateRequest request) {
        prescriptionService.updateDraft(id, request);
        return ApiResponse.success("处方草稿更新成功", (Void) null);
    }

    @AdminPermissionRequired("prescription:view")
    @GetMapping("/{id}")
    public ApiResponse<PrescriptionDetailVO> getPrescription(@PathVariable("id") Long id) {
        return ApiResponse.success(prescriptionService.getPrescriptionDetail(id));
    }

    @AdminPermissionRequired("prescription:review")
    @PostMapping("/{id}/reviews")
    public ApiResponse<Long> addReview(@PathVariable("id") Long id,
                                       @Valid @RequestBody PrescriptionReviewCreateRequest request) {
        return ApiResponse.success("审核记录创建成功", prescriptionService.addReview(id, request));
    }
}
