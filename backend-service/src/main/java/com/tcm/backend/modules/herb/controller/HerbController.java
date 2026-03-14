package com.tcm.backend.modules.herb.controller;

import com.tcm.backend.common.model.ApiResponse;
import com.tcm.backend.modules.herb.dto.HerbQueryRequest;
import com.tcm.backend.modules.herb.dto.HerbSaveRequest;
import com.tcm.backend.modules.herb.entity.Herb;
import com.tcm.backend.modules.herb.entity.HerbPairContraindication;
import com.tcm.backend.modules.herb.service.HerbService;
import com.tcm.backend.modules.system.auth.AdminPermissionRequired;
import java.util.List;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/herbs")
public class HerbController {

    private final HerbService herbService;

    public HerbController(HerbService herbService) {
        this.herbService = herbService;
    }

    @AdminPermissionRequired("herb:view")
    @GetMapping
    public ApiResponse<List<Herb>> listHerbs(HerbQueryRequest request) {
        return ApiResponse.success(herbService.listHerbs(request));
    }

    @AdminPermissionRequired("herb:edit")
    @PostMapping
    public ApiResponse<Long> createHerb(@Valid @RequestBody HerbSaveRequest request) {
        return ApiResponse.success("药材创建成功", herbService.createHerb(request));
    }

    @AdminPermissionRequired("herb:edit")
    @PutMapping("/{id}")
    public ApiResponse<Void> updateHerb(@PathVariable("id") Long id, @Valid @RequestBody HerbSaveRequest request) {
        herbService.updateHerb(id, request);
        return ApiResponse.success("药材更新成功", (Void) null);
    }

    @AdminPermissionRequired("herb:view")
    @GetMapping("/{id}")
    public ApiResponse<Herb> getHerb(@PathVariable("id") Long id) {
        return ApiResponse.success(herbService.getHerb(id));
    }

    @AdminPermissionRequired("herb:view")
    @GetMapping("/{id}/contraindications")
    public ApiResponse<List<HerbPairContraindication>> listContraindications(@PathVariable("id") Long id) {
        return ApiResponse.success(herbService.listContraindications(id));
    }
}
