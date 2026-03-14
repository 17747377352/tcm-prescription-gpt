package com.tcm.backend.modules.system.mapper;

import com.tcm.backend.modules.system.entity.JwtBlacklistToken;

public interface JwtBlacklistMapper {

    int insert(JwtBlacklistToken jwtBlacklistToken);

    int countByJti(String jti);
}
