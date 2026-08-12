package com.housepro.server.controller;

import com.housepro.server.common.PageResult;
import com.housepro.server.common.R;
import com.housepro.server.dto.req.CommunityReq;
import com.housepro.server.entity.Building;
import com.housepro.server.entity.Community;
import com.housepro.server.entity.Unit;
import com.housepro.server.service.DictService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** 管理端：楼盘字典（小区维护） */
@RestController
@RequestMapping("/api/admin/community")
@RequiredArgsConstructor
public class AdminCommunityController {

    private final DictService dictService;

    /** 小区列表：?keyword=&page=&size= */
    @GetMapping
    public R<PageResult<Community>> list(@RequestParam(required = false) String keyword,
                                         @RequestParam(defaultValue = "1") Integer page,
                                         @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(dictService.communityPage(null, keyword, page, size));
    }

    /** 小区详情 + 在售/在租数量 */
    @GetMapping("/{id}")
    public R<Map<String, Object>> detail(@PathVariable Long id) {
        return R.ok(dictService.communityDetail(id));
    }

    /** 新增小区 */
    @PostMapping
    public R<Community> create(@RequestBody CommunityReq req) {
        return R.ok(dictService.addCommunity(req));
    }

    /** 修改小区 */
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody CommunityReq req) {
        dictService.updateCommunity(id, req);
        return R.ok();
    }

    /** 删除小区 */
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        dictService.deleteCommunity(id);
        return R.ok();
    }

    /** 小区楼栋户室树（录入房源用） */
    @GetMapping("/{id}/units")
    public R<Map<String, Object>> units(@PathVariable Long id) {
        return R.ok(dictService.unitsTree(id));
    }

    /** 楼栋列表 */
    @GetMapping("/{id}/buildings")
    public R<List<Building>> buildings(@PathVariable Long id) {
        return R.ok(dictService.buildingList(id));
    }

    /** 新增楼栋 */
    @PostMapping("/{id}/buildings")
    public R<Building> addBuilding(@PathVariable Long id,
                                   @RequestParam String buildingNo,
                                   @RequestParam(required = false) Integer totalFloor) {
        return R.ok(dictService.addBuilding(id, buildingNo, totalFloor));
    }

    /** 修改楼栋 */
    @PutMapping("/buildings/{buildingId}")
    public R<Void> updateBuilding(@PathVariable Long buildingId,
                                  @RequestParam String buildingNo,
                                  @RequestParam(required = false) Integer totalFloor) {
        dictService.updateBuilding(buildingId, buildingNo, totalFloor);
        return R.ok();
    }

    /** 删除楼栋 */
    @DeleteMapping("/buildings/{buildingId}")
    public R<Void> deleteBuilding(@PathVariable Long buildingId) {
        dictService.deleteBuilding(buildingId);
        return R.ok();
    }

    /** 户室列表 */
    @GetMapping("/buildings/{buildingId}/units")
    public R<List<Unit>> unitsByBuilding(@PathVariable Long buildingId) {
        return R.ok(dictService.unitList(buildingId));
    }

    /** 新增户室 */
    @PostMapping("/buildings/{buildingId}/units")
    public R<Unit> addUnit(@PathVariable Long buildingId,
                           @RequestParam(required = false) String unit,
                           @RequestParam String unitNo,
                           @RequestParam(required = false) BigDecimal area,
                           @RequestParam(required = false) String layout) {
        return R.ok(dictService.addUnit(buildingId, unit, unitNo, area, layout));
    }

    /** 修改户室 */
    @PutMapping("/units/{unitId}")
    public R<Void> updateUnit(@PathVariable Long unitId,
                              @RequestParam(required = false) String unit,
                              @RequestParam String unitNo,
                              @RequestParam(required = false) BigDecimal area,
                              @RequestParam(required = false) String layout) {
        dictService.updateUnit(unitId, unit, unitNo, area, layout);
        return R.ok();
    }

    /** 删除户室 */
    @DeleteMapping("/units/{unitId}")
    public R<Void> deleteUnit(@PathVariable Long unitId) {
        dictService.deleteUnit(unitId);
        return R.ok();
    }
}
