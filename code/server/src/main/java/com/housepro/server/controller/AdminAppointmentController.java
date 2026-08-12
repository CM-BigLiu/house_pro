package com.housepro.server.controller;

import com.housepro.server.common.PageResult;
import com.housepro.server.common.R;
import com.housepro.server.dto.vo.AppointmentVO;
import com.housepro.server.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 管理端：预约单处理 */
@RestController
@RequestMapping("/api/admin/appointment")
@RequiredArgsConstructor
public class AdminAppointmentController {

    private final AppointmentService appointmentService;

    /** 预约单列表：?status=&page=&size= */
    @GetMapping("/list")
    public R<PageResult<AppointmentVO>> list(@RequestParam(required = false) Integer status,
                                             @RequestParam(defaultValue = "1") Integer page,
                                             @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(appointmentService.adminPage(status, page, size));
    }

    /** 确认：0 待确认 → 1 已确认 */
    @PutMapping("/{id}/confirm")
    public R<Void> confirm(@PathVariable Long id) {
        appointmentService.transition(id, "confirm");
        return R.ok();
    }

    /** 完成：1 已确认 → 2 已完成 */
    @PutMapping("/{id}/complete")
    public R<Void> complete(@PathVariable Long id) {
        appointmentService.transition(id, "complete");
        return R.ok();
    }

    /** 取消：0/1 → 3 已取消 */
    @PutMapping("/{id}/cancel")
    public R<Void> cancel(@PathVariable Long id) {
        appointmentService.transition(id, "cancel");
        return R.ok();
    }
}
