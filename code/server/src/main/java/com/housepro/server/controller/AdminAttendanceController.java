package com.housepro.server.controller;

import com.housepro.server.common.AuthContext;
import com.housepro.server.common.PageResult;
import com.housepro.server.common.R;
import com.housepro.server.dto.req.StatusReq;
import com.housepro.server.dto.vo.AttendanceVO;
import com.housepro.server.entity.Attendance;
import com.housepro.server.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** 管理端：员工考勤（打卡 / 列表 / 标记 / 月度统计） */
@RestController
@RequestMapping("/api/admin/attendance")
@RequiredArgsConstructor
public class AdminAttendanceController {

    private final AttendanceService attendanceService;

    /** 上班打卡（当前登录经纪人） */
    @PostMapping("/check-in")
    public R<Attendance> checkIn() {
        return R.ok(attendanceService.checkIn(AuthContext.getAdmin()));
    }

    /** 下班打卡（当前登录经纪人） */
    @PostMapping("/check-out")
    public R<Attendance> checkOut() {
        return R.ok(attendanceService.checkOut(AuthContext.getAdmin()));
    }

    /** 考勤列表：?month=yyyy-MM&agentId=&page=&size=（agent 只能查自己） */
    @GetMapping("/list")
    public R<PageResult<AttendanceVO>> list(@RequestParam(required = false) String month,
                                            @RequestParam(required = false) Long agentId,
                                            @RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(attendanceService.page(AuthContext.getAdmin(), month, agentId, page, size));
    }

    /** 管理员标记：{status: 0 正常 / 3 旷工 / 5 休息, remark?} */
    @PutMapping("/{id}/status")
    public R<Void> markStatus(@PathVariable Long id, @RequestBody StatusReq req) {
        attendanceService.markStatus(id, req.getStatus(), req.getRemark());
        return R.ok();
    }

    /** 月度统计：?month=yyyy-MM&agentId= → {normal, late, early, absent, leave, rest} */
    @GetMapping("/stats")
    public R<Map<String, Long>> stats(@RequestParam(required = false) String month,
                                      @RequestParam(required = false) Long agentId) {
        return R.ok(attendanceService.stats(AuthContext.getAdmin(), month, agentId));
    }
}
