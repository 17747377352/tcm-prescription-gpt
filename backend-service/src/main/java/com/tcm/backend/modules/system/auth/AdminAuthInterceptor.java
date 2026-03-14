package com.tcm.backend.modules.system.auth;

import com.tcm.backend.common.exception.BusinessException;
import com.tcm.backend.config.JwtProperties;
import com.tcm.backend.modules.system.service.AdminAuthService;
import java.lang.annotation.Annotation;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    private final AdminAuthService adminAuthService;
    private final JwtProperties jwtProperties;

    public AdminAuthInterceptor(AdminAuthService adminAuthService, JwtProperties jwtProperties) {
        this.adminAuthService = adminAuthService;
        this.jwtProperties = jwtProperties;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        String token = resolveToken(request);
        AdminAuthContext context = null;

        // Only resolve JWT when a token is present so public APIs can pass through untouched.
        if (StringUtils.hasText(token)) {
            context = adminAuthService.buildContextByToken(token);
            AdminAuthContextHolder.set(context);
        }

        AdminPermissionRequired permissionRequired = findAnnotation(handlerMethod, AdminPermissionRequired.class);
        boolean loginRequired = permissionRequired != null
            || findAnnotation(handlerMethod, AdminLoginRequired.class) != null;

        // Permission annotations implicitly require login as well.
        if (loginRequired && context == null) {
            throw new BusinessException(401, "Please log in to the admin console first");
        }

        if (permissionRequired != null && !context.getPermissionCodes().contains(permissionRequired.value())) {
            throw new BusinessException(403, "The current account does not have permission to access this API");
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AdminAuthContextHolder.clear();
    }

    private String resolveToken(HttpServletRequest request) {
        String token = request.getHeader(jwtProperties.getHeaderName());
        if (!StringUtils.hasText(token)) {
            token = request.getHeader("X-Admin-Token");
        }
        if (!StringUtils.hasText(token)) {
            return null;
        }
        String prefix = jwtProperties.getTokenPrefix();
        if (StringUtils.hasText(prefix) && token.startsWith(prefix)) {
            return token.substring(prefix.length());
        }
        return token;
    }

    private <T extends Annotation> T findAnnotation(HandlerMethod handlerMethod, Class<T> annotationClass) {
        T annotation = handlerMethod.getMethodAnnotation(annotationClass);
        if (annotation != null) {
            return annotation;
        }
        return handlerMethod.getBeanType().getAnnotation(annotationClass);
    }
}
