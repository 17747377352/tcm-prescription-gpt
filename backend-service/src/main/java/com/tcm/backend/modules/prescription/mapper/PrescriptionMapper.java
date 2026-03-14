package com.tcm.backend.modules.prescription.mapper;

import com.tcm.backend.modules.prescription.entity.Prescription;
import com.tcm.backend.modules.prescription.entity.PrescriptionItem;
import com.tcm.backend.modules.prescription.entity.PrescriptionReview;
import com.tcm.backend.modules.prescription.dto.PrescriptionQueryRequest;
import com.tcm.backend.modules.prescription.dto.PrescriptionDraftUpdateRequest;
import com.tcm.backend.modules.prescription.vo.PrescriptionDetailVO;
import com.tcm.backend.modules.prescription.vo.PrescriptionListVO;
import java.util.List;

public interface PrescriptionMapper {

    int insertPrescription(Prescription prescription);

    int batchInsertItems(List<PrescriptionItem> items);

    Prescription selectById(Long id);

    Prescription selectLatestByConsultationAndSourceType(Prescription prescription);

    List<PrescriptionListVO> selectList(PrescriptionQueryRequest request);

    List<Prescription> selectByPatientId(Long patientId);

    PrescriptionDetailVO selectDetailById(Long id);

    List<PrescriptionItem> selectItemsByPrescriptionId(Long prescriptionId);

    int insertReview(PrescriptionReview review);

    int updateStatusAndSummary(Prescription prescription);

    int updateDraftById(Prescription prescription);

    int deleteItemsByPrescriptionId(Long prescriptionId);

    List<PrescriptionReview> selectReviewsByPrescriptionId(Long prescriptionId);
}
