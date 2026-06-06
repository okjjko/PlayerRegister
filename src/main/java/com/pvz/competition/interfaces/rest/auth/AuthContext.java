package com.pvz.competition.interfaces.rest.auth;

import com.pvz.competition.application.dto.response.UserResponse;

/**
 * 线程本地变量，存放当前请求的用户身份。
 * 由 AuthFilter 设置，RoleInterceptor 读取，AuthFilter 清除。
 */
public final class AuthContext {

    private static final ThreadLocal<UserResponse> CURRENT_USER = new ThreadLocal<>();

    private AuthContext() {}

    public static void set(UserResponse user) {
        CURRENT_USER.set(user);
    }

    public static UserResponse get() {
        return CURRENT_USER.get();
    }

    public static void clear() {
        CURRENT_USER.remove();
    }

    public static boolean isAuthenticated() {
        return CURRENT_USER.get() != null;
    }

    public static boolean hasRole(String role) {
        UserResponse user = CURRENT_USER.get();
        return user != null && user.role().equals(role);
    }

    public static boolean isAdmin() {
        return hasRole("ADMIN");
    }
}
