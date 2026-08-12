package com.housepro.server.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.housepro.server.common.BizException;
import com.housepro.server.common.PageResult;
import com.housepro.server.dto.req.ReviewReq;
import com.housepro.server.dto.vo.ReviewVO;
import com.housepro.server.entity.Agent;
import com.housepro.server.entity.HouseRent;
import com.housepro.server.entity.HouseSell;
import com.housepro.server.entity.Review;
import com.housepro.server.entity.User;
import com.housepro.server.mapper.AgentMapper;
import com.housepro.server.mapper.HouseRentMapper;
import com.housepro.server.mapper.HouseSellMapper;
import com.housepro.server.mapper.ReviewMapper;
import com.housepro.server.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 评价：C 端提交（1 经纪人 2 房源）；管理端列表。
 */
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewMapper reviewMapper;
    private final AgentMapper agentMapper;
    private final HouseSellMapper houseSellMapper;
    private final HouseRentMapper houseRentMapper;
    private final UserMapper userMapper;

    /** C 端提交评价 */
    public void create(Long userId, ReviewReq req) {
        if (req == null || req.getTargetType() == null
                || (req.getTargetType() != 1 && req.getTargetType() != 2) || req.getTargetId() == null) {
            throw new BizException("targetType 只能为 1（经纪人）或 2（房源），targetId 不能为空");
        }
        if (req.getStar() == null || req.getStar() < 1 || req.getStar() > 5) {
            throw new BizException("star 只能为 1-5");
        }
        if (req.getTargetType() == 1) {
            if (agentMapper.selectById(req.getTargetId()) == null) {
                throw new BizException("经纪人不存在");
            }
        } else {
            // 房源不区分出售/出租，两类各查一次
            if (houseSellMapper.selectById(req.getTargetId()) == null
                    && houseRentMapper.selectById(req.getTargetId()) == null) {
                throw new BizException("房源不存在");
            }
        }
        Review review = new Review();
        review.setTargetType(req.getTargetType());
        review.setTargetId(req.getTargetId());
        review.setUserId(userId);
        review.setStar(req.getStar());
        review.setContent(req.getContent());
        reviewMapper.insert(review);
    }

    /** 管理端评价列表（含用户昵称与对象名称） */
    public PageResult<ReviewVO> adminPage(int page, int size) {
        Page<Review> p = reviewMapper.selectPage(new Page<>(page, size),
                new QueryWrapper<Review>().orderByDesc("id"));
        List<Review> records = p.getRecords();
        List<ReviewVO> list = new ArrayList<>();
        if (records.isEmpty()) {
            return PageResult.of(p.getTotal(), list);
        }
        Map<Long, User> userMap = userMapper.selectBatchIds(
                        records.stream().map(Review::getUserId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(User::getId, u -> u));

        Set<Long> agentIds = records.stream().filter(r -> r.getTargetType() == 1)
                .map(Review::getTargetId).collect(Collectors.toSet());
        Map<Long, Agent> agentMap = agentIds.isEmpty() ? Map.of()
                : agentMapper.selectBatchIds(agentIds).stream()
                .collect(Collectors.toMap(Agent::getId, a -> a));

        Set<Long> houseIds = records.stream().filter(r -> r.getTargetType() == 2)
                .map(Review::getTargetId).collect(Collectors.toSet());
        Map<Long, String> houseTitles = houseIds.isEmpty() ? Map.of()
                : houseSellMapper.selectBatchIds(houseIds).stream()
                .collect(Collectors.toMap(HouseSell::getId, HouseSell::getTitle));
        if (!houseIds.isEmpty()) {
            Map<Long, String> rentTitles = houseRentMapper.selectBatchIds(houseIds).stream()
                    .collect(Collectors.toMap(HouseRent::getId, HouseRent::getTitle));
            Map<Long, String> merged = new java.util.HashMap<>(rentTitles);
            houseTitles.forEach(merged::putIfAbsent);
            houseTitles = merged;
        }

        for (Review r : records) {
            ReviewVO vo = new ReviewVO();
            vo.setId(r.getId());
            vo.setTargetType(r.getTargetType());
            vo.setTargetId(r.getTargetId());
            vo.setUserId(r.getUserId());
            vo.setStar(r.getStar());
            vo.setContent(r.getContent());
            vo.setCreateTime(r.getCreateTime());
            User user = userMap.get(r.getUserId());
            vo.setUserNickname(user == null ? null : user.getNickname());
            if (r.getTargetType() == 1) {
                Agent agent = agentMap.get(r.getTargetId());
                vo.setTargetName(agent == null ? null : agent.getName());
            } else {
                vo.setTargetName(houseTitles.get(r.getTargetId()));
            }
            list.add(vo);
        }
        return PageResult.of(p.getTotal(), list);
    }
}
