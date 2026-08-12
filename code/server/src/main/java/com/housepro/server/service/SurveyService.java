package com.housepro.server.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.housepro.server.common.AdminSession;
import com.housepro.server.common.BizException;
import com.housepro.server.common.PageResult;
import com.housepro.server.common.R;
import com.housepro.server.dto.req.SurveyReq;
import com.housepro.server.dto.vo.SurveyVO;
import com.housepro.server.entity.Agent;
import com.housepro.server.entity.HouseStatusLog;
import com.housepro.server.entity.SurveyReport;
import com.housepro.server.mapper.HouseStatusLogMapper;
import com.housepro.server.mapper.SurveyReportMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 实勘报告：经纪人提交（写 house_status_log，change_type=survey）；管理员审核。
 */
@Service
@RequiredArgsConstructor
public class SurveyService {

    private final SurveyReportMapper surveyReportMapper;
    private final HouseStatusLogMapper houseStatusLogMapper;
    private final HouseAssembler assembler;

    /** 管理端实勘报告列表（含经纪人姓名与房源标题） */
    public PageResult<SurveyVO> page(int page, int size) {
        Page<SurveyReport> p = surveyReportMapper.selectPage(new Page<>(page, size),
                new QueryWrapper<SurveyReport>().orderByDesc("id"));
        List<SurveyReport> records = p.getRecords();
        List<SurveyVO> list = new ArrayList<>();
        if (records.isEmpty()) {
            return PageResult.of(p.getTotal(), list);
        }
        Map<Long, Agent> agentMap = assembler.agentMap(
                records.stream().map(SurveyReport::getAgentId).collect(Collectors.toSet()));
        Set<Long> sellIds = records.stream().filter(r -> r.getHouseType() == 1)
                .map(SurveyReport::getHouseId).collect(Collectors.toSet());
        Set<Long> rentIds = records.stream().filter(r -> r.getHouseType() == 2)
                .map(SurveyReport::getHouseId).collect(Collectors.toSet());
        Map<Long, String> sellTitles = assembler.titleMap(1, sellIds);
        Map<Long, String> rentTitles = assembler.titleMap(2, rentIds);

        for (SurveyReport r : records) {
            SurveyVO vo = new SurveyVO();
            vo.setId(r.getId());
            vo.setHouseType(r.getHouseType());
            vo.setHouseId(r.getHouseId());
            vo.setAgentId(r.getAgentId());
            vo.setContent(r.getContent());
            vo.setImages(r.getImages());
            vo.setStatus(r.getStatus());
            vo.setCreateTime(r.getCreateTime());
            Agent agent = r.getAgentId() == null ? null : agentMap.get(r.getAgentId());
            vo.setAgentName(agent == null ? null : agent.getName());
            vo.setHouseTitle(r.getHouseType() == 1
                    ? sellTitles.get(r.getHouseId()) : rentTitles.get(r.getHouseId()));
            list.add(vo);
        }
        return PageResult.of(p.getTotal(), list);
    }

    /** 经纪人提交实勘报告：状态 0 待审；同时写房源状态流水（change_type=survey） */
    public void create(SurveyReq req, AdminSession op) {
        if (req == null || req.getHouseType() == null
                || (req.getHouseType() != 1 && req.getHouseType() != 2) || req.getHouseId() == null) {
            throw new BizException("houseType 只能为 1（出售）或 2（出租），houseId 不能为空");
        }
        boolean exists = req.getHouseType() == 1
                ? !assembler.sellMap(List.of(req.getHouseId())).isEmpty()
                : !assembler.rentMap(List.of(req.getHouseId())).isEmpty();
        if (!exists) {
            throw new BizException("房源不存在");
        }
        SurveyReport report = new SurveyReport();
        report.setHouseType(req.getHouseType());
        report.setHouseId(req.getHouseId());
        report.setAgentId(op.getAgentId());
        report.setContent(req.getContent());
        report.setImages(req.getImages());
        report.setStatus(0);
        surveyReportMapper.insert(report);

        // 实勘留痕到房源状态流水
        HouseStatusLog log = new HouseStatusLog();
        log.setHouseType(req.getHouseType());
        log.setHouseId(req.getHouseId());
        log.setChangeType("survey");
        log.setOperator(op.getUsername());
        houseStatusLogMapper.insert(log);
    }

    /** 审核（仅 admin 角色）：{status: 1 通过 / 2 驳回} */
    public void audit(Long id, Integer status, AdminSession op) {
        if (!"admin".equals(op.getRole())) {
            throw new BizException(R.FORBIDDEN, "仅管理员可审核实勘报告");
        }
        if (status == null || (status != 1 && status != 2)) {
            throw new BizException("status 只能为 1（通过）或 2（驳回）");
        }
        if (surveyReportMapper.selectById(id) == null) {
            throw new BizException("实勘报告不存在");
        }
        SurveyReport update = new SurveyReport();
        update.setId(id);
        update.setStatus(status);
        surveyReportMapper.updateById(update);
    }
}
