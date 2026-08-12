package com.housepro.server.controller;

import com.housepro.server.common.AuthContext;
import com.housepro.server.common.PageResult;
import com.housepro.server.common.R;
import com.housepro.server.dto.req.KeyReq;
import com.housepro.server.dto.vo.KeyRecordVO;
import com.housepro.server.service.KeyRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 管理端：钥匙管理 */
@RestController
@RequestMapping("/api/admin/key")
@RequiredArgsConstructor
public class AdminKeyController {

    private final KeyRecordService keyRecordService;

    /** 钥匙记录列表：?houseType=&page=&size= */
    @GetMapping
    public R<PageResult<KeyRecordVO>> list(@RequestParam(required = false) Integer houseType,
                                           @RequestParam(defaultValue = "1") Integer page,
                                           @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(keyRecordService.page(houseType, page, size));
    }

    /** 登记：{houseType, houseId, action, remark}，action 0 托管 / 1 借出 / 2 归还 */
    @PostMapping
    public R<Void> create(@RequestBody KeyReq req) {
        keyRecordService.create(req, AuthContext.getAdmin());
        return R.ok();
    }
}
