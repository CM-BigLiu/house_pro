package com.housepro.server.controller;

import com.housepro.server.common.AuthContext;
import com.housepro.server.common.PageResult;
import com.housepro.server.common.R;
import com.housepro.server.dto.req.StatusReq;
import com.housepro.server.dto.req.SurveyReq;
import com.housepro.server.dto.vo.SurveyVO;
import com.housepro.server.service.SurveyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 管理端：实勘报告 */
@RestController
@RequestMapping("/api/admin/survey")
@RequiredArgsConstructor
public class AdminSurveyController {

    private final SurveyService surveyService;

    /** 实勘报告列表 */
    @GetMapping
    public R<PageResult<SurveyVO>> list(@RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(surveyService.page(page, size));
    }

    /** 提交实勘报告：{houseType, houseId, content, images} */
    @PostMapping
    public R<Void> create(@RequestBody SurveyReq req) {
        surveyService.create(req, AuthContext.getAdmin());
        return R.ok();
    }

    /** 审核（仅 admin 角色）：{status: 1 通过 / 2 驳回} */
    @PutMapping("/{id}/audit")
    public R<Void> audit(@PathVariable Long id, @RequestBody StatusReq req) {
        surveyService.audit(id, req.getStatus(), AuthContext.getAdmin());
        return R.ok();
    }
}
