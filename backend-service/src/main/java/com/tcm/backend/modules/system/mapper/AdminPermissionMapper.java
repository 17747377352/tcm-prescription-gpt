package com.tcm.backend.modules.system.mapper;

import com.tcm.backend.modules.system.entity.AdminPermission;
import java.util.List;

public interface AdminPermissionMapper {

    List<AdminPermission> selectActivePermissions();
}
