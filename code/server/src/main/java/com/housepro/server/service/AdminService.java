package com.housepro.server.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.housepro.server.common.AdminSession;
import com.housepro.server.common.BizException;
import com.housepro.server.common.TokenService;
import com.housepro.server.dto.req.AdminLoginReq;
import com.housepro.server.entity.AdminUser;
import com.housepro.server.entity.Agent;
import com.housepro.server.entity.Appointment;
import com.housepro.server.entity.Community;
import com.housepro.server.entity.Entrust;
import com.housepro.server.entity.HouseRent;
import com.housepro.server.entity.HouseSell;
import com.housepro.server.mapper.AdminUserMapper;
import com.housepro.server.mapper.AgentMapper;
import com.housepro.server.mapper.AppointmentMapper;
import com.housepro.server.mapper.CommunityMapper;
import com.housepro.server.mapper.EntrustMapper;
import com.housepro.server.mapper.HouseRentMapper;
import com.housepro.server.mapper.HouseSellMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 管理端：登录（admin/agent 角色）与数据看板。
 */
@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminUserMapper adminUserMapper;
    private final AgentMapper agentMapper;
    private final TokenService tokenService;
    private final HouseSellMapper houseSellMapper;
    private final HouseRentMapper houseRentMapper;
    private final AppointmentMapper appointmentMapper;
    private final EntrustMapper entrustMapper;
    private final CommunityMapper communityMapper;

    /** 登录成功返回 {token, adminInfo} */
    public Map<String, Object> login(AdminLoginReq req) {
        if (req == null || !StringUtils.hasText(req.getUsername()) || !StringUtils.hasText(req.getPassword())) {
            throw new BizException("用户名和密码不能为空");
        }
        AdminUser admin = adminUserMapper.selectOne(
                new QueryWrapper<AdminUser>().eq("username", req.getUsername()));
        if (admin == null || !req.getPassword().equals(admin.getPassword())) {
            throw new BizException("用户名或密码错误");
        }
        AdminSession session = new AdminSession(admin.getId(), admin.getUsername(), admin.getRole(), admin.getAgentId());
        String token = tokenService.createAdminToken(session);

        // 经纪人角色附带经纪人姓名，便于工作台展示
        String name = admin.getUsername();
        if (admin.getAgentId() != null) {
            Agent agent = agentMapper.selectById(admin.getAgentId());
            if (agent != null) {
                name = agent.getName();
            }
        }
        Map<String, Object> adminInfo = new LinkedHashMap<>();
        adminInfo.put("id", admin.getId());
        adminInfo.put("username", admin.getUsername());
        adminInfo.put("role", admin.getRole());
        adminInfo.put("agentId", admin.getAgentId());
        adminInfo.put("roleName", roleNameOf(admin.getRole()));
        adminInfo.put("name", name);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("token", token);
        result.put("adminInfo", adminInfo);
        return result;
    }

    private String roleNameOf(String role) {
        return switch (role == null ? "" : role) {
            case "admin" -> "管理员";
            case "store_manager" -> "店长";
            case "sales" -> "业务员";
            default -> role;
        };
    }

    /** 看板：{sellCount, rentCount, appointmentToday, entrustPending, communityCount} */
    public Map<String, Object> overview() {
        Long sellCount = houseSellMapper.selectCount(new QueryWrapper<HouseSell>().eq("status", 1));
        Long rentCount = houseRentMapper.selectCount(new QueryWrapper<HouseRent>().eq("status", 1));
        Long appointmentToday = appointmentMapper.selectCount(new QueryWrapper<Appointment>()
                .ge("create_time", LocalDate.now().atStartOfDay()));
        Long entrustPending = entrustMapper.selectCount(new QueryWrapper<Entrust>().eq("status", 0));
        Long communityCount = communityMapper.selectCount(new QueryWrapper<Community>());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("sellCount", sellCount);
        result.put("rentCount", rentCount);
        result.put("appointmentToday", appointmentToday);
        result.put("entrustPending", entrustPending);
        result.put("communityCount", communityCount);
        return result;
    }
}
