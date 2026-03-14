package com.tcm.backend.modules.intake.service;

import com.tcm.backend.modules.intake.dto.PatientIntakeSubmitRequest;
import com.tcm.backend.modules.intake.dto.PatientManualFormulaSubmitRequest;
import com.tcm.backend.modules.intake.vo.PatientIntakeSubmitVO;
import com.tcm.backend.modules.intake.vo.PatientManualFormulaCheckVO;
import com.tcm.backend.modules.intake.vo.PatientManualFormulaSubmitVO;
import java.util.List;

public interface PatientIntakeService {

    PatientIntakeSubmitVO submit(PatientIntakeSubmitRequest request);

    PatientIntakeSubmitVO getResult(String resultToken);

    PatientManualFormulaCheckVO checkManualFormula(List<com.tcm.backend.modules.intake.dto.PatientManualFormulaItemRequest> items);

    PatientManualFormulaSubmitVO submitManualFormula(String resultToken, PatientManualFormulaSubmitRequest request);
}
