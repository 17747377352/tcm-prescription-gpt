package com.tcm.backend.modules.intake.service;

import com.tcm.backend.modules.intake.dto.PatientIntakeSubmitRequest;
import com.tcm.backend.modules.intake.vo.PatientIntakeSubmitVO;

public interface PatientIntakeService {

    PatientIntakeSubmitVO submit(PatientIntakeSubmitRequest request);

    PatientIntakeSubmitVO getResult(String resultToken);
}
