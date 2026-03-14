package com.tcm.backend.modules.consultation.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tcm.backend.common.exception.BusinessException;
import com.tcm.backend.modules.ai.kimi.vo.KimiRecommendationHerbVO;
import com.tcm.backend.modules.ai.kimi.vo.KimiSyndromeAnalysisVO;
import com.tcm.backend.modules.consultation.dto.ConsultationCreateRequest;
import com.tcm.backend.modules.consultation.dto.ConsultationQueryRequest;
import com.tcm.backend.modules.consultation.dto.ConsultationSaveRequest;
import com.tcm.backend.modules.consultation.entity.ConsultationAnalysisResult;
import com.tcm.backend.modules.consultation.entity.ConsultationRecord;
import com.tcm.backend.modules.consultation.mapper.ConsultationAnalysisResultMapper;
import com.tcm.backend.modules.consultation.mapper.ConsultationRecordMapper;
import com.tcm.backend.modules.consultation.service.ConsultationService;
import com.tcm.backend.modules.consultation.vo.ConsultationAnalysisDetailVO;
import com.tcm.backend.modules.consultation.vo.ConsultationDetailVO;
import com.tcm.backend.modules.consultation.vo.ConsultationListVO;
import com.tcm.backend.modules.patient.service.PatientProfileService;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ConsultationServiceImpl implements ConsultationService {

    private final ConsultationRecordMapper consultationRecordMapper;
    private final ConsultationAnalysisResultMapper consultationAnalysisResultMapper;
    private final PatientProfileService patientProfileService;
    private final ObjectMapper objectMapper;

    public ConsultationServiceImpl(ConsultationRecordMapper consultationRecordMapper,
                                   ConsultationAnalysisResultMapper consultationAnalysisResultMapper,
                                   PatientProfileService patientProfileService,
                                   ObjectMapper objectMapper) {
        this.consultationRecordMapper = consultationRecordMapper;
        this.consultationAnalysisResultMapper = consultationAnalysisResultMapper;
        this.patientProfileService = patientProfileService;
        this.objectMapper = objectMapper;
    }

    @Override
    public Long createConsultation(ConsultationCreateRequest request) {
        if (!patientProfileService.exists(request.getPatientId())) {
            throw new BusinessException(404, "患者不存在");
        }
        ConsultationRecord consultationRecord = new ConsultationRecord();
        consultationRecord.setPatientId(request.getPatientId());
        consultationRecord.setChiefComplaint(request.getChiefComplaint());
        consultationRecord.setSymptomTags(request.getSymptomTags());
        consultationRecord.setTongueImageUrl(request.getTongueImageUrl());
        consultationRecord.setPulseType(request.getPulseType());
        consultationRecord.setAiSyndrome(request.getAiSyndrome());
        consultationRecord.setAiTreatmentPrinciple(request.getAiTreatmentPrinciple());
        consultationRecord.setAiConfidence(request.getAiConfidence());
        consultationRecord.setEmergencyFlag(request.getEmergencyFlag() == null ? 0 : request.getEmergencyFlag());
        consultationRecord.setStatus("DRAFT");
        consultationRecordMapper.insert(consultationRecord);
        return consultationRecord.getId();
    }

    @Override
    public Long createConsultationByAdmin(ConsultationSaveRequest request) {
        validatePatient(request.getPatientId());
        ConsultationRecord consultationRecord = buildConsultation(request);
        consultationRecordMapper.insert(consultationRecord);
        return consultationRecord.getId();
    }

    @Override
    public void updateConsultation(Long id, ConsultationSaveRequest request) {
        ConsultationRecord current = consultationRecordMapper.selectById(id);
        if (current == null) {
            throw new BusinessException(404, "问诊记录不存在");
        }
        validatePatient(request.getPatientId());
        ConsultationRecord consultationRecord = buildConsultation(request);
        consultationRecord.setId(id);
        consultationRecordMapper.updateById(consultationRecord);
    }

    @Override
    public List<ConsultationListVO> listConsultations(ConsultationQueryRequest request) {
        return consultationRecordMapper.selectList(request);
    }

    @Override
    public ConsultationDetailVO getConsultationDetail(Long id) {
        ConsultationDetailVO detailVO = consultationRecordMapper.selectDetailById(id);
        if (detailVO == null) {
            throw new BusinessException(404, "问诊记录不存在");
        }
        // The main consultation row keeps only lightweight fields.
        // Full AI analysis is attached from a dedicated table on demand.
        attachAnalysis(detailVO);
        return detailVO;
    }

    @Override
    public ConsultationDetailVO getConsultationDetailByResultToken(String resultToken) {
        ConsultationDetailVO detailVO = consultationRecordMapper.selectDetailByResultToken(resultToken);
        if (detailVO == null) {
            throw new BusinessException(404, "问诊结果不存在");
        }
        // Patient-side pages resolve by token instead of exposing internal numeric ids.
        attachAnalysis(detailVO);
        return detailVO;
    }

    @Override
    public ConsultationRecord getConsultation(Long id) {
        ConsultationRecord consultationRecord = consultationRecordMapper.selectById(id);
        if (consultationRecord == null) {
            throw new BusinessException(404, "问诊记录不存在");
        }
        return consultationRecord;
    }

    @Override
    public ConsultationRecord getConsultationByResultToken(String resultToken) {
        ConsultationRecord consultationRecord = consultationRecordMapper.selectByResultToken(resultToken);
        if (consultationRecord == null) {
            throw new BusinessException(404, "问诊结果不存在");
        }
        return consultationRecord;
    }

    @Override
    public void bindResultToken(Long id, String resultToken) {
        ConsultationRecord current = consultationRecordMapper.selectById(id);
        if (current == null) {
            throw new BusinessException(404, "问诊记录不存在");
        }
        ConsultationRecord update = new ConsultationRecord();
        update.setId(id);
        update.setResultToken(resultToken);
        consultationRecordMapper.updateResultTokenById(update);
    }

    @Override
    public void saveAiAnalysis(Long id, String syndrome, String treatmentPrinciple, BigDecimal confidence, String status) {
        ConsultationRecord current = consultationRecordMapper.selectById(id);
        if (current == null) {
            throw new BusinessException(404, "问诊记录不存在");
        }
        ConsultationRecord consultationRecord = new ConsultationRecord();
        consultationRecord.setId(id);
        consultationRecord.setAiSyndrome(syndrome);
        consultationRecord.setAiTreatmentPrinciple(treatmentPrinciple);
        consultationRecord.setAiConfidence(confidence);
        consultationRecord.setStatus(status);
        consultationRecordMapper.updateAiAnalysisById(consultationRecord);
    }

    @Override
    public void saveAiAnalysisDetail(Long id, KimiSyndromeAnalysisVO analysis, String provider, String modelName) {
        try {
            ConsultationAnalysisResult record = new ConsultationAnalysisResult();
            record.setConsultationId(id);
            record.setProvider(provider);
            record.setModelName(modelName);
            record.setSyndrome(analysis.getSyndrome());
            record.setTreatmentPrinciple(analysis.getTreatmentPrinciple());
            record.setRecommendedFormulaName(analysis.getRecommendedFormulaName());
            record.setFormulaSummary(analysis.getFormulaSummary());
            record.setHerbsJson(objectMapper.writeValueAsString(analysis.getHerbs()));
            record.setDecoctionMethod(analysis.getDecoctionMethod());
            record.setMedicationAdvice(analysis.getMedicationAdvice());
            record.setCautionsJson(objectMapper.writeValueAsString(analysis.getCautions()));
            record.setConfidence(analysis.getConfidence());
            record.setDisclaimer(analysis.getDisclaimer());
            record.setRawResponse(objectMapper.writeValueAsString(analysis));

            // Re-analysis overwrites the latest structured snapshot for the same consultation.
            if (consultationAnalysisResultMapper.countByConsultationId(id) > 0) {
                consultationAnalysisResultMapper.updateByConsultationId(record);
            } else {
                consultationAnalysisResultMapper.insert(record);
            }
        } catch (Exception exception) {
            throw new BusinessException(500, "AI 结果持久化失败");
        }
    }

    @Override
    public boolean exists(Long id) {
        return consultationRecordMapper.countById(id) > 0;
    }

    private void validatePatient(Long patientId) {
        if (!patientProfileService.exists(patientId)) {
            throw new BusinessException(404, "患者不存在");
        }
    }

    private ConsultationRecord buildConsultation(ConsultationSaveRequest request) {
        ConsultationRecord consultationRecord = new ConsultationRecord();
        consultationRecord.setPatientId(request.getPatientId());
        consultationRecord.setChiefComplaint(request.getChiefComplaint());
        consultationRecord.setSymptomTags(request.getSymptomTags());
        consultationRecord.setTongueImageUrl(request.getTongueImageUrl());
        consultationRecord.setPulseType(request.getPulseType());
        consultationRecord.setAiSyndrome(request.getAiSyndrome());
        consultationRecord.setAiTreatmentPrinciple(request.getAiTreatmentPrinciple());
        consultationRecord.setAiConfidence(request.getAiConfidence());
        consultationRecord.setEmergencyFlag(request.getEmergencyFlag() == null ? 0 : request.getEmergencyFlag());
        consultationRecord.setStatus(StringUtils.hasText(request.getStatus()) ? request.getStatus() : "DRAFT");
        return consultationRecord;
    }

    private void attachAnalysis(ConsultationDetailVO detailVO) {
        ConsultationAnalysisResult analysisResult = consultationAnalysisResultMapper.selectByConsultationId(detailVO.getId());
        if (analysisResult != null) {
            detailVO.setAnalysis(toAnalysisDetailVO(analysisResult));
        }
    }

    private ConsultationAnalysisDetailVO toAnalysisDetailVO(ConsultationAnalysisResult record) {
        ConsultationAnalysisDetailVO detailVO = new ConsultationAnalysisDetailVO();
        detailVO.setProvider(record.getProvider());
        detailVO.setModelName(record.getModelName());
        detailVO.setSyndrome(record.getSyndrome());
        detailVO.setTreatmentPrinciple(record.getTreatmentPrinciple());
        detailVO.setRecommendedFormulaName(record.getRecommendedFormulaName());
        detailVO.setFormulaSummary(record.getFormulaSummary());
        detailVO.setDecoctionMethod(record.getDecoctionMethod());
        detailVO.setMedicationAdvice(record.getMedicationAdvice());
        detailVO.setConfidence(record.getConfidence());
        detailVO.setDisclaimer(record.getDisclaimer());
        try {
            // Herbs and cautions are stored as JSON so the original model output can be reused as-is.
            if (StringUtils.hasText(record.getHerbsJson())) {
                detailVO.setHerbs(objectMapper.readValue(record.getHerbsJson(), new TypeReference<List<KimiRecommendationHerbVO>>() {
                }));
            } else {
                detailVO.setHerbs(Collections.<KimiRecommendationHerbVO>emptyList());
            }
            if (StringUtils.hasText(record.getCautionsJson())) {
                detailVO.setCautions(objectMapper.readValue(record.getCautionsJson(), new TypeReference<List<String>>() {
                }));
            } else {
                detailVO.setCautions(Collections.<String>emptyList());
            }
        } catch (Exception exception) {
            detailVO.setHerbs(Collections.<KimiRecommendationHerbVO>emptyList());
            detailVO.setCautions(Collections.<String>emptyList());
        }
        return detailVO;
    }
}
