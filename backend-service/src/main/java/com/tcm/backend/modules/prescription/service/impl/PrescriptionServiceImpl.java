package com.tcm.backend.modules.prescription.service.impl;

import com.tcm.backend.common.exception.BusinessException;
import com.tcm.backend.modules.ai.kimi.vo.KimiRecommendationHerbVO;
import com.tcm.backend.modules.consultation.service.ConsultationService;
import com.tcm.backend.modules.consultation.vo.ConsultationDetailVO;
import com.tcm.backend.modules.herb.entity.Herb;
import com.tcm.backend.modules.herb.service.HerbService;
import com.tcm.backend.modules.patient.service.PatientProfileService;
import com.tcm.backend.modules.prescription.dto.PrescriptionCreateRequest;
import com.tcm.backend.modules.prescription.dto.PrescriptionDraftUpdateRequest;
import com.tcm.backend.modules.prescription.dto.PrescriptionItemRequest;
import com.tcm.backend.modules.prescription.dto.PrescriptionQueryRequest;
import com.tcm.backend.modules.prescription.dto.PrescriptionReviewCreateRequest;
import com.tcm.backend.modules.prescription.entity.Prescription;
import com.tcm.backend.modules.prescription.entity.PrescriptionItem;
import com.tcm.backend.modules.prescription.entity.PrescriptionReview;
import com.tcm.backend.modules.prescription.mapper.PrescriptionMapper;
import com.tcm.backend.modules.prescription.service.PrescriptionService;
import com.tcm.backend.modules.prescription.vo.PrescriptionDetailVO;
import com.tcm.backend.modules.prescription.vo.PrescriptionDraftGenerateVO;
import com.tcm.backend.modules.prescription.vo.PrescriptionListVO;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class PrescriptionServiceImpl implements PrescriptionService {

    private static final DateTimeFormatter NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final PrescriptionMapper prescriptionMapper;
    private final PatientProfileService patientProfileService;
    private final ConsultationService consultationService;
    private final HerbService herbService;

    public PrescriptionServiceImpl(PrescriptionMapper prescriptionMapper,
                                   PatientProfileService patientProfileService,
                                   ConsultationService consultationService,
                                   HerbService herbService) {
        this.prescriptionMapper = prescriptionMapper;
        this.patientProfileService = patientProfileService;
        this.consultationService = consultationService;
        this.herbService = herbService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPrescription(PrescriptionCreateRequest request) {
        if (!patientProfileService.exists(request.getPatientId())) {
            throw new BusinessException(404, "患者不存在");
        }
        if (request.getConsultationRecordId() != null && !consultationService.exists(request.getConsultationRecordId())) {
            throw new BusinessException(404, "问诊记录不存在");
        }

        List<Long> herbIds = new ArrayList<Long>();
        BigDecimal totalDose = BigDecimal.ZERO;
        for (PrescriptionItemRequest itemRequest : request.getItems()) {
            herbIds.add(itemRequest.getHerbId());
            totalDose = totalDose.add(itemRequest.getDosageG());
        }
        Map<Long, Herb> herbMap = herbService.getHerbMap(herbIds);
        if (herbMap.size() != herbIds.size()) {
            throw new BusinessException("处方中存在无效药材");
        }

        Prescription prescription = new Prescription();
        prescription.setPrescriptionNo(generatePrescriptionNo());
        prescription.setSourceType(request.getSourceType());
        prescription.setPatientId(request.getPatientId());
        prescription.setConsultationRecordId(request.getConsultationRecordId());
        prescription.setSyndrome(request.getSyndrome());
        prescription.setTreatmentPrinciple(request.getTreatmentPrinciple());
        prescription.setStatus("DRAFT");
        prescription.setTotalHerbCount(request.getItems().size());
        prescription.setTotalDoseG(totalDose);
        prescription.setRiskLevel(request.getRiskLevel());
        prescription.setAuditSummary(request.getAuditSummary());
        prescription.setDecoctionMethod(request.getDecoctionMethod());
        prescription.setMedicationAdvice(request.getMedicationAdvice());
        prescription.setCreatedBy(request.getCreatedBy());
        prescriptionMapper.insertPrescription(prescription);

        List<PrescriptionItem> items = new ArrayList<PrescriptionItem>();
        for (PrescriptionItemRequest itemRequest : request.getItems()) {
            PrescriptionItem item = new PrescriptionItem();
            item.setPrescriptionId(prescription.getId());
            item.setHerbId(itemRequest.getHerbId());
            item.setHerbNameSnapshot(herbMap.get(itemRequest.getHerbId()).getName());
            item.setDosageG(itemRequest.getDosageG());
            item.setRoleType(itemRequest.getRoleType());
            item.setDecoctionSequence(itemRequest.getDecoctionSequence());
            item.setNotes(itemRequest.getNotes());
            items.add(item);
        }
        prescriptionMapper.batchInsertItems(items);
        return prescription.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PrescriptionDraftGenerateVO generateDraftFromConsultation(Long consultationId, Long createdBy) {
        ConsultationDetailVO consultation = consultationService.getConsultationDetail(consultationId);
        if (consultation.getAnalysis() == null) {
            throw new BusinessException(400, "当前问诊尚未生成 AI 辨证结果");
        }
        if (consultation.getAnalysis().getHerbs() == null || consultation.getAnalysis().getHerbs().isEmpty()) {
            throw new BusinessException(400, "AI 结果中没有可生成处方的药材");
        }

        Prescription query = new Prescription();
        query.setConsultationRecordId(consultationId);
        query.setSourceType("AI_RECOMMEND");
        Prescription existing = prescriptionMapper.selectLatestByConsultationAndSourceType(query);
        // Reuse the existing draft so repeated clicks do not create duplicate AI prescriptions.
        if (existing != null) {
            return buildDraftResult(existing.getId(), existing.getPrescriptionNo(), "已存在处方草稿，已直接返回");
        }

        Prescription prescription = new Prescription();
        prescription.setPrescriptionNo(generatePrescriptionNo());
        prescription.setSourceType("AI_RECOMMEND");
        prescription.setPatientId(consultation.getPatientId());
        prescription.setConsultationRecordId(consultationId);
        prescription.setSyndrome(consultation.getAnalysis().getSyndrome());
        prescription.setTreatmentPrinciple(consultation.getAnalysis().getTreatmentPrinciple());
        prescription.setStatus("DRAFT");
        prescription.setRiskLevel(buildRiskLevel(consultation));
        prescription.setAuditSummary("由 AI 辨证结果自动生成的处方草稿，待人工审核。");
        prescription.setDecoctionMethod(consultation.getAnalysis().getDecoctionMethod());
        prescription.setMedicationAdvice(consultation.getAnalysis().getMedicationAdvice());
        prescription.setCreatedBy(createdBy);

        List<PrescriptionItem> items = new ArrayList<PrescriptionItem>();
        BigDecimal totalDose = BigDecimal.ZERO;
        int index = 1;
        for (KimiRecommendationHerbVO herbRecommendation : consultation.getAnalysis().getHerbs()) {
            // Draft generation tolerates missing master data by creating temporary herb rows.
            Long herbId = herbService.resolveHerbIdForDraft(herbRecommendation.getName(), herbRecommendation.getCaution());
            BigDecimal dosage = herbRecommendation.getDosageG() == null ? new BigDecimal("6.0") : herbRecommendation.getDosageG();
            totalDose = totalDose.add(dosage);

            PrescriptionItem item = new PrescriptionItem();
            item.setHerbId(herbId);
            item.setHerbNameSnapshot(herbRecommendation.getName());
            item.setDosageG(dosage);
            item.setDecoctionSequence(index++);
            item.setNotes(buildDraftItemNote(herbRecommendation));
            items.add(item);
        }

        prescription.setTotalHerbCount(items.size());
        prescription.setTotalDoseG(totalDose);
        prescriptionMapper.insertPrescription(prescription);

        for (PrescriptionItem item : items) {
            item.setPrescriptionId(prescription.getId());
        }
        prescriptionMapper.batchInsertItems(items);
        return buildDraftResult(prescription.getId(), prescription.getPrescriptionNo(), "处方草稿已生成");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDraft(Long prescriptionId, PrescriptionDraftUpdateRequest request) {
        Prescription current = prescriptionMapper.selectById(prescriptionId);
        if (current == null) {
            throw new BusinessException(404, "处方不存在");
        }
        if (!"DRAFT".equals(current.getStatus())) {
            throw new BusinessException(400, "仅草稿状态的处方允许编辑");
        }

        List<Long> herbIds = new ArrayList<Long>();
        BigDecimal totalDose = BigDecimal.ZERO;
        for (PrescriptionItemRequest itemRequest : request.getItems()) {
            herbIds.add(itemRequest.getHerbId());
            totalDose = totalDose.add(itemRequest.getDosageG());
        }
        Map<Long, Herb> herbMap = herbService.getHerbMap(herbIds);
        if (herbMap.size() != herbIds.size()) {
            throw new BusinessException("处方中存在无效药材");
        }

        Prescription update = new Prescription();
        update.setId(prescriptionId);
        update.setSyndrome(request.getSyndrome());
        update.setTreatmentPrinciple(request.getTreatmentPrinciple());
        update.setTotalHerbCount(request.getItems().size());
        update.setTotalDoseG(totalDose);
        update.setRiskLevel(request.getRiskLevel());
        update.setAuditSummary(request.getAuditSummary());
        update.setDecoctionMethod(request.getDecoctionMethod());
        update.setMedicationAdvice(request.getMedicationAdvice());
        prescriptionMapper.updateDraftById(update);

        // Draft editing uses full replacement so ordering and removed herbs stay consistent.
        prescriptionMapper.deleteItemsByPrescriptionId(prescriptionId);

        List<PrescriptionItem> items = new ArrayList<PrescriptionItem>();
        for (PrescriptionItemRequest itemRequest : request.getItems()) {
            PrescriptionItem item = new PrescriptionItem();
            item.setPrescriptionId(prescriptionId);
            item.setHerbId(itemRequest.getHerbId());
            item.setHerbNameSnapshot(herbMap.get(itemRequest.getHerbId()).getName());
            item.setDosageG(itemRequest.getDosageG());
            item.setRoleType(itemRequest.getRoleType());
            item.setDecoctionSequence(itemRequest.getDecoctionSequence());
            item.setNotes(itemRequest.getNotes());
            items.add(item);
        }
        prescriptionMapper.batchInsertItems(items);
    }

    @Override
    public Prescription findLatestByConsultationAndSourceType(Long consultationId, String sourceType) {
        Prescription query = new Prescription();
        query.setConsultationRecordId(consultationId);
        query.setSourceType(sourceType);
        return prescriptionMapper.selectLatestByConsultationAndSourceType(query);
    }

    @Override
    public Long addAiReviewDraft(Long prescriptionId, PrescriptionReviewCreateRequest request) {
        Prescription prescription = prescriptionMapper.selectById(prescriptionId);
        if (prescription == null) {
            throw new BusinessException(404, "处方不存在");
        }
        PrescriptionReview review = new PrescriptionReview();
        review.setPrescriptionId(prescriptionId);
        review.setReviewType(request.getReviewType());
        review.setSafetyScore(request.getSafetyScore());
        review.setRationalityScore(request.getRationalityScore());
        review.setEffectivenessScore(request.getEffectivenessScore());
        review.setPersonalizationScore(request.getPersonalizationScore());
        review.setConclusion(request.getConclusion());
        review.setRiskAlerts(request.getRiskAlerts());
        review.setEvidenceRefs(request.getEvidenceRefs());
        review.setReviewerId(request.getReviewerId());
        prescriptionMapper.insertReview(review);
        // Patient-submitted manual formulas keep DRAFT status until a pharmacist finalizes them.
        Prescription update = new Prescription();
        update.setId(prescriptionId);
        update.setStatus("DRAFT");
        update.setAuditSummary(request.getConclusion());
        prescriptionMapper.updateStatusAndSummary(update);
        return review.getId();
    }

    @Override
    public PrescriptionDetailVO getPrescriptionDetail(Long id) {
        PrescriptionDetailVO detailVO = prescriptionMapper.selectDetailById(id);
        if (detailVO == null) {
            throw new BusinessException(404, "处方不存在");
        }
        detailVO.setItems(prescriptionMapper.selectItemsByPrescriptionId(id));
        detailVO.setReviews(prescriptionMapper.selectReviewsByPrescriptionId(id));
        return detailVO;
    }

    @Override
    public List<PrescriptionListVO> listPrescriptions(PrescriptionQueryRequest request) {
        if (request.getPatientId() != null && !patientProfileService.exists(request.getPatientId())) {
            throw new BusinessException(404, "患者不存在");
        }
        return prescriptionMapper.selectList(request);
    }

    @Override
    public List<Prescription> listByPatientId(Long patientId) {
        if (!patientProfileService.exists(patientId)) {
            throw new BusinessException(404, "患者不存在");
        }
        return prescriptionMapper.selectByPatientId(patientId);
    }

    @Override
    public Long addReview(Long prescriptionId, PrescriptionReviewCreateRequest request) {
        Prescription prescription = prescriptionMapper.selectById(prescriptionId);
        if (prescription == null) {
            throw new BusinessException(404, "处方不存在");
        }
        PrescriptionReview review = new PrescriptionReview();
        review.setPrescriptionId(prescriptionId);
        review.setReviewType(request.getReviewType());
        review.setSafetyScore(request.getSafetyScore());
        review.setRationalityScore(request.getRationalityScore());
        review.setEffectivenessScore(request.getEffectivenessScore());
        review.setPersonalizationScore(request.getPersonalizationScore());
        review.setConclusion(request.getConclusion());
        review.setRiskAlerts(request.getRiskAlerts());
        review.setEvidenceRefs(request.getEvidenceRefs());
        review.setReviewerId(request.getReviewerId());
        prescriptionMapper.insertReview(review);
        Prescription statusUpdate = new Prescription();
        statusUpdate.setId(prescriptionId);
        statusUpdate.setStatus("REVIEWED");
        statusUpdate.setAuditSummary(request.getConclusion());
        prescriptionMapper.updateStatusAndSummary(statusUpdate);
        return review.getId();
    }

    private PrescriptionDraftGenerateVO buildDraftResult(Long prescriptionId, String prescriptionNo, String message) {
        PrescriptionDraftGenerateVO result = new PrescriptionDraftGenerateVO();
        result.setPrescriptionId(prescriptionId);
        result.setPrescriptionNo(prescriptionNo);
        result.setMessage(message);
        return result;
    }

    private String buildDraftItemNote(KimiRecommendationHerbVO recommendation) {
        StringBuilder builder = new StringBuilder();
        if (StringUtils.hasText(recommendation.getEffect())) {
            builder.append("作用：").append(recommendation.getEffect());
        }
        if (StringUtils.hasText(recommendation.getCaution())) {
            if (builder.length() > 0) {
                builder.append("；");
            }
            builder.append("提示：").append(recommendation.getCaution());
        }
        return builder.toString();
    }

    private String buildRiskLevel(ConsultationDetailVO consultation) {
        // Escalate immediately for emergency consultations; otherwise derive from AI cautions.
        if (consultation.getEmergencyFlag() != null && consultation.getEmergencyFlag() == 1) {
            return "HIGH";
        }
        if (consultation.getAnalysis().getCautions() != null && !consultation.getAnalysis().getCautions().isEmpty()) {
            return "MEDIUM";
        }
        return "LOW";
    }

    private String generatePrescriptionNo() {
        return "RX" + LocalDateTime.now().format(NO_FORMATTER);
    }
}
