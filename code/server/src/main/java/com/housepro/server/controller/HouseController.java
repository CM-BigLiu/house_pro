package com.housepro.server.controller;

import com.housepro.server.common.PageResult;
import com.housepro.server.common.R;
import com.housepro.server.dto.vo.MapPointVO;
import com.housepro.server.dto.vo.RentListItemVO;
import com.housepro.server.dto.vo.SellListItemVO;
import com.housepro.server.service.HouseQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** C 端房源（无需登录）：列表 / 详情 / 地图找房 */
@RestController
@RequestMapping("/api/house")
@RequiredArgsConstructor
public class HouseController {

    private final HouseQueryService houseQueryService;

    /**
     * 出售房源列表。
     * sort：default/price_asc/price_desc/area_desc/time_desc
     */
    @GetMapping("/sell/list")
    public R<PageResult<SellListItemVO>> sellList(@RequestParam(required = false) Long bizcircleId,
                                                  @RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) String layout,
                                                  @RequestParam(required = false) BigDecimal minPrice,
                                                  @RequestParam(required = false) BigDecimal maxPrice,
                                                  @RequestParam(required = false) BigDecimal minArea,
                                                  @RequestParam(required = false) BigDecimal maxArea,
                                                  @RequestParam(required = false) String orientation,
                                                  @RequestParam(required = false) String tag,
                                                  @RequestParam(defaultValue = "default") String sort,
                                                  @RequestParam(defaultValue = "1") Integer page,
                                                  @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(houseQueryService.sellList(bizcircleId, keyword, layout, minPrice, maxPrice,
                minArea, maxArea, orientation, tag, sort, page, size));
    }

    /** 出售详情：房源 + 小区 + 图片 + 调价历史 + 维护经纪人 + 同小区在售前 5 */
    @GetMapping("/sell/{id}")
    public R<Map<String, Object>> sellDetail(@PathVariable Long id) {
        return R.ok(houseQueryService.sellDetail(id));
    }

    /** 出租房源列表（参数同出售，另有 rentType：1 整租 2 合租） */
    @GetMapping("/rent/list")
    public R<PageResult<RentListItemVO>> rentList(@RequestParam(required = false) Long bizcircleId,
                                                  @RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) String layout,
                                                  @RequestParam(required = false) BigDecimal minPrice,
                                                  @RequestParam(required = false) BigDecimal maxPrice,
                                                  @RequestParam(required = false) BigDecimal minArea,
                                                  @RequestParam(required = false) BigDecimal maxArea,
                                                  @RequestParam(required = false) String orientation,
                                                  @RequestParam(required = false) String tag,
                                                  @RequestParam(required = false) Integer rentType,
                                                  @RequestParam(defaultValue = "default") String sort,
                                                  @RequestParam(defaultValue = "1") Integer page,
                                                  @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(houseQueryService.rentList(bizcircleId, keyword, layout, minPrice, maxPrice,
                minArea, maxArea, orientation, tag, rentType, sort, page, size));
    }

    /** 出租详情（结构同出售） */
    @GetMapping("/rent/{id}")
    public R<Map<String, Object>> rentDetail(@PathVariable Long id) {
        return R.ok(houseQueryService.rentDetail(id));
    }

    /** 地图找房点位：?type=sell/rent&bizcircleId=，按商圈聚合 {bizcircleId, name, lng, lat, count, avgPrice} */
    @GetMapping("/map-points")
    public R<List<MapPointVO>> mapPoints(@RequestParam(defaultValue = "sell") String type,
                                         @RequestParam(required = false) Long bizcircleId) {
        return R.ok(houseQueryService.mapPoints(type, bizcircleId));
    }
}
