package com.tcm.backend.modules.consultation.service;

import com.tcm.backend.modules.consultation.dto.ConsultationCreateRequest;
import com.tcm.backend.modules.consultation.dto.ConsultationQueryRequest;
import com.tcm.backend.modules.consultation.dto.ConsultationSaveRequest;
import com.tcm.backend.modules.consultation.entity.ConsultationRecord;
import com.tcm.backend.modules.consultation.vo.ConsultationDetailVO;
import com.tcm.backend.modules.consultation.vo.ConsultationListVO;
import com.tcm.backend.modules.ai.kimi.vo.KimiSyndromeAnalysisVO;
import java.math.BigDecimal;
import java.util.List;

public interface ConsultationService {

    Long createConsultation(ConsultationCreateRequest request);

    Long createConsultationByAdmin(ConsultationSaveRequest request);

    void updateConsultation(Long id, ConsultationSaveRequest request);

    List<ConsultationListVO> listConsultations(ConsultationQueryRequest request);

    ConsultationDetailVO getConsultationDetail(Long id);

    ConsultationDetailVO getConsultationDetailByResultToken(String resultToken);

    ConsultationRecord getConsultation(Long id);

    ConsultationRecord getConsultationByResultToken(String resultToken);

    void bindResultToken(Long id, String resultToken);

    void saveAiAnalysis(Long id, String syndrome, String treatmentPrinciple, BigDecimal confidence, String status);

    void saveAiAnalysisDetail(Long id, KimiSyndromeAnalysisVO analysis, String provider, String modelName);

    boolean exists(Long id);
}
