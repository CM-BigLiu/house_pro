package com.housepro.server.controller;

import com.housepro.server.common.AuthContext;
import com.housepro.server.common.R;
import com.housepro.server.dto.req.EntrustReq;
import com.housepro.server.service.EntrustService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 业主委托（需登录） */
@RestController
@RequestMapping("/api/entrust")
@RequiredArgsConstructor
public class EntrustController {

    private final EntrustService entrustService;

    /** 提交委托：{entrustType, communityName, layout, area, expectPrice, contactPhone} */
    @PostMapping
    public R<Void> create(@RequestBody EntrustReq req) {
        entrustService.create(AuthContext.getUserId(), req);
        return R.ok();
    }
}
