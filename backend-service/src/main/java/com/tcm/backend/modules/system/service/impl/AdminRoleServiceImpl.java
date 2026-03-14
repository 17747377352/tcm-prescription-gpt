package com.tcm.backend.modules.system.service.impl;

import com.tcm.backend.modules.system.entity.AdminPermission;
import com.tcm.backend.modules.system.entity.AdminRole;
import com.tcm.backend.modules.system.mapper.AdminPermissionMapper;
import com.tcm.backend.modules.system.mapper.AdminRoleMapper;
import com.tcm.backend.modules.system.service.AdminRoleService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AdminRoleServiceImpl implements AdminRoleService {

    private final AdminRoleMapper adminRoleMapper;
    private final AdminPermissionMapper adminPermissionMapper;

    public AdminRoleServiceImpl(AdminRoleMapper adminRoleMapper,
                                AdminPermissionMapper adminPermissionMapper) {
        this.adminRoleMapper = adminRoleMapper;
        this.adminPermissionMapper = adminPermissionMapper;
    }

    @Override
    public List<AdminRole> listRoles() {
        return adminRoleMapper.selectActiveRoles();
    }

    @Override
    public List<AdminPermission> listPermissions() {
        return adminPermissionMapper.selectActivePermissions();
    }
}
