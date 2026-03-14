package com.tcm.backend.modules.prescription.service;

import com.tcm.backend.modules.prescription.dto.PrescriptionCreateRequest;
import com.tcm.backend.modules.prescription.dto.PrescriptionDraftUpdateRequest;
import com.tcm.backend.modules.prescription.dto.PrescriptionQueryRequest;
import com.tcm.backend.modules.prescription.dto.PrescriptionReviewCreateRequest;
import com.tcm.backend.modules.prescription.entity.Prescription;
import com.tcm.backend.modules.prescription.vo.PrescriptionDetailVO;
import com.tcm.backend.modules.prescription.vo.PrescriptionDraftGenerateVO;
import com.tcm.backend.modules.prescription.vo.PrescriptionListVO;
import java.util.List;

public interface PrescriptionService {

    Long createPrescription(PrescriptionCreateRequest request);

    PrescriptionDraftGenerateVO generateDraftFromConsultation(Long consultationId, Long createdBy);

    void updateDraft(Long prescriptionId, PrescriptionDraftUpdateRequest request);

    Prescription findLatestByConsultationAndSourceType(Long consultationId, String sourceType);

    Long addAiReviewDraft(Long prescriptionId, PrescriptionReviewCreateRequest request);

    PrescriptionDetailVO getPrescriptionDetail(Long id);

    List<PrescriptionListVO> listPrescriptions(PrescriptionQueryRequest request);

    List<Prescription> listByPatientId(Long patientId);

    Long addReview(Long prescriptionId, PrescriptionReviewCreateRequest request);
}
