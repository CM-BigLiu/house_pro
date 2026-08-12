package com.housepro.server.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.housepro.server.common.BizException;
import com.housepro.server.common.PageResult;
import com.housepro.server.dto.req.CommunityReq;
import com.housepro.server.entity.Bizcircle;
import com.housepro.server.entity.Building;
import com.housepro.server.entity.City;
import com.housepro.server.entity.Community;
import com.housepro.server.entity.District;
import com.housepro.server.entity.HouseRent;
import com.housepro.server.entity.HouseSell;
import com.housepro.server.entity.Unit;
import com.housepro.server.mapper.BizcircleMapper;
import com.housepro.server.mapper.BuildingMapper;
import com.housepro.server.mapper.CityMapper;
import com.housepro.server.mapper.CommunityMapper;
import com.housepro.server.mapper.DistrictMapper;
import com.housepro.server.mapper.HouseRentMapper;
import com.housepro.server.mapper.HouseSellMapper;
import com.housepro.server.mapper.UnitMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 楼盘字典：城市→区域→商圈树、小区列表/详情、楼栋户室树。
 */
@Service
@RequiredArgsConstructor
public class DictService {

    private final CityMapper cityMapper;
    private final DistrictMapper districtMapper;
    private final BizcircleMapper bizcircleMapper;
    private final CommunityMapper communityMapper;
    private final BuildingMapper buildingMapper;
    private final UnitMapper unitMapper;
    private final HouseSellMapper houseSellMapper;
    private final HouseRentMapper houseRentMapper;

    /** 城市→区域→商圈树（/api/dict/cities） */
    public List<Map<String, Object>> cityTree() {
        List<City> cities = cityMapper.selectList(
                new QueryWrapper<City>().eq("status", 1).orderByAsc("id"));
        List<District> districts = districtMapper.selectList(new QueryWrapper<District>().orderByAsc("id"));
        List<Bizcircle> bizcircles = bizcircleMapper.selectList(new QueryWrapper<Bizcircle>().orderByAsc("id"));
        Map<Long, List<District>> districtByCity = districts.stream()
                .collect(Collectors.groupingBy(District::getCityId));
        Map<Long, List<Bizcircle>> bizcircleByDistrict = bizcircles.stream()
                .collect(Collectors.groupingBy(Bizcircle::getDistrictId));

        List<Map<String, Object>> tree = new ArrayList<>();
        for (City city : cities) {
            Map<String, Object> cityNode = new LinkedHashMap<>();
            cityNode.put("id", city.getId());
            cityNode.put("name", city.getName());
            List<Map<String, Object>> districtNodes = new ArrayList<>();
            for (District d : districtByCity.getOrDefault(city.getId(), List.of())) {
                Map<String, Object> districtNode = new LinkedHashMap<>();
                districtNode.put("id", d.getId());
                districtNode.put("name", d.getName());
                List<Map<String, Object>> bizcircleNodes = new ArrayList<>();
                for (Bizcircle b : bizcircleByDistrict.getOrDefault(d.getId(), List.of())) {
                    Map<String, Object> bizcircleNode = new LinkedHashMap<>();
                    bizcircleNode.put("id", b.getId());
                    bizcircleNode.put("name", b.getName());
                    bizcircleNodes.add(bizcircleNode);
                }
                districtNode.put("bizcircles", bizcircleNodes);
                districtNodes.add(districtNode);
            }
            cityNode.put("districts", districtNodes);
            tree.add(cityNode);
        }
        return tree;
    }

    /** 小区分页列表（bizcircleId 可选、name 关键词模糊） */
    public PageResult<Community> communityPage(Long bizcircleId, String keyword, int page, int size) {
        QueryWrapper<Community> qw = new QueryWrapper<>();
        if (bizcircleId != null) {
            qw.eq("bizcircle_id", bizcircleId);
        }
        if (StringUtils.hasText(keyword)) {
            qw.like("name", keyword);
        }
        qw.orderByAsc("id");
        Page<Community> p = communityMapper.selectPage(new Page<>(page, size), qw);
        return PageResult.of(p.getTotal(), p.getRecords());
    }

