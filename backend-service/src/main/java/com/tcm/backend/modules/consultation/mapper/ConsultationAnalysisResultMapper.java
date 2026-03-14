package com.tcm.backend.modules.consultation.mapper;

import com.tcm.backend.modules.consultation.entity.ConsultationAnalysisResult;

public interface ConsultationAnalysisResultMapper {

    int insert(ConsultationAnalysisResult record);

    int updateByConsultationId(ConsultationAnalysisResult record);

    int countByConsultationId(Long consultationId);

    ConsultationAnalysisResult selectByConsultationId(Long consultationId);
}
