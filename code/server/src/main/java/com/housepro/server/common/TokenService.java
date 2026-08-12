package com.housepro.server.common;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 演示用内存 Token 服务：C 端与管理端 token 分开存储（ConcurrentHashMap）。
 * 注意：单机演示实现，服务重启后所有 token 失效，需重新登录。
 */
@Component
public class TokenService {

    /** C 端：token -> userId */
    private final Map<String, Long> userTokens = new ConcurrentHashMap<>();
    /** 管理端：token -> 管理端会话 */
    private final Map<String, AdminSession> adminTokens = new ConcurrentHashMap<>();

    public String createUserToken(Long userId) {
        String token = newToken();
        userTokens.put(token, userId);
        return token;
    }

    public Long getUserId(String token) {
        return token == null ? null : userTokens.get(token);
    }

    public String createAdminToken(AdminSession session) {
        String token = newToken();
        adminTokens.put(token, session);
        return token;
    }

    public AdminSession getAdmin(String token) {
        return token == null ? null : adminTokens.get(token);
    }

    private String newToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
