package com.housepro.server.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.housepro.server.common.BizException;
import com.housepro.server.common.PageResult;
import com.housepro.server.entity.AdminUser;
import com.housepro.server.entity.Agent;
import com.housepro.server.entity.Customer;
import com.housepro.server.entity.HouseRent;
import com.housepro.server.entity.HouseSell;
import com.housepro.server.entity.SysRole;
import com.housepro.server.mapper.AdminUserMapper;
import com.housepro.server.mapper.AgentMapper;
import com.housepro.server.mapper.CustomerMapper;
import com.housepro.server.mapper.HouseRentMapper;
import com.housepro.server.mapper.HouseSellMapper;
import com.housepro.server.mapper.SysRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 员工管理：经纪人档案（agent）+ 登录账号（admin_user）一体化维护。
 * 仅 admin 角色可用（controller 层校验）。
 */
@Service
@RequiredArgsConstructor
public class StaffService {

    private final AgentMapper agentMapper;
    private final AdminUserMapper adminUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final HouseSellMapper houseSellMapper;
    private final HouseRentMapper houseRentMapper;
    private final CustomerMapper customerMapper;

    /** 员工列表：keyword（姓名/电话模糊），含关联账号信息 */
    public PageResult<Map<String, Object>> page(String keyword, int page, int size) {
        QueryWrapper<Agent> qw = new QueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like("name", keyword).or().like("phone", keyword));
        }
        qw.orderByAsc("id");
        Page<Agent> p = agentMapper.selectPage(new Page<>(page, size), qw);

        List<Agent> records = p.getRecords();
        if (records.isEmpty()) {
            return PageResult.empty();
        }
        Map<Long, AdminUser> accountMap = adminUserMapper.selectList(
                        new QueryWrapper<AdminUser>().in("agent_id", records.stream()
                                .map(Agent::getId).collect(Collectors.toSet())))
                .stream().collect(Collectors.toMap(AdminUser::getAgentId, u -> u));

        List<Map<String, Object>> list = new ArrayList<>();
        for (Agent a : records) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", a.getId());
            item.put("name", a.getName());
            item.put("phone", a.getPhone());
            item.put("storeName", a.getStoreName());
            item.put("title", a.getTitle());
            item.put("score", a.getScore());
            item.put("status", a.getStatus());
            item.put("createTime", a.getCreateTime());
            AdminUser account = accountMap.get(a.getId());
            item.put("username", account == null ? null : account.getUsername());
            item.put("role", account == null ? null : account.getRole());
            item.put("accountId", account == null ? null : account.getId());
            list.add(item);
        }
        return PageResult.of(p.getTotal(), list);
    }

    /** 新增员工；带 username 时同时开通登录账号 */
    public Agent create(Map<String, Object> req) {
        String name = text(req.get("name"));
        if (!StringUtils.hasText(name)) {
            throw new BizException("员工姓名不能为空");
        }
        Agent agent = new Agent();
        agent.setName(name);
        agent.setPhone(text(req.get("phone")));
        agent.setStoreName(text(req.get("storeName")));
        agent.setTitle(text(req.get("title")));
        agent.setStatus(1);
        agentMapper.insert(agent);

        String username = text(req.get("username"));
        if (StringUtils.hasText(username)) {
            createAccount(agent.getId(), username, text(req.get("password")), text(req.get("role")));
        }
        return agent;
    }

    /** 修改员工档案；可同步改账号角色、重置密码 */
    public void update(Long id, Map<String, Object> req) {
        Agent agent = requireAgent(id);
        if (StringUtils.hasText(text(req.get("name")))) {
            agent.setName(text(req.get("name")));
        }
        agent.setPhone(text(req.get("phone")));
        agent.setStoreName(text(req.get("storeName")));
        agent.setTitle(text(req.get("title")));
        if (req.get("status") != null) {
            agent.setStatus(Integer.valueOf(req.get("status").toString()));
        }
        agentMapper.updateById(agent);

        // 账号维护：已有关联账号则更新角色/密码；无账号但传了 username 则开通
        AdminUser account = adminUserMapper.selectOne(new QueryWrapper<AdminUser>()
                .eq("agent_id", id).last("LIMIT 1"));
        if (account != null) {
            String role = text(req.get("role"));
            if (StringUtils.hasText(role)) {
                requireRoleCode(role);
                account.setRole(role);
            }
            String password = text(req.get("password"));
            if (StringUtils.hasText(password)) {
                account.setPassword(password);
            }
            adminUserMapper.updateById(account);
        } else {
            String username = text(req.get("username"));
            if (StringUtils.hasText(username)) {
                createAccount(id, username, text(req.get("password")), text(req.get("role")));
            }
        }
    }

    /** 删除员工：有关联账号一并删除；有房源/客户关联时拒绝 */
    public void delete(Long id) {
        requireAgent(id);
        long sellRefs = houseSellMapper.selectCount(new QueryWrapper<HouseSell>().eq("agent_id", id));
        long rentRefs = houseRentMapper.selectCount(new QueryWrapper<HouseRent>().eq("agent_id", id));
        long customerRefs = customerMapper.selectCount(new QueryWrapper<Customer>().eq("agent_id", id));
        if (sellRefs + rentRefs + customerRefs > 0) {
            throw new BizException("该员工名下存在房源或客户，无法删除（可先停用账号）");
        }
        adminUserMapper.delete(new QueryWrapper<AdminUser>().eq("agent_id", id));
        agentMapper.deleteById(id);
    }

    private void createAccount(Long agentId, String username, String password, String role) {
        if (adminUserMapper.selectCount(new QueryWrapper<AdminUser>().eq("username", username)) > 0) {
            throw new BizException("登录账号 " + username + " 已存在");
        }
        if (!StringUtils.hasText(password)) {
            password = "123456"; // 初始密码（演示）
        }
        if (!StringUtils.hasText(role)) {
            role = "sales";
        }
        requireRoleCode(role);
        AdminUser account = new AdminUser();
        account.setUsername(username);
        account.setPassword(password);
        account.setRole(role);
        account.setAgentId(agentId);
        adminUserMapper.insert(account);
    }

    private void requireRoleCode(String role) {
        if (sysRoleMapper.selectCount(new QueryWrapper<SysRole>().eq("code", role)) == 0) {
            throw new BizException("角色编码 " + role + " 不存在");
        }
    }

    private Agent requireAgent(Long id) {
        Agent agent = agentMapper.selectById(id);
        if (agent == null) {
            throw new BizException("员工不存在");
        }
        return agent;
    }

    private String text(Object value) {
        return value == null ? null : value.toString();
    }
}
