package com.housepro.server.controller;

import com.housepro.server.common.AuthContext;
import com.housepro.server.common.R;
import com.housepro.server.dto.req.AppointmentReq;
import com.housepro.server.dto.vo.AppointmentVO;
import com.housepro.server.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 预约看房（需登录） */
@RestController
@RequestMapping("/api/appointment")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    /** 创建预约：{houseType, houseId, appointTime, remark} */
    @PostMapping
    public R<Void> create(@RequestBody AppointmentReq req) {
        appointmentService.create(AuthContext.getUserId(), req);
        return R.ok();
    }

    /** 我的预约列表（含房源摘要与状态） */
    @GetMapping("/my")
    public R<List<AppointmentVO>> my() {
        return R.ok(appointmentService.my(AuthContext.getUserId()));
    }

    /** 取消预约 */
    @PostMapping("/{id}/cancel")
    public R<Void> cancel(@PathVariable Long id) {
        appointmentService.cancel(AuthContext.getUserId(), id);
        return R.ok();
    }
}
