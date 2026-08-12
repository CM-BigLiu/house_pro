package com.housepro.server.controller;

import com.housepro.server.common.AuthContext;
import com.housepro.server.common.R;
import com.housepro.server.dto.req.ReviewReq;
import com.housepro.server.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 评价（需登录） */
@RestController
@RequestMapping("/api/review")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    /** 提交评价：{targetType, targetId, star, content} */
    @PostMapping
    public R<Void> create(@RequestBody ReviewReq req) {
        reviewService.create(AuthContext.getUserId(), req);
        return R.ok();
    }
}
