package com.housepro.server.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.housepro.server.common.AdminSession;
import com.housepro.server.common.BizException;
import com.housepro.server.common.PageResult;
import com.housepro.server.dto.req.HouseImageReq;
import com.housepro.server.dto.req.HouseRentReq;
import com.housepro.server.dto.req.HouseSellReq;
import com.housepro.server.dto.vo.RentListItemVO;
import com.housepro.server.dto.vo.SellListItemVO;
import com.housepro.server.entity.Community;
import com.housepro.server.entity.HouseImage;
import com.housepro.server.entity.HousePriceLog;
import com.housepro.server.entity.HouseRent;
import com.housepro.server.entity.HouseSell;
import com.housepro.server.entity.HouseStatusLog;
import com.housepro.server.entity.Unit;
import com.housepro.server.mapper.CommunityMapper;
import com.housepro.server.mapper.HouseImageMapper;
import com.housepro.server.mapper.HousePriceLogMapper;
import com.housepro.server.mapper.HouseRentMapper;
import com.housepro.server.mapper.HouseSellMapper;
import com.housepro.server.mapper.HouseStatusLogMapper;
import com.housepro.server.mapper.UnitMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 管理端房源维护：出售/出租的增删改、上下架（写 house_status_log）、调价（写 house_price_log）。
 * 通用修改接口不允许改价格与状态，必须走专用接口保证留痕。
 * V2.2：增加业务员数据隔离、管理员/店长资源池、房源下拉选项。
 */
@Service
@RequiredArgsConstructor
public class AdminHouseService {

    private final HouseSellMapper houseSellMapper;
    private final HouseRentMapper houseRentMapper;
    private final HouseImageMapper houseImageMapper;
    private final HousePriceLogMapper housePriceLogMapper;
    private final HouseStatusLogMapper houseStatusLogMapper;
    private final CommunityMapper communityMapper;
    private final UnitMapper unitMapper;
    private final HouseAssembler assembler;
    private final HouseQueryService houseQueryService;

    // ---------------- 详情聚合（管理端视图：含状态流水） ----------------

    public Map<String, Object> sellDetail(Long id, AdminSession session) {
        requireSell(id, session);
        Map<String, Object> result = new LinkedHashMap<>(houseQueryService.sellDetail(id));
        result.put("statusLogs", houseStatusLogMapper.selectList(new QueryWrapper<HouseStatusLog>()
                .eq("house_type", 1).eq("house_id", id)
                .orderByDesc("create_time").orderByDesc("id")));
        return result;
    }

    public Map<String, Object> rentDetail(Long id, AdminSession session) {
        requireRent(id, session);
        Map<String, Object> result = new LinkedHashMap<>(houseQueryService.rentDetail(id));
        result.put("statusLogs", houseStatusLogMapper.selectList(new QueryWrapper<HouseStatusLog>()
                .eq("house_type", 2).eq("house_id", id)
                .orderByDesc("create_time").orderByDesc("id")));
        return result;
    }

    // ---------------- 出售 ----------------

    public PageResult<SellListItemVO> sellPage(Integer status, String keyword, int page, int size, AdminSession session) {
        QueryWrapper<HouseSell> qw = new QueryWrapper<>();
        if (status != null) {
            qw.eq("status", status);
        }
        assembler.applyKeyword(qw, keyword);
        applyAgentScope(qw, session);
        qw.orderByDesc("id");
        Page<HouseSell> p = houseSellMapper.selectPage(new Page<>(page, size), qw);
        return PageResult.of(p.getTotal(), assembler.toSellItems(p.getRecords()));
    }

    public HouseSell createSell(HouseSellReq req, AdminSession session) {
        validateSellReq(req);
        HouseSell house = new HouseSell();
        house.setUnitId(req.getUnitId());
        house.setCommunityId(req.getCommunityId());
        house.setTitle(req.getTitle());
        house.setLayout(req.getLayout());
        house.setArea(req.getArea());
        house.setOrientation(req.getOrientation());
        house.setFloorInfo(req.getFloorInfo());
        house.setTotalPrice(req.getTotalPrice());
        house.setUnitPrice(req.getUnitPrice());
        house.setDecoration(req.getDecoration());
        house.setTags(req.getTags());
        house.setAgentId(resolveAgentId(req.getAgentId(), session));
        house.setStatus(req.getStatus() != null ? req.getStatus() : 1);
        if (house.getUnitPrice() == null && house.getTotalPrice() != null
                && house.getArea() != null && house.getArea().signum() > 0) {
            house.setUnitPrice(house.getTotalPrice().divide(house.getArea(), 2, RoundingMode.HALF_UP));
        }
        houseSellMapper.insert(house);
        saveHouseImages(1, house.getId(), req.getImages());
        return house;
    }

