package com.tcm.backend.modules.intake.service.impl;

import com.tcm.backend.modules.ai.kimi.service.KimiPrescriptionReviewService;
import com.tcm.backend.modules.ai.kimi.service.KimiSyndromeAnalysisService;
import com.tcm.backend.modules.ai.kimi.vo.KimiPrescriptionReviewVO;
import com.tcm.backend.modules.ai.kimi.vo.KimiSyndromeAnalysisVO;
import com.tcm.backend.modules.consultation.dto.ConsultationCreateRequest;
import com.tcm.backend.modules.consultation.service.ConsultationService;
import com.tcm.backend.modules.consultation.vo.ConsultationDetailVO;
import com.tcm.backend.modules.herb.entity.Herb;
import com.tcm.backend.modules.herb.entity.HerbPairContraindication;
import com.tcm.backend.modules.herb.service.HerbService;
import com.tcm.backend.modules.intake.dto.PatientIntakeSubmitRequest;
import com.tcm.backend.modules.intake.dto.PatientManualFormulaItemRequest;
import com.tcm.backend.modules.intake.dto.PatientManualFormulaSubmitRequest;
import com.tcm.backend.modules.intake.service.PatientIntakeService;
import com.tcm.backend.modules.intake.vo.ManualFormulaWarningVO;
import com.tcm.backend.modules.intake.vo.PatientIntakeSubmitVO;
import com.tcm.backend.modules.intake.vo.PatientManualFormulaCheckVO;
import com.tcm.backend.modules.intake.vo.PatientManualFormulaSubmitVO;
import com.tcm.backend.modules.intake.vo.PatientPrescriptionSummaryVO;
import com.tcm.backend.modules.patient.dto.PatientCreateRequest;
import com.tcm.backend.modules.patient.entity.PatientProfile;
import com.tcm.backend.modules.patient.service.PatientProfileService;
import com.tcm.backend.modules.prescription.dto.PrescriptionCreateRequest;
import com.tcm.backend.modules.prescription.dto.PrescriptionItemRequest;
import com.tcm.backend.modules.prescription.dto.PrescriptionReviewCreateRequest;
import com.tcm.backend.modules.prescription.entity.Prescription;
import com.tcm.backend.modules.prescription.service.PrescriptionService;
import com.tcm.backend.modules.prescription.vo.PrescriptionDetailVO;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PatientIntakeServiceImpl implements PatientIntakeService {

    private final PatientProfileService patientProfileService;
    private final ConsultationService consultationService;
    private final KimiSyndromeAnalysisService kimiSyndromeAnalysisService;
    private final KimiPrescriptionReviewService kimiPrescriptionReviewService;
    private final PrescriptionService prescriptionService;
    private final HerbService herbService;

    public PatientIntakeServiceImpl(PatientProfileService patientProfileService,
                                    ConsultationService consultationService,
                                    KimiSyndromeAnalysisService kimiSyndromeAnalysisService,
                                    KimiPrescriptionReviewService kimiPrescriptionReviewService,
                                    PrescriptionService prescriptionService,
                                    HerbService herbService) {
        this.patientProfileService = patientProfileService;
        this.consultationService = consultationService;
        this.kimiSyndromeAnalysisService = kimiSyndromeAnalysisService;
        this.kimiPrescriptionReviewService = kimiPrescriptionReviewService;
        this.prescriptionService = prescriptionService;
        this.herbService = herbService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PatientIntakeSubmitVO submit(PatientIntakeSubmitRequest request) {
        // Persist the patient and consultation first, then attach a public-facing result token
        // so the patient can refresh the result page without exposing internal numeric ids.
        Long patientId = patientProfileService.createPatient(toPatientCreateRequest(request));
        Long consultationId = consultationService.createConsultation(toConsultationCreateRequest(request, patientId));
        String resultToken = UUID.randomUUID().toString().replace("-", "");
        consultationService.bindResultToken(consultationId, resultToken);

        try {
            // AI analysis is best-effort. Intake submission itself should still succeed even if
            // the model is temporarily unavailable.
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
        // The result view is a merged projection spanning patient profile, consultation,
        // AI analysis, and any downstream prescription summaries.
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

        Prescription aiPrescription = prescriptionService.findLatestByConsultationAndSourceType(detail.getId(), "AI_RECOMMEND");
        if (aiPrescription != null) {
            result.setPrescription(buildPrescriptionSummary(aiPrescription));
        }

        Prescription manualPrescription = prescriptionService.findLatestByConsultationAndSourceType(detail.getId(), "MANUAL");
        if (manualPrescription != null) {
            result.setManualPrescription(buildPrescriptionSummary(manualPrescription));
        }
        return result;
    }

    @Override
    public PatientManualFormulaCheckVO checkManualFormula(List<PatientManualFormulaItemRequest> items) {
        // Run lightweight deterministic checks first so the patient gets immediate feedback
        // before the slower AI review stage.
        Map<Long, Herb> herbMap = herbService.getHerbMap(extractHerbIds(items));
        List<ManualFormulaWarningVO> warnings = new ArrayList<ManualFormulaWarningVO>();
        Map<String, Boolean> warningKeys = new LinkedHashMap<String, Boolean>();
        String riskLevel = "LOW";

        for (PatientManualFormulaItemRequest item : items) {
            Herb herb = herbMap.get(item.getHerbId());
            if (herb == null) {
                continue;
            }
            if (herb.getDosageMinG() != null && item.getDosageG().compareTo(herb.getDosageMinG()) < 0) {
                warnings.add(buildWarning("DOSAGE", "MEDIUM", herb.getName() + " 剂量低于常用下限"));
                riskLevel = maxRisk(riskLevel, "MEDIUM");
            }
            if (herb.getDosageMaxG() != null && item.getDosageG().compareTo(herb.getDosageMaxG()) > 0) {
                warnings.add(buildWarning("DOSAGE", "HIGH", herb.getName() + " 剂量超过常用上限"));
                riskLevel = maxRisk(riskLevel, "HIGH");
            }
            for (HerbPairContraindication contraindication : herbService.listContraindications(item.getHerbId())) {
                Long anotherId = item.getHerbId().equals(contraindication.getHerbId())
                    ? contraindication.getConflictHerbId()
                    : contraindication.getHerbId();
                if (containsHerb(items, anotherId)) {
                    String key = item.getHerbId() + "-" + anotherId + "-" + contraindication.getConflictType();
                    if (!warningKeys.containsKey(key)) {
                        warningKeys.put(key, true);
                        warnings.add(buildWarning(
                            "COMPATIBILITY",
                            contraindication.getRiskLevel(),
                            contraindication.getHerbName() + " 与 " + contraindication.getConflictHerbName() + " 存在"
                                + contraindication.getConflictType() + "风险"
                        ));
                        riskLevel = maxRisk(riskLevel, contraindication.getRiskLevel());
                    }
                }
            }
        }

        PatientManualFormulaCheckVO result = new PatientManualFormulaCheckVO();
        result.setRiskLevel(riskLevel);
        result.setWarnings(warnings);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PatientManualFormulaSubmitVO submitManualFormula(String resultToken, PatientManualFormulaSubmitRequest request) {
        // Patient self-mixing always creates a separate MANUAL prescription branch rather than
        // mutating the AI-generated draft.
        ConsultationDetailVO consultation = consultationService.getConsultationDetailByResultToken(resultToken);
        PatientManualFormulaCheckVO checkVO = checkManualFormula(request.getItems());

        PrescriptionCreateRequest createRequest = new PrescriptionCreateRequest();
        createRequest.setPatientId(consultation.getPatientId());
        createRequest.setConsultationRecordId(consultation.getId());
        createRequest.setSourceType("MANUAL");
        createRequest.setSyndrome(consultation.getAiSyndrome());
        createRequest.setTreatmentPrinciple(consultation.getAiTreatmentPrinciple());
        createRequest.setRiskLevel(checkVO.getRiskLevel());
        createRequest.setAuditSummary("患者自配方案，待 AI 审核");
        createRequest.setItems(toPrescriptionItems(request.getItems()));
        Long prescriptionId = prescriptionService.createPrescription(createRequest);

        Map<Long, Herb> herbMap = herbService.getHerbMap(extractHerbIds(request.getItems()));
        Map<Long, String> herbNameMap = new LinkedHashMap<Long, String>();
        for (Map.Entry<Long, Herb> entry : herbMap.entrySet()) {
            herbNameMap.put(entry.getKey(), entry.getValue().getName());
        }

        KimiPrescriptionReviewVO reviewVO = kimiPrescriptionReviewService.review(
            consultation,
            toPrescriptionItems(request.getItems()),
            herbNameMap
        );
        // Reuse the common prescription review table so AI and pharmacist audits stay traceable
        // in the same downstream workflow.
        PrescriptionReviewCreateRequest reviewCreateRequest = new PrescriptionReviewCreateRequest();
        reviewCreateRequest.setReviewType("AI");
        reviewCreateRequest.setSafetyScore(reviewVO.getSafetyScore());
        reviewCreateRequest.setRationalityScore(reviewVO.getRationalityScore());
        reviewCreateRequest.setEffectivenessScore(reviewVO.getEffectivenessScore());
        reviewCreateRequest.setPersonalizationScore(reviewVO.getPersonalizationScore());
        reviewCreateRequest.setConclusion(reviewVO.getConclusion());
        reviewCreateRequest.setRiskAlerts(joinList(reviewVO.getRiskAlerts()));
        reviewCreateRequest.setEvidenceRefs(joinList(reviewVO.getEvidenceRefs()));
        prescriptionService.addAiReviewDraft(prescriptionId, reviewCreateRequest);

        Prescription saved = prescriptionService.findLatestByConsultationAndSourceType(consultation.getId(), "MANUAL");
        PatientManualFormulaSubmitVO result = new PatientManualFormulaSubmitVO();
        result.setPrescriptionId(prescriptionId);
        result.setPrescriptionNo(saved == null ? null : saved.getPrescriptionNo());
        result.setPrescriptionStatus(saved == null ? "DRAFT" : saved.getStatus());
        result.setRiskLevel(reviewVO.getRiskLevel());
        result.setReviewConclusion(reviewVO.getConclusion());
        result.setReviewRiskAlerts(joinList(reviewVO.getRiskAlerts()));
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

    private List<Long> extractHerbIds(List<PatientManualFormulaItemRequest> items) {
        List<Long> herbIds = new ArrayList<Long>();
        for (PatientManualFormulaItemRequest item : items) {
            herbIds.add(item.getHerbId());
        }
        return herbIds;
    }

    private boolean containsHerb(List<PatientManualFormulaItemRequest> items, Long herbId) {
        for (PatientManualFormulaItemRequest item : items) {
            if (herbId.equals(item.getHerbId())) {
                return true;
            }
        }
        return false;
    }

    private ManualFormulaWarningVO buildWarning(String type, String level, String message) {
        ManualFormulaWarningVO warningVO = new ManualFormulaWarningVO();
        warningVO.setType(type);
        warningVO.setLevel(level);
        warningVO.setMessage(message);
        return warningVO;
    }

    private String maxRisk(String current, String candidate) {
        return riskWeight(candidate) > riskWeight(current) ? candidate : current;
    }

    private int riskWeight(String riskLevel) {
        if ("HIGH".equalsIgnoreCase(riskLevel)) {
            return 3;
        }
        if ("MEDIUM".equalsIgnoreCase(riskLevel)) {
            return 2;
        }
        return 1;
    }

    private List<PrescriptionItemRequest> toPrescriptionItems(List<PatientManualFormulaItemRequest> items) {
        List<PrescriptionItemRequest> prescriptionItems = new ArrayList<PrescriptionItemRequest>();
        int index = 1;
        for (PatientManualFormulaItemRequest item : items) {
            PrescriptionItemRequest request = new PrescriptionItemRequest();
            request.setHerbId(item.getHerbId());
            request.setDosageG(item.getDosageG());
            request.setDecoctionSequence(index++);
            request.setNotes(item.getNotes());
            prescriptionItems.add(request);
        }
        return prescriptionItems;
    }

    private String joinList(List<String> values) {
        if (values == null || values.isEmpty()) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                builder.append('\n');
            }
            builder.append(values.get(i));
        }
        return builder.toString();
    }

    private PatientPrescriptionSummaryVO buildPrescriptionSummary(Prescription prescription) {
        // Patient-side pages only need the latest review snapshot, not the full review history.
        PrescriptionDetailVO detail = prescriptionService.getPrescriptionDetail(prescription.getId());
        PatientPrescriptionSummaryVO summary = new PatientPrescriptionSummaryVO();
        summary.setPrescriptionId(detail.getId());
        summary.setPrescriptionNo(detail.getPrescriptionNo());
        summary.setSourceType(detail.getSourceType());
        summary.setStatus(detail.getStatus());
        summary.setTotalHerbCount(detail.getTotalHerbCount());
        summary.setRiskLevel(detail.getRiskLevel());
        summary.setAuditSummary(detail.getAuditSummary());
        if (detail.getReviews() != null && !detail.getReviews().isEmpty()) {
            summary.setLatestReviewType(detail.getReviews().get(0).getReviewType());
            summary.setLatestReviewConclusion(detail.getReviews().get(0).getConclusion());
            summary.setLatestRiskAlerts(detail.getReviews().get(0).getRiskAlerts());
        }
        return summary;
    }
}
