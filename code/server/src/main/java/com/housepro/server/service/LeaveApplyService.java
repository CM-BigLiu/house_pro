package com.housepro.server.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.housepro.server.common.AdminSession;
import com.housepro.server.common.BizException;
import com.housepro.server.common.PageResult;
import com.housepro.server.dto.req.LeaveApplyReq;
import com.housepro.server.dto.vo.LeaveApplyVO;
import com.housepro.server.entity.Agent;
import com.housepro.server.entity.LeaveApply;
import com.housepro.server.mapper.AgentMapper;
import com.housepro.server.mapper.LeaveApplyMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 请假申请：经纪人申请（0 待审批），管理员审批（1 已批准 / 2 已驳回）。
 * 批准时把覆盖日期范围的考勤记录置为 4 请假。
 */
@Service
@RequiredArgsConstructor
public class LeaveApplyService {

    private final LeaveApplyMapper leaveApplyMapper;
    private final AgentMapper agentMapper;
    private final AttendanceService attendanceService;

    /** 请假申请列表：agent 只看自己，admin 看全部（可按 status 过滤） */
    public PageResult<LeaveApplyVO> page(AdminSession session, Integer status, int page, int size) {
        QueryWrapper<LeaveApply> qw = new QueryWrapper<>();
        if (!"admin".equals(session.getRole())) {
            Long agentId = session.getAgentId();
            if (agentId == null) {
                throw new BizException("当前账号未关联经纪人，无法使用该功能");
            }
            qw.eq("agent_id", agentId);
        }
        if (status != null) {
            qw.eq("status", status);
        }
        qw.orderByDesc("id");
        Page<LeaveApply> p = leaveApplyMapper.selectPage(new Page<>(page, size), qw);

        List<LeaveApply> records = p.getRecords();
        if (records.isEmpty()) {
            return PageResult.empty();
        }
        Map<Long, Agent> agentMap = agentMapper.selectBatchIds(records.stream()
                        .map(LeaveApply::getAgentId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(Agent::getId, a -> a));
        List<LeaveApplyVO> list = new ArrayList<>();
        for (LeaveApply la : records) {
            LeaveApplyVO vo = new LeaveApplyVO();
            vo.setId(la.getId());
            vo.setAgentId(la.getAgentId());
            Agent agent = agentMap.get(la.getAgentId());
            vo.setAgentName(agent == null ? null : agent.getName());
            vo.setLeaveType(la.getLeaveType());
            vo.setStartTime(la.getStartTime());
            vo.setEndTime(la.getEndTime());
            vo.setReason(la.getReason());
            vo.setStatus(la.getStatus());
            vo.setAuditor(la.getAuditor());
            vo.setCreateTime(la.getCreateTime());
            list.add(vo);
        }
        return PageResult.of(p.getTotal(), list);
    }

    /** 经纪人申请请假 */
    public void apply(AdminSession session, LeaveApplyReq req) {
        Long agentId = session.getAgentId();
        if (agentId == null) {
            throw new BizException("当前账号未关联经纪人，无法申请请假");
        }
        if (req == null || req.getStartTime() == null || req.getEndTime() == null) {
            throw new BizException("请假起止时间不能为空");
        }
        if (req.getEndTime().isBefore(req.getStartTime())) {
            throw new BizException("结束时间不能早于开始时间");
        }
        if (req.getLeaveType() == null || req.getLeaveType().isBlank()) {
            throw new BizException("请假类型不能为空");
        }
        LeaveApply la = new LeaveApply();
        la.setAgentId(agentId);
        la.setLeaveType(req.getLeaveType());
        la.setStartTime(req.getStartTime());
        la.setEndTime(req.getEndTime());
        la.setReason(req.getReason());
        la.setStatus(0);
        leaveApplyMapper.insert(la);
    }

    /** 管理员审批：{status: 1 已批准 / 2 已驳回}；批准时考勤置为请假 */
    public void audit(AdminSession session, Long id, Integer status) {
        if (!"admin".equals(session.getRole())) {
            throw new BizException(403, "仅管理员可审批请假申请");
        }
        if (status == null || (status != 1 && status != 2)) {
            throw new BizException("status 只能为 1（已批准）或 2（已驳回）");
        }
        LeaveApply la = leaveApplyMapper.selectById(id);
        if (la == null) {
            throw new BizException("请假申请不存在");
        }
        if (la.getStatus() != null && la.getStatus() != 0) {
            throw new BizException("该申请已审批，请勿重复操作");
        }
        LeaveApply update = new LeaveApply();
        update.setId(id);
        update.setStatus(status);
        update.setAuditor(session.getUsername());
        leaveApplyMapper.updateById(update);
        if (status == 1) {
            attendanceService.markLeaveRange(la.getAgentId(), la.getStartTime(), la.getEndTime());
        }
    }
}