    public void updateSell(Long id, HouseSellReq req, AdminSession session) {
        requireSell(id, session);
        HouseSell update = new HouseSell();
        update.setId(id);
        boolean any = false;
        if (req.getUnitId() != null) {
            checkUnit(req.getUnitId());
            update.setUnitId(req.getUnitId());
            any = true;
        }
        if (req.getCommunityId() != null) {
            checkCommunity(req.getCommunityId());
            update.setCommunityId(req.getCommunityId());
            any = true;
        }
        if (StringUtils.hasText(req.getTitle())) {
            update.setTitle(req.getTitle());
            any = true;
        }
        if (StringUtils.hasText(req.getLayout())) {
            update.setLayout(req.getLayout());
            any = true;
        }
        if (req.getArea() != null) {
            update.setArea(req.getArea());
            any = true;
        }
        if (StringUtils.hasText(req.getOrientation())) {
            update.setOrientation(req.getOrientation());
            any = true;
        }
        if (StringUtils.hasText(req.getFloorInfo())) {
            update.setFloorInfo(req.getFloorInfo());
            any = true;
        }
        if (StringUtils.hasText(req.getDecoration())) {
            update.setDecoration(req.getDecoration());
            any = true;
        }
        if (req.getTags() != null) {
            update.setTags(req.getTags());
            any = true;
        }
        if (req.getImages() != null) {
            saveHouseImages(1, id, req.getImages());
            any = true;
        }
        if (req.getAgentId() != null) {
            if (!session.isAdmin() && !session.isManager()) {
                throw new BizException(403, "无权限修改归属经纪人");
            }
            update.setAgentId(req.getAgentId());
            any = true;
        }
        if (!any) {
            throw new BizException("无待更新字段（价格/状态请走专用接口）");
        }
        houseSellMapper.updateById(update);
    }

    public void deleteSell(Long id, AdminSession session) {
        requireSell(id, session);
        houseSellMapper.deleteById(id);
        houseImageMapper.delete(new QueryWrapper<HouseImage>()
                .eq("house_type", 1).eq("house_id", id));
    }

    public void updateSellStatus(Long id, Integer status, AdminSession op) {
        checkStatus(status);
        HouseSell exist = requireSell(id, op);
        if (Objects.equals(exist.getStatus(), status)) {
            return;
        }
        HouseSell update = new HouseSell();
        update.setId(id);
        update.setStatus(status);
        houseSellMapper.updateById(update);

        HouseStatusLog log = new HouseStatusLog();
        log.setHouseType(1);
        log.setHouseId(id);
        log.setChangeType(statusChangeType(status));
        log.setFromStatus(exist.getStatus());
        log.setToStatus(status);
        log.setOperator(op.getUsername());
        houseStatusLogMapper.insert(log);
    }

    public void updateSellPrice(Long id, BigDecimal newPrice, AdminSession op) {
        checkPrice(newPrice);
        HouseSell exist = requireSell(id, op);
        if (exist.getTotalPrice() != null && exist.getTotalPrice().compareTo(newPrice) == 0) {
            return;
        }
        HouseSell update = new HouseSell();
        update.setId(id);
        update.setTotalPrice(newPrice);
        if (exist.getArea() != null && exist.getArea().signum() > 0) {
            update.setUnitPrice(newPrice.divide(exist.getArea(), 2, RoundingMode.HALF_UP));
        }
        houseSellMapper.updateById(update);

        HousePriceLog log = new HousePriceLog();
        log.setHouseType(1);
        log.setHouseId(id);
        log.setOldPrice(exist.getTotalPrice());
        log.setNewPrice(newPrice);
        log.setCreatedBy(op.getUsername());
        housePriceLogMapper.insert(log);
    }

