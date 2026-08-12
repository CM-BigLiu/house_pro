package com.housepro.server.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.housepro.server.common.BizException;
import com.housepro.server.common.PageResult;
import com.housepro.server.dto.req.AppointmentReq;
import com.housepro.server.dto.vo.AppointmentVO;
import com.housepro.server.entity.Agent;
import com.housepro.server.entity.Appointment;
import com.housepro.server.entity.Community;
import com.housepro.server.entity.HouseRent;
import com.housepro.server.entity.HouseSell;
import com.housepro.server.entity.User;
import com.housepro.server.mapper.AppointmentMapper;
import com.housepro.server.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 预约看房：C 端创建/我的列表/取消；管理端列表/确认/完成/取消。
 * 状态机：0 待确认 → 1 已确认 → 2 已完成；0/1 → 3 已取消。
 */
@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentMapper appointmentMapper;
    private final UserMapper userMapper;
    private final HouseAssembler assembler;

    /** C 端创建预约：经纪人取房源维护人 */
    public void create(Long userId, AppointmentReq req) {
        if (req == null || req.getHouseType() == null || req.getHouseId() == null || req.getAppointTime() == null) {
            throw new BizException("houseType、houseId、appointTime 不能为空");
        }
        Long agentId;
        if (req.getHouseType() == 1) {
            HouseSell house = assembler.sellMap(List.of(req.getHouseId())).get(req.getHouseId());
            if (house == null || house.getStatus() == null || house.getStatus() != 1) {
                throw new BizException("房源不存在或已下架");
            }
            agentId = house.getAgentId();
        } else if (req.getHouseType() == 2) {
            HouseRent house = assembler.rentMap(List.of(req.getHouseId())).get(req.getHouseId());
            if (house == null || house.getStatus() == null || house.getStatus() != 1) {
                throw new BizException("房源不存在或已下架");
            }
            agentId = house.getAgentId();
        } else {
            throw new BizException("houseType 只能为 1（出售）或 2（出租）");
        }
        Appointment appointment = new Appointment();
        appointment.setHouseType(req.getHouseType());
        appointment.setHouseId(req.getHouseId());
        appointment.setUserId(userId);
        appointment.setAgentId(agentId);
        appointment.setAppointTime(req.getAppointTime());
        appointment.setRemark(req.getRemark());
        appointment.setStatus(0);
        appointmentMapper.insert(appointment);
    }

    /** C 端我的预约列表（含房源摘要与状态） */
    public List<AppointmentVO> my(Long userId) {
        List<Appointment> appointments = appointmentMapper.selectList(new QueryWrapper<Appointment>()
                .eq("user_id", userId).orderByDesc("id"));
        return assemble(appointments, false);
    }

    /** C 端取消预约：仅本人的待确认/已确认单可取消 */
    public void cancel(Long userId, Long id) {
        Appointment appointment = appointmentMapper.selectById(id);
        if (appointment == null || !Objects.equals(appointment.getUserId(), userId)) {
            throw new BizException("预约不存在");
        }
        if (appointment.getStatus() != 0 && appointment.getStatus() != 1) {
            throw new BizException("当前状态不可取消");
        }
        Appointment update = new Appointment();
        update.setId(id);
        update.setStatus(3);
        appointmentMapper.updateById(update);
    }

    /** 管理端预约单列表（status 可选过滤） */
    public PageResult<AppointmentVO> adminPage(Integer status, int page, int size) {
        QueryWrapper<Appointment> qw = new QueryWrapper<>();
        if (status != null) {
            qw.eq("status", status);
        }
        qw.orderByDesc("id");
        Page<Appointment> p = appointmentMapper.selectPage(new Page<>(page, size), qw);
        return PageResult.of(p.getTotal(), assemble(p.getRecords(), true));
    }

    /** 管理端状态流转：confirm(0→1) / complete(1→2) / cancel(0|1→3) */
    public void transition(Long id, String action) {
        Appointment appointment = appointmentMapper.selectById(id);
        if (appointment == null) {
            throw new BizException("预约不存在");
        }
        int from = appointment.getStatus();
        int to;
        switch (action) {
            case "confirm" -> {
                if (from != 0) {
                    throw new BizException("仅待确认预约可确认");
                }
                to = 1;
            }
            case "complete" -> {
                if (from != 1) {
                    throw new BizException("仅已确认预约可完成");
                }
                to = 2;
            }
            case "cancel" -> {
                if (from != 0 && from != 1) {
                    throw new BizException("当前状态不可取消");
                }
                to = 3;
            }
            default -> throw new BizException("不支持的操作");
        }
        Appointment update = new Appointment();
        update.setId(id);
        update.setStatus(to);
        appointmentMapper.updateById(update);
    }

    /** 批量组装：房源摘要 + 经纪人 +（管理端）用户信息，避免 N+1 */
    private List<AppointmentVO> assemble(List<Appointment> appointments, boolean withUser) {
        List<AppointmentVO> list = new ArrayList<>();
        if (appointments == null || appointments.isEmpty()) {
            return list;
        }
        Set<Long> sellIds = appointments.stream().filter(a -> a.getHouseType() == 1)
                .map(Appointment::getHouseId).collect(Collectors.toSet());
        Set<Long> rentIds = appointments.stream().filter(a -> a.getHouseType() == 2)
                .map(Appointment::getHouseId).collect(Collectors.toSet());
        Map<Long, HouseSell> sellMap = assembler.sellMap(sellIds);
        Map<Long, HouseRent> rentMap = assembler.rentMap(rentIds);
        Map<Long, String> sellCovers = assembler.coverMap(1, sellIds);
        Map<Long, String> rentCovers = assembler.coverMap(2, rentIds);

        Set<Long> communityIds = sellMap.values().stream().map(HouseSell::getCommunityId)
                .collect(Collectors.toSet());
        communityIds.addAll(rentMap.values().stream().map(HouseRent::getCommunityId)
                .collect(Collectors.toSet()));
        Map<Long, Community> communityMap = assembler.communityMap(communityIds);
        Map<Long, Agent> agentMap = assembler.agentMap(
                appointments.stream().map(Appointment::getAgentId).collect(Collectors.toSet()));
        Map<Long, User> userMap = withUser
                ? userMapper.selectBatchIds(appointments.stream().map(Appointment::getUserId)
                        .collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(User::getId, u -> u))
                : Map.of();

        for (Appointment a : appointments) {
            AppointmentVO vo = new AppointmentVO();
            vo.setId(a.getId());
            vo.setHouseType(a.getHouseType());
            vo.setHouseId(a.getHouseId());
            vo.setAppointTime(a.getAppointTime());
            vo.setStatus(a.getStatus());
            vo.setRemark(a.getRemark());
            vo.setCreateTime(a.getCreateTime());
            vo.setAgentId(a.getAgentId());
            vo.setUserId(a.getUserId());

            Long communityId = null;
            if (a.getHouseType() == 1) {
                HouseSell house = sellMap.get(a.getHouseId());
                if (house != null) {
                    vo.setHouseTitle(house.getTitle());
                    vo.setPrice(house.getTotalPrice());
                    vo.setCoverImage(sellCovers.get(a.getHouseId()));
                    communityId = house.getCommunityId();
                }
            } else {
                HouseRent house = rentMap.get(a.getHouseId());
                if (house != null) {
                    vo.setHouseTitle(house.getTitle());
                    vo.setPrice(house.getRentPrice());
                    vo.setCoverImage(rentCovers.get(a.getHouseId()));
                    communityId = house.getCommunityId();
                }
            }
            Community community = communityId == null ? null : communityMap.get(communityId);
            vo.setCommunityName(community == null ? null : community.getName());
            Agent agent = a.getAgentId() == null ? null : agentMap.get(a.getAgentId());
            if (agent != null) {
                vo.setAgentName(agent.getName());
                vo.setAgentPhone(agent.getPhone());
            }
            User user = userMap.get(a.getUserId());
            if (user != null) {
                vo.setUserPhone(user.getPhone());
                vo.setUserNickname(user.getNickname());
            }
            list.add(vo);
        }
        return list;
    }
}
