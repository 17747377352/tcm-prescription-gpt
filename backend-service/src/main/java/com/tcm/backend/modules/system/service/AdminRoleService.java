package com.tcm.backend.modules.system.service;

import com.tcm.backend.modules.system.entity.AdminPermission;
import com.tcm.backend.modules.system.entity.AdminRole;
import java.util.List;

public interface AdminRoleService {

    List<AdminRole> listRoles();

    List<AdminPermission> listPermissions();
}
