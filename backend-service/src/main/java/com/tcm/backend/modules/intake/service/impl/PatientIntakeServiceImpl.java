package com.tcm.backend.modules.intake.service.impl;

import com.tcm.backend.modules.ai.kimi.service.KimiSyndromeAnalysisService;
import com.tcm.backend.modules.ai.kimi.vo.KimiSyndromeAnalysisVO;
import com.tcm.backend.modules.consultation.dto.ConsultationCreateRequest;
import com.tcm.backend.modules.consultation.service.ConsultationService;
import com.tcm.backend.modules.consultation.vo.ConsultationDetailVO;
import com.tcm.backend.modules.intake.dto.PatientIntakeSubmitRequest;
import com.tcm.backend.modules.intake.service.PatientIntakeService;
import com.tcm.backend.modules.intake.vo.PatientPrescriptionSummaryVO;
import com.tcm.backend.modules.intake.vo.PatientIntakeSubmitVO;
import com.tcm.backend.modules.patient.dto.PatientCreateRequest;
import com.tcm.backend.modules.patient.entity.PatientProfile;
import com.tcm.backend.modules.patient.service.PatientProfileService;
import com.tcm.backend.modules.prescription.entity.Prescription;
import com.tcm.backend.modules.prescription.service.PrescriptionService;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PatientIntakeServiceImpl implements PatientIntakeService {

    private final PatientProfileService patientProfileService;
    private final ConsultationService consultationService;
    private final KimiSyndromeAnalysisService kimiSyndromeAnalysisService;
    private final PrescriptionService prescriptionService;

    public PatientIntakeServiceImpl(PatientProfileService patientProfileService,
                                    ConsultationService consultationService,
                                    KimiSyndromeAnalysisService kimiSyndromeAnalysisService,
                                    PrescriptionService prescriptionService) {
        this.patientProfileService = patientProfileService;
        this.consultationService = consultationService;
        this.kimiSyndromeAnalysisService = kimiSyndromeAnalysisService;
        this.prescriptionService = prescriptionService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PatientIntakeSubmitVO submit(PatientIntakeSubmitRequest request) {
        Long patientId = patientProfileService.createPatient(toPatientCreateRequest(request));
        Long consultationId = consultationService.createConsultation(toConsultationCreateRequest(request, patientId));
        String resultToken = UUID.randomUUID().toString().replace("-", "");
        consultationService.bindResultToken(consultationId, resultToken);

        try {
            KimiSyndromeAnalysisVO analysis = kimiSyndromeAnalysisService.analyze(request);
            consultationService.saveAiAnalysis(
                consultationId,
                analysis.getSyndrome(),
                analysis.getTreatmentPrinciple(),
                analysis.getConfidence(),
                "ANALYZED"
            );
            consultationService.saveAiAnalysisDetail(
                consultationId,
                analysis,
                "KIMI",
                "kimi-k2.5"
            );
        } catch (Exception exception) {
            // Submission still succeeds even if AI analysis fails.
        }

        return getResult(resultToken);
    }

    @Override
    public PatientIntakeSubmitVO getResult(String resultToken) {
        ConsultationDetailVO detail = consultationService.getConsultationDetailByResultToken(resultToken);
        PatientProfile patient = patientProfileService.getPatient(detail.getPatientId());

        PatientIntakeSubmitVO result = new PatientIntakeSubmitVO();
        result.setPatientId(patient.getId());
        result.setConsultationId(detail.getId());
        result.setResultToken(resultToken);
        result.setPatientName(patient.getName());
        result.setAge(patient.getAge());
        result.setConstitutionType(patient.getConstitutionType());
        result.setChiefComplaint(detail.getChiefComplaint());
        result.setSymptomTags(detail.getSymptomTags());
        result.setPulseType(detail.getPulseType());
        result.setEmergencyFlag(detail.getEmergencyFlag());
        result.setConsultationStatus(detail.getStatus());
        result.setSubmittedAt(detail.getCreatedAt());

        if (detail.getAnalysis() != null) {
            result.setAnalysisStatus("SUCCESS");
            result.setAnalysisMessage("已完成 AI 辨证分析。以下结果仅供中医药参考，建议由专业医师或药师复核。");
            result.setSyndrome(detail.getAnalysis().getSyndrome());
            result.setTreatmentPrinciple(detail.getAnalysis().getTreatmentPrinciple());
            result.setRecommendedFormulaName(detail.getAnalysis().getRecommendedFormulaName());
            result.setFormulaSummary(detail.getAnalysis().getFormulaSummary());
            result.setHerbs(detail.getAnalysis().getHerbs());
            result.setDecoctionMethod(detail.getAnalysis().getDecoctionMethod());
            result.setMedicationAdvice(detail.getAnalysis().getMedicationAdvice());
            result.setCautions(detail.getAnalysis().getCautions());
            result.setConfidence(detail.getAnalysis().getConfidence());
            result.setDisclaimer(detail.getAnalysis().getDisclaimer());
        } else {
            result.setAnalysisStatus("PENDING");
            result.setAnalysisMessage("问诊已提交，AI 结果暂未就绪，请稍后刷新结果页。");
        }

        Prescription prescription = prescriptionService.findLatestByConsultationAndSourceType(detail.getId(), "AI_RECOMMEND");
        if (prescription != null) {
            PatientPrescriptionSummaryVO prescriptionSummaryVO = new PatientPrescriptionSummaryVO();
            prescriptionSummaryVO.setPrescriptionId(prescription.getId());
            prescriptionSummaryVO.setPrescriptionNo(prescription.getPrescriptionNo());
            prescriptionSummaryVO.setSourceType(prescription.getSourceType());
            prescriptionSummaryVO.setStatus(prescription.getStatus());
            prescriptionSummaryVO.setTotalHerbCount(prescription.getTotalHerbCount());
            prescriptionSummaryVO.setRiskLevel(prescription.getRiskLevel());
            prescriptionSummaryVO.setAuditSummary(prescription.getAuditSummary());
            result.setPrescription(prescriptionSummaryVO);
        }
        return result;
    }

    private PatientCreateRequest toPatientCreateRequest(PatientIntakeSubmitRequest request) {
        PatientCreateRequest patientCreateRequest = new PatientCreateRequest();
        patientCreateRequest.setName(request.getPatientName());
        patientCreateRequest.setGender(request.getGender());
        patientCreateRequest.setAge(request.getAge());
        patientCreateRequest.setPhone(request.getPhone());
        patientCreateRequest.setConstitutionType(request.getConstitutionType());
        patientCreateRequest.setPregnancyStatus(request.getPregnancyStatus());
        patientCreateRequest.setAllergyHistory(request.getAllergyHistory());
        patientCreateRequest.setCurrentMedications(request.getCurrentMedications());
        patientCreateRequest.setRemark(request.getRemark());
        return patientCreateRequest;
    }

    private ConsultationCreateRequest toConsultationCreateRequest(PatientIntakeSubmitRequest request, Long patientId) {
        ConsultationCreateRequest consultationCreateRequest = new ConsultationCreateRequest();
        consultationCreateRequest.setPatientId(patientId);
        consultationCreateRequest.setChiefComplaint(request.getChiefComplaint());
        consultationCreateRequest.setSymptomTags(request.getSymptomTags());
        consultationCreateRequest.setTongueImageUrl(request.getTongueImageUrl());
        consultationCreateRequest.setPulseType(request.getPulseType());
        consultationCreateRequest.setEmergencyFlag(request.getEmergencyFlag());
        return consultationCreateRequest;
    }
}
