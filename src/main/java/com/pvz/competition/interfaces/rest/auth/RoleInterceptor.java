package com.pvz.competition.interfaces.rest.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.Set;

/**
 * 拦截标注了 @RequireRole 的 Controller 方法，检查当前用户角色。
 * ADMIN 角色自动通过所有检查。
 */
@Component
public class RoleInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        RequireRole annotation = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (annotation == null) {
            return true;
        }

        // 未认证
        if (!AuthContext.isAuthenticated()) {
            writeError(response, HttpStatus.UNAUTHORIZED, "未提供有效的凭证");
            return false;
        }

        // ADMIN 直接放行
        if (AuthContext.isAdmin()) {
            return true;
        }

        // 检查角色
        Set<String> requiredRoles = Set.of(annotation.value());
        if (!requiredRoles.contains(AuthContext.get().role())) {
            writeError(response, HttpStatus.FORBIDDEN, "权限不足");
            return false;
        }

        return true;
    }

    private void writeError(HttpServletResponse response, HttpStatus status, String detail) throws Exception {
        response.setStatus(status.value());
        response.setContentType("application/json");
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        response.getWriter().write(objectMapper.writeValueAsString(problem));
    }
}