    // ---------------- 出租 ----------------

    public PageResult<RentListItemVO> rentPage(Integer status, String keyword, int page, int size, AdminSession session) {
        QueryWrapper<HouseRent> qw = new QueryWrapper<>();
        if (status != null) {
            qw.eq("status", status);
        }
        assembler.applyKeyword(qw, keyword);
        applyAgentScope(qw, session);
        qw.orderByDesc("id");
        Page<HouseRent> p = houseRentMapper.selectPage(new Page<>(page, size), qw);
        return PageResult.of(p.getTotal(), assembler.toRentItems(p.getRecords()));
    }

    public HouseRent createRent(HouseRentReq req, AdminSession session) {
        validateRentReq(req);
        HouseRent house = new HouseRent();
        house.setUnitId(req.getUnitId());
        house.setCommunityId(req.getCommunityId());
        house.setTitle(req.getTitle());
        house.setLayout(req.getLayout());
        house.setArea(req.getArea());
        house.setOrientation(req.getOrientation());
        house.setFloorInfo(req.getFloorInfo());
        house.setRentPrice(req.getRentPrice());
        house.setDeposit(req.getDeposit());
        house.setRentType(req.getRentType());
        house.setTags(req.getTags());
        house.setRooms(normalizeRooms(req.getRooms()));
        house.setAgentId(resolveAgentId(req.getAgentId(), session));
        house.setStatus(req.getStatus() != null ? req.getStatus() : 1);
        houseRentMapper.insert(house);
        saveHouseImages(2, house.getId(), req.getImages());
        return house;
    }

    public void updateRent(Long id, HouseRentReq req, AdminSession session) {
        requireRent(id, session);
        HouseRent update = new HouseRent();
        update.setId(id);
        boolean any = false;
        if (req.getUnitId() != null) {
            checkUnit(req.getUnitId());
            update.setUnitId(req.getUnitId());
            any = true;
        }
        if (req.getCommunityId() != null) {
            checkCommunity(req.getCommunityId());
            update.setCommunityId(req.getCommunityId());
            any = true;
        }
        if (StringUtils.hasText(req.getTitle())) {
            update.setTitle(req.getTitle());
            any = true;
        }
        if (StringUtils.hasText(req.getLayout())) {
            update.setLayout(req.getLayout());
            any = true;
        }
        if (req.getArea() != null) {
            update.setArea(req.getArea());
            any = true;
        }
        if (StringUtils.hasText(req.getOrientation())) {
            update.setOrientation(req.getOrientation());
            any = true;
        }
        if (StringUtils.hasText(req.getFloorInfo())) {
            update.setFloorInfo(req.getFloorInfo());
            any = true;
        }
        if (StringUtils.hasText(req.getDeposit())) {
            update.setDeposit(req.getDeposit());
            any = true;
        }
        if (req.getRentType() != null) {
            update.setRentType(req.getRentType());
            any = true;
        }
        if (req.getTags() != null) {
            update.setTags(req.getTags());
            any = true;
        }
        if (req.getRooms() != null) {
            update.setRooms(normalizeRooms(req.getRooms()));
            any = true;
        }
        if (req.getImages() != null) {
            saveHouseImages(2, id, req.getImages());
            any = true;
        }
        if (req.getAgentId() != null) {
            if (!session.isAdmin() && !session.isManager()) {
                throw new BizException(403, "无权限修改归属经纪人");
            }
            update.setAgentId(req.getAgentId());
            any = true;
        }
        if (!any) {
            throw new BizException("无待更新字段（租金/状态请走专用接口）");
        }
        houseRentMapper.updateById(update);
    }

    public void deleteRent(Long id, AdminSession session) {
        requireRent(id, session);
        houseRentMapper.deleteById(id);
        houseImageMapper.delete(new QueryWrapper<HouseImage>()
                .eq("house_type", 2).eq("house_id", id));
    }

