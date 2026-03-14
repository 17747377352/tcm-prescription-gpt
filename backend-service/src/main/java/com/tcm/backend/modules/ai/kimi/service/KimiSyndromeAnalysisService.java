package com.tcm.backend.modules.ai.kimi.service;

import com.tcm.backend.modules.ai.kimi.vo.KimiSyndromeAnalysisVO;
import com.tcm.backend.modules.intake.dto.PatientIntakeSubmitRequest;

public interface KimiSyndromeAnalysisService {

    KimiSyndromeAnalysisVO analyze(PatientIntakeSubmitRequest request);
}
