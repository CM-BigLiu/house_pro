package com.housepro.server.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.housepro.server.common.AdminSession;
import com.housepro.server.common.BizException;
import com.housepro.server.common.PageResult;
import com.housepro.server.dto.req.KeyReq;
import com.housepro.server.dto.vo.KeyRecordVO;
import com.housepro.server.entity.Agent;
import com.housepro.server.entity.KeyRecord;
import com.housepro.server.mapper.KeyRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 钥匙管理：托管(0)/借出(1)/归还(2) 登记与列表。
 */
@Service
@RequiredArgsConstructor
public class KeyRecordService {

    private final KeyRecordMapper keyRecordMapper;
    private final HouseAssembler assembler;

    /** 管理端钥匙记录列表（houseType 可选过滤） */
    public PageResult<KeyRecordVO> page(Integer houseType, int page, int size) {
        QueryWrapper<KeyRecord> qw = new QueryWrapper<>();
        if (houseType != null) {
            qw.eq("house_type", houseType);
        }
        qw.orderByDesc("id");
        Page<KeyRecord> p = keyRecordMapper.selectPage(new Page<>(page, size), qw);
        List<KeyRecord> records = p.getRecords();
        List<KeyRecordVO> list = new ArrayList<>();
        if (records.isEmpty()) {
            return PageResult.of(p.getTotal(), list);
        }
        Map<Long, Agent> agentMap = assembler.agentMap(
                records.stream().map(KeyRecord::getAgentId).collect(Collectors.toSet()));
        Set<Long> sellIds = records.stream().filter(r -> r.getHouseType() == 1)
                .map(KeyRecord::getHouseId).collect(Collectors.toSet());
        Set<Long> rentIds = records.stream().filter(r -> r.getHouseType() == 2)
                .map(KeyRecord::getHouseId).collect(Collectors.toSet());
        Map<Long, String> sellTitles = assembler.titleMap(1, sellIds);
        Map<Long, String> rentTitles = assembler.titleMap(2, rentIds);

        for (KeyRecord r : records) {
            KeyRecordVO vo = new KeyRecordVO();
            vo.setId(r.getId());
            vo.setHouseType(r.getHouseType());
            vo.setHouseId(r.getHouseId());
            vo.setAgentId(r.getAgentId());
            vo.setAction(r.getAction());
            vo.setActionTime(r.getActionTime());
            vo.setRemark(r.getRemark());
            vo.setCreateTime(r.getCreateTime());
            Agent agent = r.getAgentId() == null ? null : agentMap.get(r.getAgentId());
            vo.setAgentName(agent == null ? null : agent.getName());
            vo.setHouseTitle(r.getHouseType() == 1
                    ? sellTitles.get(r.getHouseId()) : rentTitles.get(r.getHouseId()));
            list.add(vo);
        }
        return PageResult.of(p.getTotal(), list);
    }

    /** 登记钥匙：action 0 托管 / 1 借出 / 2 归还，action_time 取当前时间 */
    public void create(KeyReq req, AdminSession op) {
        if (req == null || req.getHouseType() == null
                || (req.getHouseType() != 1 && req.getHouseType() != 2) || req.getHouseId() == null) {
            throw new BizException("houseType 只能为 1（出售）或 2（出租），houseId 不能为空");
        }
        if (req.getAction() == null || (req.getAction() != 0 && req.getAction() != 1 && req.getAction() != 2)) {
            throw new BizException("action 只能为 0（托管）、1（借出）或 2（归还）");
        }
        boolean exists = req.getHouseType() == 1
                ? !assembler.sellMap(List.of(req.getHouseId())).isEmpty()
                : !assembler.rentMap(List.of(req.getHouseId())).isEmpty();
        if (!exists) {
            throw new BizException("房源不存在");
        }
        KeyRecord record = new KeyRecord();
        record.setHouseType(req.getHouseType());
        record.setHouseId(req.getHouseId());
        record.setAgentId(op.getAgentId());
        record.setAction(req.getAction());
        record.setActionTime(LocalDateTime.now());
        record.setRemark(req.getRemark());
        keyRecordMapper.insert(record);
    }
}
