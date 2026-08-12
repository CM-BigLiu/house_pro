package com.housepro.server.common;

/**
 * 当前请求的登录身份上下文（由鉴权拦截器写入、请求结束时清理）。
 * C 端为用户 id；管理端为 AdminSession。
 */
public class AuthContext {

    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<AdminSession> ADMIN = new ThreadLocal<>();

    private AuthContext() {
    }

    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }

    /** 当前 C 端用户 id（仅在被 UserAuthInterceptor 保护的接口中可用） */
    public static Long getUserId() {
        return USER_ID.get();
    }

    public static void setAdmin(AdminSession admin) {
        ADMIN.set(admin);
    }

    /** 当前管理端会话（仅在被 AdminAuthInterceptor 保护的接口中可用） */
    public static AdminSession getAdmin() {
        return ADMIN.get();
    }

    public static void clear() {
        USER_ID.remove();
        ADMIN.remove();
    }
}
