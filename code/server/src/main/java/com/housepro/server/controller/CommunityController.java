package com.housepro.server.controller;

import com.housepro.server.common.PageResult;
import com.housepro.server.common.R;
import com.housepro.server.entity.Community;
import com.housepro.server.service.DictService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** 小区（无需登录） */
@RestController
@RequestMapping("/api/community")
@RequiredArgsConstructor
public class CommunityController {

    private final DictService dictService;

    /** 小区列表：?bizcircleId=&keyword=&page=&size= */
    @GetMapping("/list")
    public R<PageResult<Community>> list(@RequestParam(required = false) Long bizcircleId,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(defaultValue = "1") Integer page,
                                         @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(dictService.communityPage(bizcircleId, keyword, page, size));
    }

    /** 小区详情 + 在售/在租数量 */
    @GetMapping("/{id}")
    public R<Map<String, Object>> detail(@PathVariable Long id) {
        return R.ok(dictService.communityDetail(id));
    }
}
