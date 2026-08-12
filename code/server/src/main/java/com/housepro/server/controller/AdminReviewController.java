package com.housepro.server.controller;

import com.housepro.server.common.PageResult;
import com.housepro.server.common.R;
import com.housepro.server.dto.vo.ReviewVO;
import com.housepro.server.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 管理端：评价列表 */
@RestController
@RequestMapping("/api/admin/review")
@RequiredArgsConstructor
public class AdminReviewController {

    private final ReviewService reviewService;

    /** 评价列表：?page=&size= */
    @GetMapping("/list")
    public R<PageResult<ReviewVO>> list(@RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(reviewService.adminPage(page, size));
    }
}
