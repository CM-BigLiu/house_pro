package com.housepro.server.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.housepro.server.common.BizException;
import com.housepro.server.common.PageResult;
import com.housepro.server.dto.vo.MapPointVO;
import com.housepro.server.dto.vo.RentListItemVO;
import com.housepro.server.dto.vo.SellListItemVO;
import com.housepro.server.entity.Agent;
import com.housepro.server.entity.Community;
import com.housepro.server.entity.HouseImage;
import com.housepro.server.entity.HousePriceLog;
import com.housepro.server.entity.HouseRent;
import com.housepro.server.entity.HouseSell;
import com.housepro.server.mapper.AgentMapper;
import com.housepro.server.mapper.CommunityMapper;
import com.housepro.server.mapper.HouseImageMapper;
import com.housepro.server.mapper.HousePriceLogMapper;
import com.housepro.server.mapper.HouseRentMapper;
import com.housepro.server.mapper.HouseSellMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * C 端房源查询：多条件筛选列表、详情聚合、地图找房点位。
 * 列表/详情仅展示上架（status=1）房源。
 */
@Service
@RequiredArgsConstructor
public class HouseQueryService {

    private final HouseSellMapper houseSellMapper;
    private final HouseRentMapper houseRentMapper;
    private final CommunityMapper communityMapper;
    private final HouseImageMapper houseImageMapper;
    private final HousePriceLogMapper housePriceLogMapper;
    private final AgentMapper agentMapper;
    private final HouseAssembler assembler;

    /** 出售房源列表：bizcircleId/keyword/layout/价格/面积/朝向/标签/排序/分页，list 项含首图 */
    public PageResult<SellListItemVO> sellList(Long bizcircleId, String keyword, String layout,
                                               BigDecimal minPrice, BigDecimal maxPrice,
                                               BigDecimal minArea, BigDecimal maxArea,
                                               String orientation, String tag, String sort,
                                               int page, int size) {
        QueryWrapper<HouseSell> qw = new QueryWrapper<HouseSell>().eq("status", 1);
        if (!assembler.applyBizcircle(qw, bizcircleId)) {
            return PageResult.empty();
        }
        assembler.applyKeyword(qw, keyword);
        if (StringUtils.hasText(layout)) {
            qw.like("layout", layout);
        }
        if (minPrice != null) {
            qw.ge("total_price", minPrice);
        }
        if (maxPrice != null) {
            qw.le("total_price", maxPrice);
        }
        if (minArea != null) {
            qw.ge("area", minArea);
        }
        if (maxArea != null) {
            qw.le("area", maxArea);
        }
        if (StringUtils.hasText(orientation)) {
            qw.eq("orientation", orientation);
        }
        if (StringUtils.hasText(tag)) {
            qw.like("tags", tag);
        }
        applySort(qw, sort, "total_price");
        Page<HouseSell> p = houseSellMapper.selectPage(new Page<>(page, size), qw);
        return PageResult.of(p.getTotal(), assembler.toSellItems(p.getRecords()));
    }

    /** 出租房源列表：同出售，另有 rentType；价格区间作用于租金 */
    public PageResult<RentListItemVO> rentList(Long bizcircleId, String keyword, String layout,
                                               BigDecimal minPrice, BigDecimal maxPrice,
                                               BigDecimal minArea, BigDecimal maxArea,
                                               String orientation, String tag, Integer rentType, String sort,
                                               int page, int size) {
        QueryWrapper<HouseRent> qw = new QueryWrapper<HouseRent>().eq("status", 1);
        if (!assembler.applyBizcircle(qw, bizcircleId)) {
            return PageResult.empty();
        }
        assembler.applyKeyword(qw, keyword);
        if (StringUtils.hasText(layout)) {
            qw.like("layout", layout);
        }
        if (minPrice != null) {
            qw.ge("rent_price", minPrice);
        }
        if (maxPrice != null) {
            qw.le("rent_price", maxPrice);
        }
        if (minArea != null) {
            qw.ge("area", minArea);
        }
        if (maxArea != null) {
            qw.le("area", maxArea);
        }
        if (StringUtils.hasText(orientation)) {
            qw.eq("orientation", orientation);
        }
        if (StringUtils.hasText(tag)) {
            qw.like("tags", tag);
        }
        if (rentType != null) {
            qw.eq("rent_type", rentType);
        }
        applySort(qw, sort, "rent_price");
        Page<HouseRent> p = houseRentMapper.selectPage(new Page<>(page, size), qw);
        return PageResult.of(p.getTotal(), assembler.toRentItems(p.getRecords()));
    }

