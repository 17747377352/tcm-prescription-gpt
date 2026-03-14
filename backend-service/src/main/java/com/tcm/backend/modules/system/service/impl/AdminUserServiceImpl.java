package com.tcm.backend.modules.system.service.impl;

import com.tcm.backend.common.exception.BusinessException;
import com.tcm.backend.modules.system.entity.AdminUser;
import com.tcm.backend.modules.system.mapper.AdminUserMapper;
import com.tcm.backend.modules.system.service.AdminUserService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AdminUserServiceImpl implements AdminUserService {

    private final AdminUserMapper adminUserMapper;

    public AdminUserServiceImpl(AdminUserMapper adminUserMapper) {
        this.adminUserMapper = adminUserMapper;
    }

    @Override
    public List<AdminUser> listActiveUsers() {
        return adminUserMapper.selectActiveUsers();
    }

    @Override
    public AdminUser getById(Long id) {
        AdminUser adminUser = adminUserMapper.selectById(id);
        if (adminUser == null) {
            throw new BusinessException(404, "管理用户不存在");
        }
        return adminUser;
    }

    @Override
    public AdminUser getByUsername(String username) {
        return adminUserMapper.selectByUsername(username);
    }

    @Override
    public List<String> listRoleCodes(Long userId) {
        return adminUserMapper.selectRoleCodesByUserId(userId);
    }

    @Override
    public List<String> listPermissionCodes(Long userId) {
        return adminUserMapper.selectPermissionCodesByUserId(userId);
    }
}
