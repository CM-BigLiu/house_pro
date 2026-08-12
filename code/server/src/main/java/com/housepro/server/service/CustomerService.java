package com.housepro.server.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.housepro.server.common.AdminSession;
import com.housepro.server.common.BizException;
import com.housepro.server.common.PageResult;
import com.housepro.server.dto.req.CustomerFollowReq;
import com.housepro.server.dto.req.CustomerReq;
import com.housepro.server.dto.vo.CustomerFollowVO;
import com.housepro.server.dto.vo.CustomerVO;
import com.housepro.server.entity.Agent;
import com.housepro.server.entity.Customer;
import com.housepro.server.entity.CustomerFollow;
import com.housepro.server.mapper.AgentMapper;
import com.housepro.server.mapper.CustomerFollowMapper;
import com.housepro.server.mapper.CustomerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 客户管理：买卖客户（type=1）与租赁客户（type=2）分组管理。
 * 状态机：0 潜在 -> 1 跟进中 -> 2 已成交 / 3 已流失；添加跟进时 0 自动变 1。
 * V2.2：业务员只能查看/操作自己客户；新增客户归属经纪人自动处理。
 */
@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerMapper customerMapper;
    private final CustomerFollowMapper customerFollowMapper;
    private final AgentMapper agentMapper;

    public PageResult<CustomerVO> page(Integer type, Integer status, String keyword, int page, int size, AdminSession session) {
        QueryWrapper<Customer> qw = new QueryWrapper<>();
        if (type != null) {
            qw.eq("type", type);
        }
        if (status != null) {
            qw.eq("status", status);
        }
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like("name", keyword).or().like("phone", keyword));
        }
        applyAgentScope(qw, session);
        qw.orderByDesc("id");
        Page<Customer> p = customerMapper.selectPage(new Page<>(page, size), qw);

        List<Customer> records = p.getRecords();
        if (records.isEmpty()) {
            return PageResult.empty();
        }
        Map<Long, Agent> agentMap = agentMapper.selectBatchIds(records.stream()
                        .map(Customer::getAgentId).filter(Objects::nonNull)
                        .collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(Agent::getId, a -> a));
        Map<Long, java.time.LocalDateTime> lastFollowMap = new HashMap<>();
        customerFollowMapper.selectList(new QueryWrapper<CustomerFollow>()
                        .in("customer_id", records.stream().map(Customer::getId).collect(Collectors.toSet()))
                        .orderByDesc("create_time").orderByDesc("id"))
                .forEach(f -> lastFollowMap.putIfAbsent(f.getCustomerId(), f.getCreateTime()));

        List<CustomerVO> list = new ArrayList<>();
        for (Customer c : records) {
            CustomerVO vo = new CustomerVO();
            vo.setId(c.getId());
            vo.setName(c.getName());
            vo.setPhone(c.getPhone());
            vo.setType(c.getType());
            vo.setIntent(c.getIntent());
            vo.setAgentId(c.getAgentId());
            Agent agent = c.getAgentId() == null ? null : agentMap.get(c.getAgentId());
            vo.setAgentName(agent == null ? null : agent.getName());
            vo.setStatus(c.getStatus());
            vo.setRemark(c.getRemark());
            vo.setCreateTime(c.getCreateTime());
            vo.setLastFollowTime(lastFollowMap.get(c.getId()));
            list.add(vo);
        }
        return PageResult.of(p.getTotal(), list);
    }

    public Customer create(CustomerReq req, AdminSession session) {
        validate(req);
        Customer c = new Customer();
        apply(c, req);
        c.setAgentId(resolveAgentId(req.getAgentId(), session));
        c.setStatus(0);
        customerMapper.insert(c);
        return c;
    }

    public void update(Long id, CustomerReq req, AdminSession session) {
        Customer exist = customerMapper.selectById(id);
        if (exist == null) {
            throw new BizException("客户不存在");
        }
        checkOwner(exist, session);
        validate(req);
        apply(exist, req);
        if (req.getAgentId() != null) {
            if (!session.isAdmin() && !session.isManager()) {
                throw new BizException(403, "无权限修改归属经纪人");
            }
            exist.setAgentId(req.getAgentId());
        }
        if (req.getStatus() != null) {
            if (req.getStatus() < 0 || req.getStatus() > 3) {
                throw new BizException("status 只能为 0（潜在）、1（跟进中）、2（已成交）、3（已流失）");
            }
            exist.setStatus(req.getStatus());
        }
        customerMapper.updateById(exist);
    }

    public void delete(Long id, AdminSession session) {
        Customer c = customerMapper.selectById(id);
        if (c == null) {
            throw new BizException("客户不存在");
        }
        checkOwner(c, session);
        customerMapper.deleteById(id);
        customerFollowMapper.delete(new QueryWrapper<CustomerFollow>().eq("customer_id", id));
    }

    public List<CustomerFollowVO> follows(Long customerId) {
        if (customerMapper.selectById(customerId) == null) {
            throw new BizException("客户不存在");
        }
        List<CustomerFollow> records = customerFollowMapper.selectList(new QueryWrapper<CustomerFollow>()
                .eq("customer_id", customerId)
                .orderByDesc("create_time").orderByDesc("id"));
        Map<Long, Agent> agentMap = records.isEmpty() ? Map.of()
                : agentMapper.selectBatchIds(records.stream().map(CustomerFollow::getAgentId)
                        .filter(Objects::nonNull).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(Agent::getId, a -> a));
        List<CustomerFollowVO> list = new ArrayList<>();
        for (CustomerFollow f : records) {
            CustomerFollowVO vo = new CustomerFollowVO();
            vo.setId(f.getId());
            vo.setCustomerId(f.getCustomerId());
            vo.setAgentId(f.getAgentId());
            Agent agent = f.getAgentId() == null ? null : agentMap.get(f.getAgentId());
            vo.setAgentName(agent == null ? null : agent.getName());
            vo.setContent(f.getContent());
            vo.setCreateTime(f.getCreateTime());
            list.add(vo);
        }
        return list;
    }

    public void addFollow(Long customerId, CustomerFollowReq req, AdminSession session) {
        if (req == null || !StringUtils.hasText(req.getContent())) {
            throw new BizException("跟进内容不能为空");
        }
        Customer c = customerMapper.selectById(customerId);
        if (c == null) {
            throw new BizException("客户不存在");
        }
        checkOwner(c, session);
        CustomerFollow f = new CustomerFollow();
        f.setCustomerId(customerId);
        f.setAgentId(session.getAgentId());
        f.setContent(req.getContent());
        customerFollowMapper.insert(f);
        if (c.getStatus() != null && c.getStatus() == 0) {
            Customer update = new Customer();
            update.setId(customerId);
            update.setStatus(1);
            customerMapper.updateById(update);
        }
    }

    private void validate(CustomerReq req) {
        if (req == null || !StringUtils.hasText(req.getName()) || !StringUtils.hasText(req.getPhone())) {
            throw new BizException("客户姓名和电话不能为空");
        }
        if (req.getType() == null || (req.getType() != 1 && req.getType() != 2)) {
            throw new BizException("type 只能为 1（买卖客户）或 2（租赁客户）");
        }
    }

    private void apply(Customer c, CustomerReq req) {
        c.setName(req.getName());
        c.setPhone(req.getPhone());
        c.setType(req.getType());
        c.setIntent(req.getIntent());
        c.setRemark(req.getRemark());
    }

    private void applyAgentScope(QueryWrapper<Customer> qw, AdminSession session) {
        if (session == null || session.isAdmin() || session.isManager()) {
            return;
        }
        Long agentId = session.getAgentId();
        if (agentId != null) {
            qw.eq("agent_id", agentId);
        }
    }

    private Long resolveAgentId(Long reqAgentId, AdminSession session) {
        if (session == null) {
            return reqAgentId;
        }
        if (session.isAdmin() || session.isManager()) {
            return reqAgentId != null ? reqAgentId : session.getAgentId();
        }
        return session.getAgentId();
    }

    private void checkOwner(Customer c, AdminSession session) {
        if (session == null || session.isAdmin() || session.isManager()) {
            return;
        }
        if (!Objects.equals(c.getAgentId(), session.getAgentId())) {
            throw new BizException(403, "只能操作自己名下的客户");
        }
    }
}
