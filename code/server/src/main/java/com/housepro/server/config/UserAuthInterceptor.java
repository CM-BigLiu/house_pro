package com.housepro.server.config;

import com.housepro.server.common.AuthContext;
import com.housepro.server.common.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;

/**
 * C 端用户鉴权：保护 /api/favorite、/api/appointment、/api/entrust、/api/review。
 */
@Component
@RequiredArgsConstructor
public class UserAuthInterceptor extends BaseAuthInterceptor {

    private final TokenService tokenService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // CORS 预检请求直接放行
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        Long userId = tokenService.getUserId(resolveToken(request));
        if (userId == null) {
            writeUnauthorized(response);
            return false;
        }
        AuthContext.setUserId(userId);
        return true;
    }
}