    /** 小区详情 + 在售/在租数量 */
    public Map<String, Object> communityDetail(Long id) {
        Community community = communityMapper.selectById(id);
        if (community == null) {
            throw new BizException("小区不存在");
        }
        Long sellCount = houseSellMapper.selectCount(new QueryWrapper<HouseSell>()
                .eq("community_id", id).eq("status", 1));
        Long rentCount = houseRentMapper.selectCount(new QueryWrapper<HouseRent>()
                .eq("community_id", id).eq("status", 1));
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", community.getId());
        result.put("bizcircleId", community.getBizcircleId());
        result.put("name", community.getName());
        result.put("address", community.getAddress());
        result.put("buildYear", community.getBuildYear());
        result.put("avgPrice", community.getAvgPrice());
        result.put("lng", community.getLng());
        result.put("lat", community.getLat());
        result.put("createTime", community.getCreateTime());
        result.put("updateTime", community.getUpdateTime());
        result.put("sellCount", sellCount);
        result.put("rentCount", rentCount);
        return result;
    }

    /** 小区楼栋户室树（管理端录入房源用） */
    public Map<String, Object> unitsTree(Long communityId) {
        Community community = communityMapper.selectById(communityId);
        if (community == null) {
            throw new BizException("小区不存在");
        }
        List<Building> buildings = buildingMapper.selectList(
                new QueryWrapper<Building>().eq("community_id", communityId).orderByAsc("id"));
        List<Unit> units = buildings.isEmpty() ? List.of()
                : unitMapper.selectList(new QueryWrapper<Unit>()
                .in("building_id", buildings.stream().map(Building::getId).collect(Collectors.toList()))
                .orderByAsc("id"));
        Map<Long, List<Unit>> unitByBuilding = units.stream()
                .collect(Collectors.groupingBy(Unit::getBuildingId));

        Map<String, Object> root = new LinkedHashMap<>();
        root.put("id", community.getId());
        root.put("name", community.getName());
        List<Map<String, Object>> buildingNodes = new ArrayList<>();
        for (Building b : buildings) {
            Map<String, Object> buildingNode = new LinkedHashMap<>();
            buildingNode.put("id", b.getId());
            buildingNode.put("buildingNo", b.getBuildingNo());
            buildingNode.put("totalFloor", b.getTotalFloor());
            List<Map<String, Object>> unitNodes = new ArrayList<>();
            for (Unit u : unitByBuilding.getOrDefault(b.getId(), List.of())) {
                Map<String, Object> unitNode = new LinkedHashMap<>();
                unitNode.put("id", u.getId());
                unitNode.put("unit", u.getUnit());
                unitNode.put("unitNo", u.getUnitNo());
                unitNode.put("area", u.getArea());
                unitNode.put("layout", u.getLayout());
                unitNodes.add(unitNode);
            }
            buildingNode.put("units", unitNodes);
            buildingNodes.add(buildingNode);
        }
        root.put("buildings", buildingNodes);
        return root;
    }

    /** 管理端新增小区 */
    public Community addCommunity(CommunityReq req) {
        if (req == null || req.getBizcircleId() == null || !StringUtils.hasText(req.getName())) {
            throw new BizException("商圈和小区名称不能为空");
        }
        if (bizcircleMapper.selectById(req.getBizcircleId()) == null) {
            throw new BizException("商圈不存在");
        }
        Community community = new Community();
        community.setBizcircleId(req.getBizcircleId());
        community.setName(req.getName());
        community.setAddress(req.getAddress());
        community.setBuildYear(req.getBuildYear());
        community.setAvgPrice(req.getAvgPrice());
        community.setLng(req.getLng());
        community.setLat(req.getLat());
        communityMapper.insert(community);
        return community;
    }
    /** 修改小区 */
    public void updateCommunity(Long id, CommunityReq req) {
        Community community = communityMapper.selectById(id);
        if (community == null) {
            throw new BizException("小区不存在");
        }
        if (req == null || req.getBizcircleId() == null || !StringUtils.hasText(req.getName())) {
            throw new BizException("商圈和小区名称不能为空");
        }
        if (bizcircleMapper.selectById(req.getBizcircleId()) == null) {
            throw new BizException("商圈不存在");
        }
        community.setBizcircleId(req.getBizcircleId());
        community.setName(req.getName());
        community.setAddress(req.getAddress());
        community.setBuildYear(req.getBuildYear());
        community.setAvgPrice(req.getAvgPrice());
        community.setLng(req.getLng());
        community.setLat(req.getLat());
        communityMapper.updateById(community);
    }

