package com.tcm.backend.modules.system.mapper;

import com.tcm.backend.modules.system.entity.AdminRole;
import java.util.List;

public interface AdminRoleMapper {

    List<AdminRole> selectActiveRoles();
}
