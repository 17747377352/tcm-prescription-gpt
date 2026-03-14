package com.tcm.backend.modules.system.controller;

import com.tcm.backend.common.model.ApiResponse;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    @GetMapping
    public ApiResponse<Map<String, Object>> health() {
        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("status", "UP");
        payload.put("service", "backend-service");
        payload.put("timestamp", LocalDateTime.now().toString());
        return ApiResponse.success(payload);
    }
}
