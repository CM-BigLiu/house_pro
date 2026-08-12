package com.housepro.server.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.housepro.server.common.BizException;
import com.housepro.server.common.PageResult;
import com.housepro.server.dto.req.EntrustReq;
import com.housepro.server.dto.vo.EntrustVO;
import com.housepro.server.entity.Entrust;
import com.housepro.server.entity.User;
import com.housepro.server.mapper.EntrustMapper;
import com.housepro.server.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 业主委托：C 端提交；管理端列表与跟进状态流转（0 待跟进 1 跟进中 2 已完成）。
 */
@Service
@RequiredArgsConstructor
public class EntrustService {

    private final EntrustMapper entrustMapper;
    private final UserMapper userMapper;

    /** C 端提交委托 */
    public void create(Long userId, EntrustReq req) {
        if (req == null || req.getEntrustType() == null
                || (req.getEntrustType() != 1 && req.getEntrustType() != 2)) {
            throw new BizException("entrustType 只能为 1（卖房）或 2（出租）");
        }
        if (!StringUtils.hasText(req.getCommunityName()) || !StringUtils.hasText(req.getContactPhone())) {
            throw new BizException("小区名称和联系电话不能为空");
        }
        Entrust entrust = new Entrust();
        entrust.setUserId(userId);
        entrust.setEntrustType(req.getEntrustType());
        entrust.setCommunityName(req.getCommunityName());
        entrust.setLayout(req.getLayout());
        entrust.setArea(req.getArea());
        entrust.setExpectPrice(req.getExpectPrice());
        entrust.setContactPhone(req.getContactPhone());
        entrust.setStatus(0);
        entrustMapper.insert(entrust);
    }

    /** 管理端委托单列表（status 可选过滤，含委托人信息） */
    public PageResult<EntrustVO> adminPage(Integer status, int page, int size) {
        QueryWrapper<Entrust> qw = new QueryWrapper<>();
        if (status != null) {
            qw.eq("status", status);
        }
        qw.orderByDesc("id");
        Page<Entrust> p = entrustMapper.selectPage(new Page<>(page, size), qw);

        List<Entrust> records = p.getRecords();
        Map<Long, User> userMap = records.isEmpty() ? Map.of()
                : userMapper.selectBatchIds(records.stream().map(Entrust::getUserId)
                        .collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(User::getId, u -> u));
        List<EntrustVO> list = new ArrayList<>();
        for (Entrust e : records) {
            EntrustVO vo = new EntrustVO();
            vo.setId(e.getId());
            vo.setUserId(e.getUserId());
            vo.setEntrustType(e.getEntrustType());
            vo.setCommunityName(e.getCommunityName());
            vo.setLayout(e.getLayout());
            vo.setArea(e.getArea());
            vo.setExpectPrice(e.getExpectPrice());
            vo.setContactPhone(e.getContactPhone());
            vo.setStatus(e.getStatus());
            vo.setCreateTime(e.getCreateTime());
            User user = userMap.get(e.getUserId());
            if (user != null) {
                vo.setUserPhone(user.getPhone());
                vo.setUserNickname(user.getNickname());
            }
            list.add(vo);
        }
        return PageResult.of(p.getTotal(), list);
    }

    /** 管理端更新跟进状态 {status: 0/1/2} */
    public void follow(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1 && status != 2)) {
            throw new BizException("status 只能为 0（待跟进）、1（跟进中）或 2（已完成）");
        }
        if (entrustMapper.selectById(id) == null) {
            throw new BizException("委托单不存在");
        }
        Entrust update = new Entrust();
        update.setId(id);
        update.setStatus(status);
        entrustMapper.updateById(update);
    }
}
