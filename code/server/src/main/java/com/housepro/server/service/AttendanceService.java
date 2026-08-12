package com.housepro.server.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.housepro.server.common.AdminSession;
import com.housepro.server.common.BizException;
import com.housepro.server.common.PageResult;
import com.housepro.server.dto.vo.AttendanceVO;
import com.housepro.server.entity.Agent;
import com.housepro.server.entity.Attendance;
import com.housepro.server.mapper.AgentMapper;
import com.housepro.server.mapper.AttendanceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 员工考勤：打卡（上班卡 9:30 后迟到 / 下班卡 17:30 前早退）、
 * 管理员标记旷工/休息/正常、月度统计。
 * 状态：0 正常 1 迟到 2 早退 3 旷工 4 请假 5 休息。
 */
@Service
@RequiredArgsConstructor
public class AttendanceService {

    /** 上班卡界限：09:30 后算迟到 */
    private static final LocalTime WORK_START = LocalTime.of(9, 30);
    /** 下班卡界限：17:30 前算早退 */
    private static final LocalTime WORK_END = LocalTime.of(17, 30);

    private final AttendanceMapper attendanceMapper;
    private final AgentMapper agentMapper;

    /** 上班打卡：当天无记录则新建；重复打卡返回已有记录 */
    public Attendance checkIn(AdminSession session) {
        Long agentId = requireAgentId(session);
        LocalDate today = LocalDate.now();
        Attendance exist = findOne(agentId, today);
        if (exist != null) {
            return exist;
        }
        Attendance a = new Attendance();
        a.setAgentId(agentId);
        a.setWorkDate(today);
        LocalDateTime now = LocalDateTime.now();
        a.setCheckIn(now);
        a.setStatus(now.toLocalTime().isAfter(WORK_START) ? 1 : 0);
        attendanceMapper.insert(a);
        return a;
    }

    /** 下班打卡：当天必须先有上班卡；17:30 前且当前状态为正常则记早退 */
    public Attendance checkOut(AdminSession session) {
        Long agentId = requireAgentId(session);
        LocalDate today = LocalDate.now();
        Attendance exist = findOne(agentId, today);
        if (exist == null || exist.getCheckIn() == null) {
            throw new BizException("请先打上班卡");
        }
        LocalDateTime now = LocalDateTime.now();
        exist.setCheckOut(now);
        if (now.toLocalTime().isBefore(WORK_END) && exist.getStatus() != null && exist.getStatus() == 0) {
            exist.setStatus(2);
        }
        attendanceMapper.updateById(exist);
        return exist;
    }

    /** 考勤列表：admin 可传 agentId 查任意人；agent 强制只看自己 */
    public PageResult<AttendanceVO> page(AdminSession session, String month, Long agentId, int page, int size) {
        QueryWrapper<Attendance> qw = new QueryWrapper<>();
        if ("admin".equals(session.getRole())) {
            if (agentId != null) {
                qw.eq("agent_id", agentId);
            }
        } else {
            qw.eq("agent_id", requireAgentId(session));
        }
        if (StringUtils.hasText(month)) {
            // month 格式 yyyy-MM，按日期区间过滤
            LocalDate start = LocalDate.parse(month + "-01");
            qw.ge("work_date", start);
            qw.lt("work_date", start.plusMonths(1));
        }
        qw.orderByDesc("work_date").orderByDesc("id");
        Page<Attendance> p = attendanceMapper.selectPage(new Page<>(page, size), qw);
        return PageResult.of(p.getTotal(), toVOList(p.getRecords()));
    }

    /** 管理员标记：{status: 0 正常 / 3 旷工 / 5 休息, remark?} */
    public void markStatus(Long id, Integer status, String remark) {
        if (status == null || (status != 0 && status != 3 && status != 5)) {
            throw new BizException("status 只能为 0（正常）、3（旷工）、5（休息）");
        }
        Attendance exist = attendanceMapper.selectById(id);
        if (exist == null) {
            throw new BizException("考勤记录不存在");
        }
        Attendance update = new Attendance();
        update.setId(id);
        update.setStatus(status);
        update.setRemark(remark);
        attendanceMapper.updateById(update);
    }

