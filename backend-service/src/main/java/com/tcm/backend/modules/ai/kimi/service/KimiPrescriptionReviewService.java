package com.tcm.backend.modules.ai.kimi.service;

import com.tcm.backend.modules.ai.kimi.vo.KimiPrescriptionReviewVO;
import com.tcm.backend.modules.consultation.vo.ConsultationDetailVO;
import com.tcm.backend.modules.prescription.dto.PrescriptionItemRequest;
import java.util.List;
import java.util.Map;

public interface KimiPrescriptionReviewService {

    KimiPrescriptionReviewVO review(ConsultationDetailVO consultation,
                                    List<PrescriptionItemRequest> items,
                                    Map<Long, String> herbNameMap);
}
