package com.tcm.backend.modules.ai.kimi.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tcm.backend.common.exception.BusinessException;
import com.tcm.backend.modules.ai.kimi.config.KimiProperties;
import com.tcm.backend.modules.ai.kimi.service.KimiPrescriptionReviewService;
import com.tcm.backend.modules.ai.kimi.vo.KimiPrescriptionReviewVO;
import com.tcm.backend.modules.consultation.vo.ConsultationDetailVO;
import com.tcm.backend.modules.prescription.dto.PrescriptionItemRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

@Service
public class KimiPrescriptionReviewServiceImpl implements KimiPrescriptionReviewService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final KimiProperties kimiProperties;

    public KimiPrescriptionReviewServiceImpl(RestTemplate restTemplate,
                                             ObjectMapper objectMapper,
                                             KimiProperties kimiProperties) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.kimiProperties = kimiProperties;
    }

    @Override
    public KimiPrescriptionReviewVO review(ConsultationDetailVO consultation,
                                           List<PrescriptionItemRequest> items,
                                           Map<Long, String> herbNameMap) {
        if (!StringUtils.hasText(kimiProperties.getApiKey())) {
            throw new BusinessException(500, "Kimi API key is not configured");
        }
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(kimiProperties.getApiKey());

            List<Map<String, String>> messages = new ArrayList<Map<String, String>>();
            messages.add(buildMessage("system", buildSystemPrompt()));
            messages.add(buildMessage("user", buildUserPrompt(consultation, items, herbNameMap)));

            Map<String, Object> payload = new HashMap<String, Object>();
            payload.put("model", kimiProperties.getModel());
            payload.put("temperature", 0.2);
            payload.put("messages", messages);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<Map<String, Object>>(payload, headers);
            ResponseEntity<String> response = restTemplate.exchange(
                kimiProperties.getBaseUrl() + "/chat/completions",
                HttpMethod.POST,
                entity,
                String.class
            );
            JsonNode root = objectMapper.readTree(response.getBody());
            String content = root.path("choices").path(0).path("message").path("content").asText();

            // The review response is written directly into prescription_review.
            String json = extractJson(content);
            return objectMapper.readValue(json, KimiPrescriptionReviewVO.class);
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BusinessException(500, "Kimi manual-formula review failed: " + exception.getMessage());
        }
    }

    private Map<String, String> buildMessage(String role, String content) {
        Map<String, String> message = new HashMap<String, String>();
        message.put("role", role);
        message.put("content", content);
        return message;
    }

    private String buildSystemPrompt() {
        return String.join(" ",
            "You are a TCM prescription review assistant.",
            "Review a patient-composed herbal formula and return JSON only.",
            "Do not output markdown.",
            "JSON schema:",
            "{",
            "\"safetyScore\":0,",
            "\"rationalityScore\":0,",
            "\"effectivenessScore\":0,",
            "\"personalizationScore\":0,",
            "\"riskLevel\":\"LOW|MEDIUM|HIGH\",",
            "\"conclusion\":\"string\",",
            "\"riskAlerts\":[\"string\"],",
            "\"evidenceRefs\":[\"string\"]",
            "}"
        );
    }

    private String buildUserPrompt(ConsultationDetailVO consultation,
                                   List<PrescriptionItemRequest> items,
                                   Map<Long, String> herbNameMap) {
        StringBuilder builder = new StringBuilder();
        builder.append("Patient consultation background:\n");
        builder.append("Chief complaint: ").append(emptyToDash(consultation.getChiefComplaint())).append('\n');
        builder.append("Symptom tags: ").append(emptyToDash(consultation.getSymptomTags())).append('\n');
        builder.append("Pulse type: ").append(emptyToDash(consultation.getPulseType())).append('\n');
        builder.append("AI syndrome: ").append(emptyToDash(consultation.getAiSyndrome())).append('\n');
        builder.append("AI treatment principle: ").append(emptyToDash(consultation.getAiTreatmentPrinciple())).append('\n');
        builder.append("Manual formula:\n");
        for (PrescriptionItemRequest item : items) {
            builder.append("- ")
                .append(herbNameMap.get(item.getHerbId()))
                .append(' ')
                .append(item.getDosageG())
                .append("g");
            if (StringUtils.hasText(item.getRoleType())) {
                builder.append(", role: ").append(item.getRoleType());
            }
            if (StringUtils.hasText(item.getNotes())) {
                builder.append(", notes: ").append(item.getNotes());
            }
            builder.append('\n');
        }
        builder.append("Review safety, rationality, effectiveness, and personalization. ");
        builder.append("Return explicit risk alerts and evidence references.");
        return builder.toString();
    }

    private String emptyToDash(String value) {
        return StringUtils.hasText(value) ? value : "N/A";
    }

    private String extractJson(String content) {
        String trimmed = content == null ? "" : content.trim();
        int firstBrace = trimmed.indexOf('{');
        int lastBrace = trimmed.lastIndexOf('}');
        if (firstBrace >= 0 && lastBrace > firstBrace) {
            return trimmed.substring(firstBrace, lastBrace + 1);
        }
        return trimmed;
    }
}
