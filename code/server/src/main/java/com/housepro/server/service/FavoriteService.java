package com.housepro.server.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.housepro.server.common.BizException;
import com.housepro.server.dto.vo.FavoriteVO;
import com.housepro.server.entity.Community;
import com.housepro.server.entity.Favorite;
import com.housepro.server.entity.HouseRent;
import com.housepro.server.entity.HouseSell;
import com.housepro.server.mapper.FavoriteMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 收藏：POST /api/favorite/{houseType}/{houseId} 切换（已存在则删除，不存在则插入）。
 */
@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final HouseAssembler assembler;

    /** 收藏/取消收藏切换，返回 {favorited: true/false} */
    public Map<String, Object> toggle(Long userId, Integer houseType, Long houseId) {
        checkHouse(houseType, houseId);
        Favorite exist = favoriteMapper.selectOne(new QueryWrapper<Favorite>()
                .eq("user_id", userId)
                .eq("house_type", houseType)
                .eq("house_id", houseId));
        boolean favorited;
        if (exist != null) {
            favoriteMapper.deleteById(exist.getId());
            favorited = false;
        } else {
            Favorite favorite = new Favorite();
            favorite.setUserId(userId);
            favorite.setHouseType(houseType);
            favorite.setHouseId(houseId);
            favoriteMapper.insert(favorite);
            favorited = true;
        }
        return Map.of("favorited", favorited);
    }

    /** 我的收藏列表（含房源摘要与首图；房源已删除的记录跳过） */
    public List<FavoriteVO> my(Long userId) {
        List<Favorite> favorites = favoriteMapper.selectList(new QueryWrapper<Favorite>()
                .eq("user_id", userId).orderByDesc("id"));
        List<FavoriteVO> list = new ArrayList<>();
        if (favorites.isEmpty()) {
            return list;
        }
        Set<Long> sellIds = favorites.stream().filter(f -> f.getHouseType() == 1)
                .map(Favorite::getHouseId).collect(Collectors.toSet());
        Set<Long> rentIds = favorites.stream().filter(f -> f.getHouseType() == 2)
                .map(Favorite::getHouseId).collect(Collectors.toSet());
        Map<Long, HouseSell> sellMap = assembler.sellMap(sellIds);
        Map<Long, HouseRent> rentMap = assembler.rentMap(rentIds);
        Map<Long, String> sellCovers = assembler.coverMap(1, sellIds);
        Map<Long, String> rentCovers = assembler.coverMap(2, rentIds);

        Set<Long> communityIds = sellMap.values().stream().map(HouseSell::getCommunityId)
                .collect(Collectors.toSet());
        communityIds.addAll(rentMap.values().stream().map(HouseRent::getCommunityId)
                .collect(Collectors.toSet()));
        Map<Long, Community> communityMap = assembler.communityMap(communityIds);

        for (Favorite f : favorites) {
            FavoriteVO vo = new FavoriteVO();
            vo.setId(f.getId());
            vo.setHouseType(f.getHouseType());
            vo.setHouseId(f.getHouseId());
            vo.setCreateTime(f.getCreateTime());
            Long communityId;
            if (f.getHouseType() == 1) {
                HouseSell house = sellMap.get(f.getHouseId());
                if (house == null) {
                    continue; // 房源已删除
                }
                vo.setTitle(house.getTitle());
                vo.setLayout(house.getLayout());
                vo.setArea(house.getArea());
                vo.setPrice(house.getTotalPrice());
                vo.setCoverImage(sellCovers.get(f.getHouseId()));
                communityId = house.getCommunityId();
            } else {
                HouseRent house = rentMap.get(f.getHouseId());
                if (house == null) {
                    continue;
                }
                vo.setTitle(house.getTitle());
                vo.setLayout(house.getLayout());
                vo.setArea(house.getArea());
                vo.setPrice(house.getRentPrice());
                vo.setCoverImage(rentCovers.get(f.getHouseId()));
                communityId = house.getCommunityId();
            }
            Community community = communityMap.get(communityId);
            vo.setCommunityName(community == null ? null : community.getName());
            list.add(vo);
        }
        return list;
    }

    private void checkHouse(Integer houseType, Long houseId) {
        if (houseType == null || (houseType != 1 && houseType != 2) || houseId == null) {
            throw new BizException("houseType 只能为 1（出售）或 2（出租），houseId 不能为空");
        }
        boolean exists = houseType == 1
                ? !assembler.sellMap(List.of(houseId)).isEmpty()
                : !assembler.rentMap(List.of(houseId)).isEmpty();
        if (!exists) {
            throw new BizException("房源不存在");
        }
    }
}
