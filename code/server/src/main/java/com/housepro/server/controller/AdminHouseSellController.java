package com.housepro.server.controller;

import com.housepro.server.common.AuthContext;
import com.housepro.server.common.PageResult;
import com.housepro.server.common.R;
import com.housepro.server.dto.req.HouseSellReq;
import com.housepro.server.dto.req.PriceReq;
import com.housepro.server.dto.req.StatusReq;
import com.housepro.server.dto.vo.SellListItemVO;
import com.housepro.server.entity.HouseSell;
import com.housepro.server.service.AdminHouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.List;

/** 管理端：出售房源维护 */
@RestController
@RequestMapping("/api/admin/house/sell")
@RequiredArgsConstructor
public class AdminHouseSellController {

    private final AdminHouseService adminHouseService;

    /** 列表：?status=&keyword=&page=&size= */
    @GetMapping
    public R<PageResult<SellListItemVO>> list(@RequestParam(required = false) Integer status,
                                              @RequestParam(required = false) String keyword,
                                              @RequestParam(defaultValue = "1") Integer page,
                                              @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(adminHouseService.sellPage(status, keyword, page, size, AuthContext.getAdmin()));
    }

    /** 详情聚合：房源 + 小区 + 图片 + 调价历史 + 状态流水 + 维护经纪人 */
    @GetMapping("/{id}")
    public R<Map<String, Object>> detail(@PathVariable Long id) {
        return R.ok(adminHouseService.sellDetail(id, AuthContext.getAdmin()));
    }

    /** 新增 */
    @PostMapping
    public R<HouseSell> create(@RequestBody HouseSellReq req) {
        return R.ok(adminHouseService.createSell(req, AuthContext.getAdmin()));
    }

    /** 修改（价格/状态不生效，走专用接口） */
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody HouseSellReq req) {
        adminHouseService.updateSell(id, req, AuthContext.getAdmin());
        return R.ok();
    }

    /** 删除（同时删除图片） */
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        adminHouseService.deleteSell(id, AuthContext.getAdmin());
        return R.ok();
    }

    /** 资源池（管理员/店长） */
    @GetMapping("/pool")
    public R<PageResult<SellListItemVO>> pool(@RequestParam(required = false) Integer status,
                                              @RequestParam(required = false) String keyword,
                                              @RequestParam(defaultValue = "1") Integer page,
                                              @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(adminHouseService.sellPoolPage(status, keyword, page, size, AuthContext.getAdmin()));
    }

    /** 房源下拉选项 */
    @GetMapping("/options")
    public R<List<Map<String, Object>>> options() {
        return R.ok(adminHouseService.sellOptions(AuthContext.getAdmin()));
    }

    /** 上下架：{status: 0/1}，写 house_status_log */
    @PutMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id, @RequestBody StatusReq req) {
        adminHouseService.updateSellStatus(id, req.getStatus(), AuthContext.getAdmin());
        return R.ok();
    }

    /** 调价：{totalPrice}，写 house_price_log */
    @PutMapping("/{id}/price")
    public R<Void> updatePrice(@PathVariable Long id, @RequestBody PriceReq req) {
        adminHouseService.updateSellPrice(id, req.getTotalPrice(), AuthContext.getAdmin());
        return R.ok();
    }
}
