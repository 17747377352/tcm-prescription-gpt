package com.tcm.backend.modules.system.service;

import com.tcm.backend.modules.system.auth.AdminAuthContext;
import com.tcm.backend.modules.system.dto.AdminLoginRequest;
import com.tcm.backend.modules.system.vo.AdminCurrentUserVO;
import com.tcm.backend.modules.system.vo.AdminLoginVO;

public interface AdminAuthService {

    AdminLoginVO login(AdminLoginRequest request);

    AdminAuthContext buildContextByToken(String token);

    AdminCurrentUserVO getCurrentUser();

    void logout();
}
