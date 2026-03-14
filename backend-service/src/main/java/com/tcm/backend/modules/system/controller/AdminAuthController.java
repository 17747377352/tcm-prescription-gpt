package com.tcm.backend.modules.system.controller;

import com.tcm.backend.common.model.ApiResponse;
import com.tcm.backend.modules.system.auth.AdminLoginRequired;
import com.tcm.backend.modules.system.dto.AdminLoginRequest;
import com.tcm.backend.modules.system.service.AdminAuthService;
import com.tcm.backend.modules.system.vo.AdminCurrentUserVO;
import com.tcm.backend.modules.system.vo.AdminLoginVO;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/auth")
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    public AdminAuthController(AdminAuthService adminAuthService) {
        this.adminAuthService = adminAuthService;
    }

    @PostMapping("/login")
    public ApiResponse<AdminLoginVO> login(@Valid @RequestBody AdminLoginRequest request) {
        return ApiResponse.success("登录成功", adminAuthService.login(request));
    }

    @AdminLoginRequired
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        adminAuthService.logout();
        return ApiResponse.success("退出成功", (Void) null);
    }

    @AdminLoginRequired
    @GetMapping("/me")
    public ApiResponse<AdminCurrentUserVO> me() {
        return ApiResponse.success(adminAuthService.getCurrentUser());
    }
}
