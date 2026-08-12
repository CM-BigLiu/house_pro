package com.housepro.server.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.housepro.server.dto.vo.RentListItemVO;
import com.housepro.server.dto.vo.SellListItemVO;
import com.housepro.server.entity.Agent;
import com.housepro.server.entity.Community;
import com.housepro.server.entity.HouseImage;
import com.housepro.server.entity.HouseRent;
import com.housepro.server.entity.HouseSell;
import com.housepro.server.mapper.AgentMapper;
import com.housepro.server.mapper.CommunityMapper;
import com.housepro.server.mapper.HouseImageMapper;
import com.housepro.server.mapper.HouseRentMapper;
import com.housepro.server.mapper.HouseSellMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 房源相关批量数据组装：避免列表 N+1 查询。
 * - 首图：按 house_id 批量查 house_image（sort 升序第一张），内存分组
 * - 小区名 / 经纪人名：selectBatchIds 批量查后内存组装
 */
@Component
@RequiredArgsConstructor
public class HouseAssembler {

    private final CommunityMapper communityMapper;
    private final HouseImageMapper houseImageMapper;
    private final AgentMapper agentMapper;
    private final HouseSellMapper houseSellMapper;
    private final HouseRentMapper houseRentMapper;

    /**
     * 追加商圈过滤（community_id 经 community 表中转）。
     * @return false 表示该商圈下无小区，调用方应短路返回空结果
     */
    public <T> boolean applyBizcircle(QueryWrapper<T> qw, Long bizcircleId) {
        if (bizcircleId == null) {
            return true;
        }
        List<Long> ids = communityIdsOfBizcircle(bizcircleId);
        if (ids.isEmpty()) {
            return false;
        }
        qw.in("community_id", ids);
        return true;
    }