    /** 删除小区（同时删除楼栋、户室） */
    public void deleteCommunity(Long id) {
        Community community = communityMapper.selectById(id);
        if (community == null) {
            throw new BizException("小区不存在");
        }
        List<Building> buildings = buildingMapper.selectList(
                new QueryWrapper<Building>().eq("community_id", id));
        if (!buildings.isEmpty()) {
            List<Long> buildingIds = buildings.stream().map(Building::getId).collect(Collectors.toList());
            unitMapper.delete(new QueryWrapper<Unit>().in("building_id", buildingIds));
            buildingMapper.delete(new QueryWrapper<Building>().eq("community_id", id));
        }
        communityMapper.deleteById(id);
    }

    /** 楼栋列表 */
    public List<Building> buildingList(Long communityId) {
        return buildingMapper.selectList(
                new QueryWrapper<Building>().eq("community_id", communityId).orderByAsc("id"));
    }

    /** 新增楼栋 */
    public Building addBuilding(Long communityId, String buildingNo, Integer totalFloor) {
        if (communityMapper.selectById(communityId) == null) {
            throw new BizException("小区不存在");
        }
        if (!StringUtils.hasText(buildingNo)) {
            throw new BizException("楼栋号不能为空");
        }
        Building building = new Building();
        building.setCommunityId(communityId);
        building.setBuildingNo(buildingNo);
        building.setTotalFloor(totalFloor);
        buildingMapper.insert(building);
        return building;
    }

    /** 修改楼栋 */
    public void updateBuilding(Long id, String buildingNo, Integer totalFloor) {
        Building building = buildingMapper.selectById(id);
        if (building == null) {
            throw new BizException("楼栋不存在");
        }
        if (!StringUtils.hasText(buildingNo)) {
            throw new BizException("楼栋号不能为空");
        }
        building.setBuildingNo(buildingNo);
        building.setTotalFloor(totalFloor);
        buildingMapper.updateById(building);
    }

    /** 删除楼栋（同时删除户室） */
    public void deleteBuilding(Long id) {
        if (buildingMapper.selectById(id) == null) {
            throw new BizException("楼栋不存在");
        }
        unitMapper.delete(new QueryWrapper<Unit>().eq("building_id", id));
        buildingMapper.deleteById(id);
    }

    /** 户室列表 */
    public List<Unit> unitList(Long buildingId) {
        return unitMapper.selectList(
                new QueryWrapper<Unit>().eq("building_id", buildingId).orderByAsc("id"));
    }

    /** 新增户室 */
    public Unit addUnit(Long buildingId, String unit, String unitNo, BigDecimal area, String layout) {
        if (buildingMapper.selectById(buildingId) == null) {
            throw new BizException("楼栋不存在");
        }
        if (!StringUtils.hasText(unitNo)) {
            throw new BizException("户室号不能为空");
        }
        Unit unitEntity = new Unit();
        unitEntity.setBuildingId(buildingId);
        unitEntity.setUnit(unit);
        unitEntity.setUnitNo(unitNo);
        unitEntity.setArea(area);
        unitEntity.setLayout(layout);
        unitMapper.insert(unitEntity);
        return unitEntity;
    }

    /** 修改户室 */
    public void updateUnit(Long id, String unit, String unitNo, BigDecimal area, String layout) {
        Unit unitEntity = unitMapper.selectById(id);
        if (unitEntity == null) {
            throw new BizException("户室不存在");
        }
        if (!StringUtils.hasText(unitNo)) {
            throw new BizException("户室号不能为空");
        }
        unitEntity.setUnit(unit);
        unitEntity.setUnitNo(unitNo);
        unitEntity.setArea(area);
        unitEntity.setLayout(layout);
        unitMapper.updateById(unitEntity);
    }

    /** 删除户室 */
    public void deleteUnit(Long id) {
        if (unitMapper.selectById(id) == null) {
            throw new BizException("户室不存在");
        }
        unitMapper.deleteById(id);
    }
}