    /** 排序白名单：default/price_asc/price_desc/area_desc/time_desc（其余按 default） */
    private void applySort(QueryWrapper<?> qw, String sort, String priceColumn) {
        String s = StringUtils.hasText(sort) ? sort : "default";
        switch (s) {
            case "price_asc" -> qw.orderByAsc(priceColumn);
            case "price_desc" -> qw.orderByDesc(priceColumn);
            case "area_desc" -> qw.orderByDesc("area");
            case "time_desc" -> qw.orderByDesc("create_time");
            default -> qw.orderByDesc("id");
        }
    }

    /** 出售详情聚合：房源 + 小区 + 图片 + 调价历史 + 维护经纪人 + 同小区在售前 5 */
    public Map<String, Object> sellDetail(Long id) {
        HouseSell house = houseSellMapper.selectById(id);
        if (house == null) {
            throw new BizException("房源不存在");
        }
        Community community = communityMapper.selectById(house.getCommunityId());
        List<HouseImage> images = houseImageMapper.selectList(new QueryWrapper<HouseImage>()
                .eq("house_type", 1).eq("house_id", id)
                .orderByAsc("sort").orderByAsc("id"));
        List<HousePriceLog> priceLogs = housePriceLogMapper.selectList(new QueryWrapper<HousePriceLog>()
                .eq("house_type", 1).eq("house_id", id)
                .orderByDesc("create_time").orderByDesc("id"));
        Agent agent = house.getAgentId() == null ? null : agentMapper.selectById(house.getAgentId());
        List<HouseSell> sameCommunity = houseSellMapper.selectList(new QueryWrapper<HouseSell>()
                .eq("community_id", house.getCommunityId())
                .eq("status", 1)
                .ne("id", id)
                .orderByDesc("id")
                .last("LIMIT 5"));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("house", house);
        result.put("community", community);
        result.put("images", images);
        result.put("priceLogs", priceLogs);
        result.put("agent", agent);
        result.put("sameCommunity", assembler.toSellItems(sameCommunity));
        return result;
    }

    /** 出租详情聚合（结构同出售） */
    public Map<String, Object> rentDetail(Long id) {
        HouseRent house = houseRentMapper.selectById(id);
        if (house == null) {
            throw new BizException("房源不存在");
        }
        Community community = communityMapper.selectById(house.getCommunityId());
        List<HouseImage> images = houseImageMapper.selectList(new QueryWrapper<HouseImage>()
                .eq("house_type", 2).eq("house_id", id)
                .orderByAsc("sort").orderByAsc("id"));
        List<HousePriceLog> priceLogs = housePriceLogMapper.selectList(new QueryWrapper<HousePriceLog>()
                .eq("house_type", 2).eq("house_id", id)
                .orderByDesc("create_time").orderByDesc("id"));
        Agent agent = house.getAgentId() == null ? null : agentMapper.selectById(house.getAgentId());
        List<HouseRent> sameCommunity = houseRentMapper.selectList(new QueryWrapper<HouseRent>()
                .eq("community_id", house.getCommunityId())
                .eq("status", 1)
                .ne("id", id)
                .orderByDesc("id")
                .last("LIMIT 5"));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("house", house);
        result.put("community", community);
        result.put("images", images);
        result.put("priceLogs", priceLogs);
        result.put("agent", agent);
        result.put("sameCommunity", assembler.toRentItems(sameCommunity));
        return result;
    }

    /** 地图找房点位：按商圈 GROUP BY 聚合 {bizcircleId, name, lng, lat, count, avgPrice} */
    public List<MapPointVO> mapPoints(String type, Long bizcircleId) {
        if ("rent".equalsIgnoreCase(type)) {
            return houseRentMapper.selectMapPoints(bizcircleId);
        }
        return houseSellMapper.selectMapPoints(bizcircleId);
    }
}
