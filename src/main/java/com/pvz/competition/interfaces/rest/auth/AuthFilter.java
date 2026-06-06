package com.pvz.competition.interfaces.rest.auth;

import com.pvz.competition.application.dto.response.UserResponse;
import com.pvz.competition.application.service.UserService;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 从请求头 X-Credential 提取凭证，查询用户身份，注入 AuthContext。
 * 无凭证 → 游客身份（AuthContext 为 null）。
 * 无效凭证 → AuthContext 为 null（由 RoleInterceptor 决定是否拒绝）。
 */
@Component
@Order(1)
public class AuthFilter implements Filter {

    private final UserService userService;

    public AuthFilter(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String credential = httpRequest.getHeader("X-Credential");

        if (credential != null && !credential.isBlank()) {
            UserResponse user = userService.findByCredential(credential);
            if (user != null) {
                AuthContext.set(user);
            }
        }

        try {
            chain.doFilter(request, response);
        } finally {
            AuthContext.clear();
        }
    }
}
