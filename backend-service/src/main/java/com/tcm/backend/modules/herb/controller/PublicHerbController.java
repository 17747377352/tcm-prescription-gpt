package com.tcm.backend.modules.herb.controller;

import com.tcm.backend.common.model.ApiResponse;
import com.tcm.backend.modules.herb.dto.HerbQueryRequest;
import com.tcm.backend.modules.herb.entity.Herb;
import com.tcm.backend.modules.herb.service.HerbService;
import java.util.List;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/herbs")
public class PublicHerbController {

    private final HerbService herbService;

    public PublicHerbController(HerbService herbService) {
        this.herbService = herbService;
    }

    @GetMapping
    public ApiResponse<List<Herb>> listHerbs(HerbQueryRequest request) {
        if (!StringUtils.hasText(request.getStatus())) {
            request.setStatus("ACTIVE");
        }
        return ApiResponse.success(herbService.listHerbs(request));
    }
}
