package com.tcm.backend.modules.intake.controller;

import com.tcm.backend.common.model.ApiResponse;
import com.tcm.backend.modules.intake.dto.PatientIntakeSubmitRequest;
import com.tcm.backend.modules.intake.dto.PatientManualFormulaItemRequest;
import com.tcm.backend.modules.intake.dto.PatientManualFormulaSubmitRequest;
import com.tcm.backend.modules.intake.service.PatientIntakeService;
import com.tcm.backend.modules.intake.vo.PatientIntakeSubmitVO;
import com.tcm.backend.modules.intake.vo.PatientManualFormulaCheckVO;
import com.tcm.backend.modules.intake.vo.PatientManualFormulaSubmitVO;
import java.util.List;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/patient-intake")
public class PatientIntakeController {

    private final PatientIntakeService patientIntakeService;

    public PatientIntakeController(PatientIntakeService patientIntakeService) {
        this.patientIntakeService = patientIntakeService;
    }

    @PostMapping("/submit")
    public ApiResponse<PatientIntakeSubmitVO> submit(@Valid @RequestBody PatientIntakeSubmitRequest request) {
        return ApiResponse.success("问诊提交成功", patientIntakeService.submit(request));
    }

    @GetMapping("/result/{resultToken}")
    public ApiResponse<PatientIntakeSubmitVO> getResult(@PathVariable("resultToken") String resultToken) {
        return ApiResponse.success(patientIntakeService.getResult(resultToken));
    }

    @PostMapping("/manual-formula/check")
    public ApiResponse<PatientManualFormulaCheckVO> checkManualFormula(
        @RequestBody List<PatientManualFormulaItemRequest> items) {
        return ApiResponse.success(patientIntakeService.checkManualFormula(items));
    }

    @PostMapping("/manual-formula/{resultToken}/submit")
    public ApiResponse<PatientManualFormulaSubmitVO> submitManualFormula(
        @PathVariable("resultToken") String resultToken,
        @Valid @RequestBody PatientManualFormulaSubmitRequest request) {
        return ApiResponse.success("自配方案已提交审核", patientIntakeService.submitManualFormula(resultToken, request));
    }
}
