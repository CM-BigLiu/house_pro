package com.housepro.server.controller;

import com.housepro.server.common.AuthContext;
import com.housepro.server.common.PageResult;
import com.housepro.server.common.R;
import com.housepro.server.dto.req.LeaveApplyReq;
import com.housepro.server.dto.req.StatusReq;
import com.housepro.server.dto.vo.LeaveApplyVO;
import com.housepro.server.service.LeaveApplyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 管理端：请假申请与审批 */
@RestController
@RequestMapping("/api/admin/leave")
@RequiredArgsConstructor
public class AdminLeaveController {

    private final LeaveApplyService leaveApplyService;

    /** 请假申请列表：?status=&page=&size=（agent 看自己的，admin 看全部） */
    @GetMapping("/list")
    public R<PageResult<LeaveApplyVO>> list(@RequestParam(required = false) Integer status,
                                            @RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(leaveApplyService.page(AuthContext.getAdmin(), status, page, size));
    }

    /** 申请请假：{leaveType, startTime, endTime, reason} */
    @PostMapping
    public R<Void> apply(@RequestBody LeaveApplyReq req) {
        leaveApplyService.apply(AuthContext.getAdmin(), req);
        return R.ok();
    }

    /** 审批：{status: 1 已批准 / 2 已驳回}（admin） */
    @PutMapping("/{id}/audit")
    public R<Void> audit(@PathVariable Long id, @RequestBody StatusReq req) {
        leaveApplyService.audit(AuthContext.getAdmin(), id, req.getStatus());
        return R.ok();
    }
}
