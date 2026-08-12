package com.housepro.server.controller;

import com.housepro.server.common.R;
import com.housepro.server.dto.req.RegisterReq;
import com.housepro.server.dto.req.UserLoginReq;
import com.housepro.server.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** C 端用户 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /** 注册：{phone, password, nickname} */
    @PostMapping("/register")
    public R<Void> register(@RequestBody RegisterReq req) {
        userService.register(req);
        return R.ok();
    }

    /** 登录：{phone, password} → {token, userInfo} */
    @PostMapping("/login")
    public R<Map<String, Object>> login(@RequestBody UserLoginReq req) {
        return R.ok(userService.login(req));
    }
}
