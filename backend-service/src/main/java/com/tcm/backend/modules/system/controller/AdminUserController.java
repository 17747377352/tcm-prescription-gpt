package com.tcm.backend.modules.system.controller;

import com.tcm.backend.common.model.ApiResponse;
import com.tcm.backend.modules.system.auth.AdminPermissionRequired;
import com.tcm.backend.modules.system.entity.AdminUser;
import com.tcm.backend.modules.system.service.AdminUserService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system/admin-users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @AdminPermissionRequired("system:user:view")
    @GetMapping
    public ApiResponse<List<AdminUser>> listActiveUsers() {
        return ApiResponse.success(adminUserService.listActiveUsers());
    }
}
