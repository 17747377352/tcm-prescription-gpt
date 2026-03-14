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
            throw new BusinessException(500, "Kimi API Key 未配置");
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
                throw new BusinessException(500, "Kimi 返回内容为空");
            }

            String jsonText = extractJson(contentNode.asText());
            return objectMapper.readValue(jsonText, KimiSyndromeAnalysisVO.class);
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BusinessException(500, "Kimi 辨证调用失败: " + exception.getMessage());
        }
    }

    private Map<String, String> buildMessage(String role, String content) {
        Map<String, String> message = new HashMap<String, String>();
        message.put("role", role);
        message.put("content", content);
        return message;
    }

    private String buildSystemPrompt() {
        return "你是一名严谨的中医辨证辅助助手。"
            + "请根据患者信息输出结构化 JSON。"
            + "只输出 JSON，不要输出 Markdown，不要输出额外解释。"
            + "如果信息不足，也必须给出保守结论，并在 cautions 中说明不确定性。"
            + "JSON schema: "
            + "{"
            + "\"syndrome\":\"证型\","
            + "\"treatmentPrinciple\":\"治则\","
            + "\"recommendedFormulaName\":\"推荐方名\","
            + "\"formulaSummary\":\"推荐方说明\","
            + "\"herbs\":[{\"name\":\"药材名\",\"dosageG\":0,\"effect\":\"作用\",\"caution\":\"注意事项\"}],"
            + "\"decoctionMethod\":\"煎服方法\","
            + "\"medicationAdvice\":\"服药建议\","
            + "\"cautions\":[\"风险提示1\",\"风险提示2\"],"
            + "\"confidence\":0,"
            + "\"disclaimer\":\"免责声明\""
            + "}";
    }

    private String buildUserPrompt(PatientIntakeSubmitRequest request) {
        StringBuilder builder = new StringBuilder();
        builder.append("请根据以下患者资料进行中医辨证分析：\n");
        builder.append("姓名：").append(request.getPatientName()).append('\n');
        builder.append("性别：").append(request.getGender()).append('\n');
        builder.append("年龄：").append(request.getAge()).append('\n');
        builder.append("体质：").append(emptyToDash(request.getConstitutionType())).append('\n');
        builder.append("妊娠状态：").append(request.getPregnancyStatus()).append('\n');
        builder.append("过敏史：").append(emptyToDash(request.getAllergyHistory())).append('\n');
        builder.append("当前用药：").append(emptyToDash(request.getCurrentMedications())).append('\n');
        builder.append("主诉：").append(request.getChiefComplaint()).append('\n');
        builder.append("症状标签：").append(emptyToDash(request.getSymptomTags())).append('\n');
        builder.append("脉象：").append(emptyToDash(request.getPulseType())).append('\n');
        builder.append("舌象图片地址：").append(emptyToDash(request.getTongueImageUrl())).append('\n');
        builder.append("急症标记：").append(request.getEmergencyFlag()).append('\n');
        builder.append("备注：").append(emptyToDash(request.getRemark())).append('\n');
        builder.append("要求：");
        builder.append("优先给出保守、可解释的辨证结论，");
        builder.append("推荐方剂时尽量使用常见经典方或加减思路，");
        builder.append("药材剂量用 g 表示，");
        builder.append("如果存在妊娠、过敏、急症、与当前用药冲突等风险，请明确写入 cautions。");
        return builder.toString();
    }

    private String emptyToDash(String value) {
        return StringUtils.hasText(value) ? value : "无";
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
