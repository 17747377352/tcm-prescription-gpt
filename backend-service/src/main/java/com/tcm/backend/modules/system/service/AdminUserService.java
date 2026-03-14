package com.tcm.backend.modules.system.service;

import com.tcm.backend.modules.system.entity.AdminUser;
import java.util.List;

public interface AdminUserService {

    List<AdminUser> listActiveUsers();

    AdminUser getById(Long id);

    AdminUser getByUsername(String username);

    List<String> listRoleCodes(Long userId);

    List<String> listPermissionCodes(Long userId);
}
