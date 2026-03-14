package com.tcm.backend.modules.system.service.impl;

import com.tcm.backend.common.exception.BusinessException;
import com.tcm.backend.common.util.PasswordHashUtil;
import com.tcm.backend.modules.system.auth.AdminAuthContext;
import com.tcm.backend.modules.system.auth.AdminAuthContextHolder;
import com.tcm.backend.modules.system.auth.JwtTokenUtil;
import com.tcm.backend.modules.system.dto.AdminLoginRequest;
import com.tcm.backend.modules.system.entity.AdminUser;
import com.tcm.backend.modules.system.entity.JwtBlacklistToken;
import com.tcm.backend.modules.system.mapper.JwtBlacklistMapper;
import com.tcm.backend.modules.system.service.AdminAuthService;
import com.tcm.backend.modules.system.service.AdminUserService;
import com.tcm.backend.modules.system.vo.AdminCurrentUserVO;
import com.tcm.backend.modules.system.vo.AdminLoginVO;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AdminAuthServiceImpl implements AdminAuthService {

    private final AdminUserService adminUserService;
    private final JwtTokenUtil jwtTokenUtil;
    private final JwtBlacklistMapper jwtBlacklistMapper;

    public AdminAuthServiceImpl(AdminUserService adminUserService,
                                JwtTokenUtil jwtTokenUtil,
                                JwtBlacklistMapper jwtBlacklistMapper) {
        this.adminUserService = adminUserService;
        this.jwtTokenUtil = jwtTokenUtil;
        this.jwtBlacklistMapper = jwtBlacklistMapper;
    }

    @Override
    public AdminLoginVO login(AdminLoginRequest request) {
        AdminUser adminUser = adminUserService.getByUsername(request.getUsername());
        if (adminUser == null || !"ACTIVE".equals(adminUser.getStatus())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (!StringUtils.hasText(adminUser.getPasswordSalt()) || !StringUtils.hasText(adminUser.getPasswordHash())) {
            throw new BusinessException(401, "当前账号未配置密码");
        }
        if (!PasswordHashUtil.matches(request.getPassword(), adminUser.getPasswordSalt(), adminUser.getPasswordHash())) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        String token = jwtTokenUtil.generateToken(adminUser.getId(), adminUser.getUsername(), adminUser.getDisplayName());
        AdminAuthContext context = buildContextByToken(token);

        AdminLoginVO loginVO = new AdminLoginVO();
        loginVO.setTokenType("Bearer");
        loginVO.setAccessToken(token);
        loginVO.setExpireAt(context.getExpireAt());
        loginVO.setUserInfo(toCurrentUserVO(context));
        return loginVO;
    }

    @Override
    public AdminAuthContext buildContextByToken(String token) {
        try {
            Jws<Claims> claimsJws = jwtTokenUtil.parseToken(token);
            Claims claims = claimsJws.getBody();
            String jti = claims.getId();
            if (jwtBlacklistMapper.countByJti(jti) > 0) {
                throw new BusinessException(401, "登录态已失效，请重新登录");
            }

            Long userId = Long.valueOf(claims.getSubject());
            AdminUser adminUser = adminUserService.getById(userId);
            if (!"ACTIVE".equals(adminUser.getStatus())) {
                throw new BusinessException(401, "账号已被禁用");
            }

            List<String> roleCodes = adminUserService.listRoleCodes(userId);
            List<String> permissionCodes = adminUserService.listPermissionCodes(userId);

            AdminAuthContext context = new AdminAuthContext();
            context.setUserId(adminUser.getId());
            context.setUsername(adminUser.getUsername());
            context.setDisplayName(adminUser.getDisplayName());
            context.setToken(token);
            context.setJti(jti);
            context.setExpireAt(jwtTokenUtil.getExpireAt(claims));
            context.setRoleCodes(roleCodes);
            context.setPermissionCodes(permissionCodes);
            return context;
        } catch (JwtException | IllegalArgumentException exception) {
            throw new BusinessException(401, "无效的登录令牌");
        }
    }

    @Override
    public AdminCurrentUserVO getCurrentUser() {
        AdminAuthContext context = AdminAuthContextHolder.get();
        if (context == null) {
            throw new BusinessException(401, "请先登录管理端");
        }
        return toCurrentUserVO(context);
    }

    @Override
    public void logout() {
        AdminAuthContext context = AdminAuthContextHolder.get();
        if (context == null) {
            throw new BusinessException(401, "请先登录管理端");
        }
        if (jwtBlacklistMapper.countByJti(context.getJti()) > 0) {
            return;
        }
        JwtBlacklistToken blacklistToken = new JwtBlacklistToken();
        blacklistToken.setJti(context.getJti());
        blacklistToken.setExpireAt(context.getExpireAt());
        jwtBlacklistMapper.insert(blacklistToken);
    }

    private AdminCurrentUserVO toCurrentUserVO(AdminAuthContext context) {
        AdminCurrentUserVO currentUserVO = new AdminCurrentUserVO();
        currentUserVO.setUserId(context.getUserId());
        currentUserVO.setUsername(context.getUsername());
        currentUserVO.setDisplayName(context.getDisplayName());
        currentUserVO.setRoleCodes(context.getRoleCodes());
        currentUserVO.setPermissionCodes(context.getPermissionCodes());
        return currentUserVO;
    }
}