    public void updateRentStatus(Long id, Integer status, AdminSession op) {
        checkStatus(status);
        HouseRent exist = requireRent(id, op);
        if (Objects.equals(exist.getStatus(), status)) {
            return;
        }
        HouseRent update = new HouseRent();
        update.setId(id);
        update.setStatus(status);
        houseRentMapper.updateById(update);

        HouseStatusLog log = new HouseStatusLog();
        log.setHouseType(2);
        log.setHouseId(id);
        log.setChangeType(statusChangeType(status));
        log.setFromStatus(exist.getStatus());
        log.setToStatus(status);
        log.setOperator(op.getUsername());
        houseStatusLogMapper.insert(log);
    }

    public void updateRentPrice(Long id, BigDecimal newPrice, AdminSession op) {
        checkPrice(newPrice);
        HouseRent exist = requireRent(id, op);
        if (exist.getRentPrice() != null && exist.getRentPrice().compareTo(newPrice) == 0) {
            return;
        }
        HouseRent update = new HouseRent();
        update.setId(id);
        update.setRentPrice(newPrice);
        houseRentMapper.updateById(update);

        HousePriceLog log = new HousePriceLog();
        log.setHouseType(2);
        log.setHouseId(id);
        log.setOldPrice(exist.getRentPrice());
        log.setNewPrice(newPrice);
        log.setCreatedBy(op.getUsername());
        housePriceLogMapper.insert(log);
    }

    // ---------------- 资源池（管理员/店长可见） ----------------

    public PageResult<SellListItemVO> sellPoolPage(Integer status, String keyword, int page, int size, AdminSession session) {
        if (!session.isManager()) {
            throw new BizException(403, "仅管理员/店长可查看资源池");
        }
        QueryWrapper<HouseSell> qw = new QueryWrapper<>();
        if (status != null) {
            qw.eq("status", status);
        }
        assembler.applyKeyword(qw, keyword);
        qw.orderByDesc("id");
        Page<HouseSell> p = houseSellMapper.selectPage(new Page<>(page, size), qw);
        return PageResult.of(p.getTotal(), assembler.toSellItems(p.getRecords()));
    }

    public PageResult<RentListItemVO> rentPoolPage(Integer status, String keyword, int page, int size, AdminSession session) {
        if (!session.isManager()) {
            throw new BizException(403, "仅管理员/店长可查看资源池");
        }
        QueryWrapper<HouseRent> qw = new QueryWrapper<>();
        if (status != null) {
            qw.eq("status", status);
        }
        assembler.applyKeyword(qw, keyword);
        qw.orderByDesc("id");
        Page<HouseRent> p = houseRentMapper.selectPage(new Page<>(page, size), qw);
        return PageResult.of(p.getTotal(), assembler.toRentItems(p.getRecords()));
    }

    // ---------------- 房源下拉选项（实勘/钥匙等使用） ----------------

