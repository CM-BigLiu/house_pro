package com.housepro.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.housepro.server.common.R;
import com.housepro.server.entity.Agent;
import com.housepro.server.mapper.AgentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 经纪人下拉选项（用于客户归属、实勘/钥匙房源选择等）。
 */
@RestController
@RequestMapping("/api/admin/agent")
@RequiredArgsConstructor
public class AdminAgentController {

    private final AgentMapper agentMapper;

    @GetMapping("/options")
    public R<List<Map<String, Object>>> options() {
        List<Agent> list = agentMapper.selectList(
                new QueryWrapper<Agent>().eq("status", 1).orderByAsc("id"));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Agent a : list) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", a.getId());
            m.put("name", a.getName());
            m.put("phone", a.getPhone());
            result.add(m);
        }
        return R.ok(result);
    }
}
