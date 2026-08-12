package com.housepro.server.controller;

import com.housepro.server.common.PageResult;
import com.housepro.server.common.R;
import com.housepro.server.dto.req.StatusReq;
import com.housepro.server.dto.vo.EntrustVO;
import com.housepro.server.service.EntrustService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 管理端：业主委托单 */
@RestController
@RequestMapping("/api/admin/entrust")
@RequiredArgsConstructor
public class AdminEntrustController {

    private final EntrustService entrustService;

    /** 委托单列表：?status=&page=&size= */
    @GetMapping("/list")
    public R<PageResult<EntrustVO>> list(@RequestParam(required = false) Integer status,
                                         @RequestParam(defaultValue = "1") Integer page,
                                         @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(entrustService.adminPage(status, page, size));
    }

    /** 更新跟进状态：{status: 0 待跟进 / 1 跟进中 / 2 已完成} */
    @PutMapping("/{id}/follow")
    public R<Void> follow(@PathVariable Long id, @RequestBody StatusReq req) {
        entrustService.follow(id, req.getStatus());
        return R.ok();
    }
}