    public List<Map<String, Object>> sellOptions(AdminSession session) {
        QueryWrapper<HouseSell> qw = new QueryWrapper<>();
        qw.orderByDesc("id");
        applyAgentScope(qw, session);
        List<HouseSell> list = houseSellMapper.selectList(qw);
        return toHouseOptions(list.stream().map(h -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", h.getId());
            m.put("title", h.getTitle());
            m.put("communityId", h.getCommunityId());
            return m;
        }).collect(Collectors.toList()), 1);
    }

    public List<Map<String, Object>> rentOptions(AdminSession session) {
        QueryWrapper<HouseRent> qw = new QueryWrapper<>();
        qw.orderByDesc("id");
        applyAgentScope(qw, session);
        List<HouseRent> list = houseRentMapper.selectList(qw);
        return toHouseOptions(list.stream().map(h -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", h.getId());
            m.put("title", h.getTitle());
            m.put("communityId", h.getCommunityId());
            return m;
        }).collect(Collectors.toList()), 2);
    }

    private List<Map<String, Object>> toHouseOptions(List<Map<String, Object>> list, int houseType) {
        Map<Long, String> titleMap = list.stream()
                .collect(Collectors.toMap(m -> (Long) m.get("id"), m -> (String) m.get("title"), (a, b) -> a));
        Map<Long, Community> communityMap = assembler.communityMap(
                list.stream().map(m -> (Long) m.get("communityId")).filter(Objects::nonNull).collect(Collectors.toSet()));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> m : list) {
            Long id = (Long) m.get("id");
            Long communityId = (Long) m.get("communityId");
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", id);
            item.put("title", titleMap.get(id));
            Community c = communityMap.get(communityId);
            item.put("communityName", c == null ? null : c.getName());
            result.add(item);
        }
        return result;
    }

    // ---------------- 公共校验与权限 ----------------

    private String statusChangeType(Integer status) {
        return switch (status) {
            case 1 -> "online";
            case 2 -> "deposit";
            case 3 -> "sold";
            default -> "offline";
        };
    }

    private void applyAgentScope(QueryWrapper<?> qw, AdminSession session) {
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

    private void validateSellReq(HouseSellReq req) {
        if (req == null || req.getCommunityId() == null || !StringUtils.hasText(req.getTitle())) {
            throw new BizException("小区和标题不能为空");
        }
        checkCommunity(req.getCommunityId());
        if (req.getUnitId() != null) {
            checkUnit(req.getUnitId());
        }
        if (req.getTotalPrice() != null && req.getTotalPrice().signum() <= 0) {
            throw new BizException("总价不合法");
        }
    }

    private void validateRentReq(HouseRentReq req) {
        if (req == null || req.getCommunityId() == null || !StringUtils.hasText(req.getTitle())) {
            throw new BizException("小区和标题不能为空");
        }
        checkCommunity(req.getCommunityId());
        if (req.getUnitId() != null) {
            checkUnit(req.getUnitId());
        }
        if (req.getRentPrice() != null && req.getRentPrice().signum() <= 0) {
            throw new BizException("租金不合法");
        }
        if (req.getRentType() != null && req.getRentType() != 1 && req.getRentType() != 2) {
            throw new BizException("rentType 只能为 1（整租）或 2（合租）");
        }
    }

    private void checkCommunity(Long communityId) {
        if (communityMapper.selectById(communityId) == null) {
            throw new BizException("小区不存在");
        }
    }

    private void checkUnit(Long unitId) {
        Unit unit = unitMapper.selectById(unitId);
        if (unit == null) {
            throw new BizException("户室不存在");
        }
    }

    private void checkStatus(Integer status) {
        if (status == null || status < 0 || status > 3) {
            throw new BizException("status 只能为 0（下架）、1（在售/在租）、2（已交定金）、3（已出售/已出租）");
        }
    }

    private void checkPrice(BigDecimal price) {
        if (price == null || price.signum() <= 0) {
            throw new BizException("价格不合法");
        }
    }

    private HouseSell requireSell(Long id, AdminSession session) {
        HouseSell house = houseSellMapper.selectById(id);
        if (house == null) {
            throw new BizException("房源不存在");
        }
        checkHouseOwner(house.getAgentId(), session);
        return house;
    }

    private HouseRent requireRent(Long id, AdminSession session) {
        HouseRent house = houseRentMapper.selectById(id);
        if (house == null) {
            throw new BizException("房源不存在");
        }
        checkHouseOwner(house.getAgentId(), session);
        return house;
    }

    private void checkHouseOwner(Long agentId, AdminSession session) {
        if (session == null || session.isAdmin() || session.isManager()) {
            return;
        }
        if (!Objects.equals(agentId, session.getAgentId())) {
            throw new BizException(403, "只能操作自己名下的房源");
        }
    }

    private String normalizeRooms(String rooms) {
        if (!StringUtils.hasText(rooms)) {
            return null;
        }
        return rooms.trim();
    }

    private void saveHouseImages(int houseType, Long houseId, List<HouseImageReq> images) {
        houseImageMapper.delete(new QueryWrapper<HouseImage>()
                .eq("house_type", houseType).eq("house_id", houseId));
        if (images == null || images.isEmpty()) {
            return;
        }
        int idx = 0;
        for (HouseImageReq img : images) {
            if (!StringUtils.hasText(img.getUrl())) {
                continue;
            }
            HouseImage record = new HouseImage();
            record.setHouseType(houseType);
            record.setHouseId(houseId);
            record.setUrl(img.getUrl());
            record.setImgType(img.getImgType() != null ? img.getImgType() : 1);
            record.setSort(img.getSort() != null ? img.getSort() : idx++);
            houseImageMapper.insert(record);
        }
    }
}
