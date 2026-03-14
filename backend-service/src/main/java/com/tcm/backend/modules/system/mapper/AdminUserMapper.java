package com.tcm.backend.modules.system.mapper;

import com.tcm.backend.modules.system.entity.AdminUser;
import java.util.List;

public interface AdminUserMapper {

    AdminUser selectByUsername(String username);

    AdminUser selectById(Long id);

    List<AdminUser> selectActiveUsers();

    List<String> selectRoleCodesByUserId(Long userId);

    List<String> selectPermissionCodesByUserId(Long userId);
}
