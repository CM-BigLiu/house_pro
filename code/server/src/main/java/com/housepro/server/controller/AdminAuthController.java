package com.housepro.server.controller;

import com.housepro.server.common.R;
import com.housepro.server.dto.req.AdminLoginReq;
import com.housepro.server.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** 管理端登录（无需 token） */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminService adminService;

    /** 登录：{username, password} → {token, adminInfo}（admin 或 agent 角色） */
    @PostMapping("/login")
    public R<Map<String, Object>> login(@RequestBody AdminLoginReq req) {
        return R.ok(adminService.login(req));
    }
}
