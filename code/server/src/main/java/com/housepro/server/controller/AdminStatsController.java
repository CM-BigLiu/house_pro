package com.housepro.server.controller;

import com.housepro.server.common.R;
import com.housepro.server.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** 管理端数据看板 */
@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
public class AdminStatsController {

    private final AdminService adminService;

    /** {sellCount, rentCount, appointmentToday, entrustPending, communityCount} */
    @GetMapping("/overview")
    public R<Map<String, Object>> overview() {
        return R.ok(adminService.overview());
    }
}
