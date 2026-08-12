package com.housepro.server.controller;

import com.housepro.server.common.R;
import com.housepro.server.service.DictService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** 楼盘字典（无需登录） */
@RestController
@RequestMapping("/api/dict")
@RequiredArgsConstructor
public class DictController {

    private final DictService dictService;

    /** 城市→区域→商圈树 */
    @GetMapping("/cities")
    public R<List<Map<String, Object>>> cities() {
        return R.ok(dictService.cityTree());
    }
}