    /** 追加关键词过滤：标题模糊 或 小区名模糊（OR 关系） */
    public <T> void applyKeyword(QueryWrapper<T> qw, String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return;
        }
        List<Long> ids = communityMapper.selectObjs(
                        new QueryWrapper<Community>().select("id").like("name", keyword))
                .stream().map(o -> ((Number) o).longValue()).collect(Collectors.toList());
        if (ids.isEmpty()) {
            qw.like("title", keyword);
        } else {
            qw.and(w -> w.like("title", keyword).or().in("community_id", ids));
        }
    }

    /** 商圈 -> 小区 id 列表 */
    public List<Long> communityIdsOfBizcircle(Long bizcircleId) {
        return communityMapper.selectObjs(
                        new QueryWrapper<Community>().select("id").eq("bizcircle_id", bizcircleId))
                .stream().map(o -> ((Number) o).longValue()).collect(Collectors.toList());
    }

    /** 批量取首图：houseId -> url（sort 升序的第一张） */
    public Map<Long, String> coverMap(int houseType, Collection<Long> houseIds) {
        List<Long> ids = distinctIds(houseIds);
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        List<HouseImage> images = houseImageMapper.selectList(new QueryWrapper<HouseImage>()
                .eq("house_type", houseType)
                .in("house_id", ids)
                .orderByAsc("sort").orderByAsc("id"));
        Map<Long, String> map = new HashMap<>();
        for (HouseImage img : images) {
            map.putIfAbsent(img.getHouseId(), img.getUrl());
        }
        return map;
    }

    public Map<Long, Community> communityMap(Collection<Long> ids) {
        List<Long> distinct = distinctIds(ids);
        if (distinct.isEmpty()) {
            return Collections.emptyMap();
        }
        return communityMapper.selectBatchIds(distinct).stream()
                .collect(Collectors.toMap(Community::getId, c -> c));
    }

    public Map<Long, Agent> agentMap(Collection<Long> ids) {
        List<Long> distinct = distinctIds(ids);
        if (distinct.isEmpty()) {
            return Collections.emptyMap();
        }
        return agentMapper.selectBatchIds(distinct).stream()
                .collect(Collectors.toMap(Agent::getId, a -> a));
    }

    public Map<Long, HouseSell> sellMap(Collection<Long> ids) {
        List<Long> distinct = distinctIds(ids);
        if (distinct.isEmpty()) {
            return Collections.emptyMap();
        }
        return houseSellMapper.selectBatchIds(distinct).stream()
                .collect(Collectors.toMap(HouseSell::getId, h -> h));
    }

    public Map<Long, HouseRent> rentMap(Collection<Long> ids) {
        List<Long> distinct = distinctIds(ids);
        if (distinct.isEmpty()) {
            return Collections.emptyMap();
        }
        return houseRentMapper.selectBatchIds(distinct).stream()
                .collect(Collectors.toMap(HouseRent::getId, h -> h));
    }

    /** 房源标题：houseId -> title */
    public Map<Long, String> titleMap(int houseType, Collection<Long> ids) {
        Map<Long, String> map = new HashMap<>();
        if (houseType == 1) {
            sellMap(ids).forEach((id, h) -> map.put(id, h.getTitle()));
        } else {
            rentMap(ids).forEach((id, h) -> map.put(id, h.getTitle()));
        }
        return map;
    }

    /** 出售房源 -> 列表项 VO（含小区名、经纪人名、首图） */
    public List<SellListItemVO> toSellItems(List<HouseSell> houses) {
        List<SellListItemVO> list = new ArrayList<>();
        if (houses == null || houses.isEmpty()) {
            return list;
        }
        Map<Long, Community> cm = communityMap(
                houses.stream().map(HouseSell::getCommunityId).collect(Collectors.toSet()));
        Map<Long, Agent> am = agentMap(
                houses.stream().map(HouseSell::getAgentId).collect(Collectors.toSet()));
        Map<Long, String> covers = coverMap(1,
                houses.stream().map(HouseSell::getId).collect(Collectors.toSet()));
        for (HouseSell h : houses) {
            SellListItemVO vo = new SellListItemVO();
            vo.setId(h.getId());
            vo.setUnitId(h.getUnitId());
            vo.setCommunityId(h.getCommunityId());
            vo.setTitle(h.getTitle());
            vo.setLayout(h.getLayout());
            vo.setArea(h.getArea());
            vo.setOrientation(h.getOrientation());
            vo.setFloorInfo(h.getFloorInfo());
            vo.setTotalPrice(h.getTotalPrice());
            vo.setUnitPrice(h.getUnitPrice());
            vo.setDecoration(h.getDecoration());
            vo.setTags(h.getTags());
            vo.setStatus(h.getStatus());
            vo.setAgentId(h.getAgentId());
            vo.setCreateTime(h.getCreateTime());
            Community c = cm.get(h.getCommunityId());
            vo.setCommunityName(c == null ? null : c.getName());
            Agent a = h.getAgentId() == null ? null : am.get(h.getAgentId());
            vo.setAgentName(a == null ? null : a.getName());
            vo.setCoverImage(covers.get(h.getId()));
            list.add(vo);
        }
        return list;
    }

    /** 出租房源 -> 列表项 VO（含小区名、经纪人名、首图） */
    public List<RentListItemVO> toRentItems(List<HouseRent> houses) {
        List<RentListItemVO> list = new ArrayList<>();
        if (houses == null || houses.isEmpty()) {
            return list;
        }
        Map<Long, Community> cm = communityMap(
                houses.stream().map(HouseRent::getCommunityId).collect(Collectors.toSet()));
        Map<Long, Agent> am = agentMap(
                houses.stream().map(HouseRent::getAgentId).collect(Collectors.toSet()));
        Map<Long, String> covers = coverMap(2,
                houses.stream().map(HouseRent::getId).collect(Collectors.toSet()));
        for (HouseRent h : houses) {
            RentListItemVO vo = new RentListItemVO();
            vo.setId(h.getId());
            vo.setUnitId(h.getUnitId());
            vo.setCommunityId(h.getCommunityId());
            vo.setTitle(h.getTitle());
            vo.setLayout(h.getLayout());
            vo.setArea(h.getArea());
            vo.setOrientation(h.getOrientation());
            vo.setFloorInfo(h.getFloorInfo());
            vo.setRentPrice(h.getRentPrice());
            vo.setDeposit(h.getDeposit());
            vo.setRentType(h.getRentType());
            vo.setTags(h.getTags());
            vo.setStatus(h.getStatus());
            vo.setAgentId(h.getAgentId());
            vo.setCreateTime(h.getCreateTime());
            Community c = cm.get(h.getCommunityId());
            vo.setCommunityName(c == null ? null : c.getName());
            Agent a = h.getAgentId() == null ? null : am.get(h.getAgentId());
            vo.setAgentName(a == null ? null : a.getName());
            vo.setCoverImage(covers.get(h.getId()));
            list.add(vo);
        }
        return list;
    }

    private List<Long> distinctIds(Collection<Long> ids) {
        if (ids == null) {
            return Collections.emptyList();
        }
        return ids.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }
}
