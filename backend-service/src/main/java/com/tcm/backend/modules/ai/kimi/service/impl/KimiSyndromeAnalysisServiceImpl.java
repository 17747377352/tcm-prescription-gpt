package com.tcm.backend.modules.ai.kimi.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tcm.backend.common.exception.BusinessException;
import com.tcm.backend.modules.ai.kimi.config.KimiProperties;
import com.tcm.backend.modules.ai.kimi.service.KimiSyndromeAnalysisService;
import com.tcm.backend.modules.ai.kimi.vo.KimiSyndromeAnalysisVO;
import com.tcm.backend.modules.intake.dto.PatientIntakeSubmitRequest;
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
public class KimiSyndromeAnalysisServiceImpl implements KimiSyndromeAnalysisService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final KimiProperties kimiProperties;

    public KimiSyndromeAnalysisServiceImpl(RestTemplate restTemplate,
                                           ObjectMapper objectMapper,
                                           KimiProperties kimiProperties) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.kimiProperties = kimiProperties;
    }

    @Override
    public KimiSyndromeAnalysisVO analyze(PatientIntakeSubmitRequest request) {
        if (!StringUtils.hasText(kimiProperties.getApiKey())) {
            throw new BusinessException(500, "Kimi API key is not configured");
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(kimiProperties.getApiKey());

            List<Map<String, String>> messages = new ArrayList<Map<String, String>>();
            messages.add(buildMessage("system", buildSystemPrompt()));
            messages.add(buildMessage("user", buildUserPrompt(request)));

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
            JsonNode contentNode = root.path("choices").path(0).path("message").path("content");
            if (contentNode.isMissingNode() || !contentNode.isTextual()) {
                throw new BusinessException(500, "Kimi returned an empty message");
            }

            // The model is told to return pure JSON, but fenced wrappers may still appear.
            String jsonText = extractJson(contentNode.asText());
            return objectMapper.readValue(jsonText, KimiSyndromeAnalysisVO.class);
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BusinessException(500, "Kimi syndrome analysis failed: " + exception.getMessage());
        }
    }

    private Map<String, String> buildMessage(String role, String content) {
        Map<String, String> message = new HashMap<String, String>();
        message.put("role", role);
        message.put("content", content);
        return message;
    }

    private String buildSystemPrompt() {
        // Keep the response schema narrow so it can be persisted and rendered directly.
        return String.join(" ",
            "You are a cautious TCM syndrome analysis assistant.",
            "Return JSON only.",
            "Do not output markdown.",
            "If the information is insufficient, give a conservative answer and explain uncertainty in cautions.",
            "JSON schema:",
            "{",
            "\"syndrome\":\"string\",",
            "\"treatmentPrinciple\":\"string\",",
            "\"recommendedFormulaName\":\"string\",",
            "\"formulaSummary\":\"string\",",
            "\"herbs\":[{\"name\":\"string\",\"dosageG\":0,\"effect\":\"string\",\"caution\":\"string\"}],",
            "\"decoctionMethod\":\"string\",",
            "\"medicationAdvice\":\"string\",",
            "\"cautions\":[\"string\"],",
            "\"confidence\":0,",
            "\"disclaimer\":\"string\"",
            "}"
        );
    }

    private String buildUserPrompt(PatientIntakeSubmitRequest request) {
        StringBuilder builder = new StringBuilder();
        builder.append("Please analyze this patient using TCM syndrome differentiation.\n");
        builder.append("Name: ").append(request.getPatientName()).append('\n');
        builder.append("Gender: ").append(request.getGender()).append('\n');
        builder.append("Age: ").append(request.getAge()).append('\n');
        builder.append("Constitution: ").append(emptyToDash(request.getConstitutionType())).append('\n');
        builder.append("Pregnancy status: ").append(request.getPregnancyStatus()).append('\n');
        builder.append("Allergy history: ").append(emptyToDash(request.getAllergyHistory())).append('\n');
        builder.append("Current medications: ").append(emptyToDash(request.getCurrentMedications())).append('\n');
        builder.append("Chief complaint: ").append(request.getChiefComplaint()).append('\n');
        builder.append("Symptom tags: ").append(emptyToDash(request.getSymptomTags())).append('\n');
        builder.append("Pulse type: ").append(emptyToDash(request.getPulseType())).append('\n');
        builder.append("Tongue image url: ").append(emptyToDash(request.getTongueImageUrl())).append('\n');
        builder.append("Emergency flag: ").append(request.getEmergencyFlag()).append('\n');
        builder.append("Remark: ").append(emptyToDash(request.getRemark())).append('\n');
        builder.append("Use conservative reasoning. Prefer common classic formulas or safe modification ideas. ");
        builder.append("Use gram units for herb dosage. Put risks such as pregnancy, allergy, emergency, ");
        builder.append("or medication conflicts into cautions.");
        return builder.toString();
    }

    private String emptyToDash(String value) {
        return StringUtils.hasText(value) ? value : "N/A";
    }

    private String extractJson(String content) {
        String trimmed = content == null ? "" : content.trim();
        if (trimmed.startsWith("```")) {
            int firstBrace = trimmed.indexOf('{');
            int lastBrace = trimmed.lastIndexOf('}');
            if (firstBrace >= 0 && lastBrace > firstBrace) {
                return trimmed.substring(firstBrace, lastBrace + 1);
            }
        }
        int firstBrace = trimmed.indexOf('{');
        int lastBrace = trimmed.lastIndexOf('}');
        if (firstBrace >= 0 && lastBrace > firstBrace) {
            return trimmed.substring(firstBrace, lastBrace + 1);
        }
        return trimmed;
    }
}
