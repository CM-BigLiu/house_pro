package com.housepro.server.config;

import com.housepro.server.common.AdminSession;
import com.housepro.server.common.AuthContext;
import com.housepro.server.common.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;

/**
 * 管理端鉴权：保护 /api/admin/**（/api/admin/login 除外）。
 */
@Component
@RequiredArgsConstructor
public class AdminAuthInterceptor extends BaseAuthInterceptor {

    private final TokenService tokenService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        AdminSession session = tokenService.getAdmin(resolveToken(request));
        if (session == null) {
            writeUnauthorized(response);
            return false;
        }
        AuthContext.setAdmin(session);
        return true;
    }
}
