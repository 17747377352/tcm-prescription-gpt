package com.tcm.backend.modules.system.controller;

import com.tcm.backend.common.model.ApiResponse;
import com.tcm.backend.modules.system.auth.AdminPermissionRequired;
import com.tcm.backend.modules.system.entity.AdminPermission;
import com.tcm.backend.modules.system.entity.AdminRole;
import com.tcm.backend.modules.system.service.AdminRoleService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system")
public class AdminRoleController {

    private final AdminRoleService adminRoleService;

    public AdminRoleController(AdminRoleService adminRoleService) {
        this.adminRoleService = adminRoleService;
    }

    @AdminPermissionRequired("system:role:view")
    @GetMapping("/roles")
    public ApiResponse<List<AdminRole>> listRoles() {
        return ApiResponse.success(adminRoleService.listRoles());
    }

    @AdminPermissionRequired("system:permission:view")
    @GetMapping("/permissions")
    public ApiResponse<List<AdminPermission>> listPermissions() {
        return ApiResponse.success(adminRoleService.listPermissions());
    }
}