    /** 月度统计：{normal, late, early, absent, leave, rest} 天数 */
    public Map<String, Long> stats(AdminSession session, String month, Long agentId) {
        Long targetAgentId;
        if ("admin".equals(session.getRole())) {
            targetAgentId = agentId;
        } else {
            targetAgentId = requireAgentId(session);
        }
        QueryWrapper<Attendance> qw = new QueryWrapper<>();
        if (targetAgentId != null) {
            qw.eq("agent_id", targetAgentId);
        }
        if (StringUtils.hasText(month)) {
            LocalDate start = LocalDate.parse(month + "-01");
            qw.ge("work_date", start);
            qw.lt("work_date", start.plusMonths(1));
        }
        Map<Integer, Long> countMap = attendanceMapper.selectList(qw).stream()
                .collect(Collectors.groupingBy(Attendance::getStatus, Collectors.counting()));
        Map<String, Long> result = new LinkedHashMap<>();
        result.put("normal", countMap.getOrDefault(0, 0L));
        result.put("late", countMap.getOrDefault(1, 0L));
        result.put("early", countMap.getOrDefault(2, 0L));
        result.put("absent", countMap.getOrDefault(3, 0L));
        result.put("leave", countMap.getOrDefault(4, 0L));
        result.put("rest", countMap.getOrDefault(5, 0L));
        return result;
    }

    /** 请假审批通过时调用：把 [start, end] 覆盖的每个自然日置为 4 请假（无记录则补建） */
    public void markLeaveRange(Long agentId, LocalDateTime start, LocalDateTime end) {
        LocalDate day = start.toLocalDate();
        LocalDate last = end.toLocalDate();
        while (!day.isAfter(last)) {
            Attendance exist = findOne(agentId, day);
            if (exist == null) {
                Attendance a = new Attendance();
                a.setAgentId(agentId);
                a.setWorkDate(day);
                a.setStatus(4);
                a.setRemark("请假");
                attendanceMapper.insert(a);
            } else {
                Attendance update = new Attendance();
                update.setId(exist.getId());
                update.setStatus(4);
                update.setRemark("请假");
                attendanceMapper.updateById(update);
            }
            day = day.plusDays(1);
        }
    }

    private Attendance findOne(Long agentId, LocalDate workDate) {
        return attendanceMapper.selectOne(new QueryWrapper<Attendance>()
                .eq("agent_id", agentId).eq("work_date", workDate).last("LIMIT 1"));
    }

    private Long requireAgentId(AdminSession session) {
        Long agentId = session.getAgentId();
        if (agentId == null) {
            throw new BizException("当前账号未关联经纪人，无法使用该功能");
        }
        return agentId;
    }

    private List<AttendanceVO> toVOList(List<Attendance> records) {
        if (records.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, Agent> agentMap = agentMapper.selectBatchIds(records.stream()
                        .map(Attendance::getAgentId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(Agent::getId, a -> a));
        List<AttendanceVO> list = new ArrayList<>();
        for (Attendance a : records) {
            AttendanceVO vo = new AttendanceVO();
            vo.setId(a.getId());
            vo.setAgentId(a.getAgentId());
            Agent agent = agentMap.get(a.getAgentId());
            vo.setAgentName(agent == null ? null : agent.getName());
            vo.setWorkDate(a.getWorkDate());
            vo.setCheckIn(a.getCheckIn());
            vo.setCheckOut(a.getCheckOut());
            vo.setStatus(a.getStatus());
            vo.setRemark(a.getRemark());
            vo.setCreateTime(a.getCreateTime());
            list.add(vo);
        }
        return list;
    }

    /** 日期格式化工具（yyyy-MM-dd），供 controller 校验 month 参数 */
    public static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");
}
