package com.housepro.server.controller;

import com.housepro.server.common.AuthContext;
import com.housepro.server.common.PageResult;
import com.housepro.server.common.R;
import com.housepro.server.dto.req.HouseRentReq;
import com.housepro.server.dto.req.PriceReq;
import com.housepro.server.dto.req.StatusReq;
import com.housepro.server.dto.vo.RentListItemVO;
import com.housepro.server.entity.HouseRent;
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

/** 管理端：出租房源维护（同出售四组接口） */
@RestController
@RequestMapping("/api/admin/house/rent")
@RequiredArgsConstructor
public class AdminHouseRentController {

    private final AdminHouseService adminHouseService;

    /** 列表：?status=&keyword=&page=&size= */
    @GetMapping
    public R<PageResult<RentListItemVO>> list(@RequestParam(required = false) Integer status,
                                              @RequestParam(required = false) String keyword,
                                              @RequestParam(defaultValue = "1") Integer page,
                                              @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(adminHouseService.rentPage(status, keyword, page, size, AuthContext.getAdmin()));
    }

    /** 详情聚合：房源 + 小区 + 图片 + 调价历史 + 状态流水 + 维护经纪人 */
    @GetMapping("/{id}")
    public R<Map<String, Object>> detail(@PathVariable Long id) {
        return R.ok(adminHouseService.rentDetail(id, AuthContext.getAdmin()));
    }

    /** 新增 */
    @PostMapping
    public R<HouseRent> create(@RequestBody HouseRentReq req) {
        return R.ok(adminHouseService.createRent(req, AuthContext.getAdmin()));
    }

    /** 修改（租金/状态不生效，走专用接口） */
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody HouseRentReq req) {
        adminHouseService.updateRent(id, req, AuthContext.getAdmin());
        return R.ok();
    }

    /** 删除（同时删除图片） */
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        adminHouseService.deleteRent(id, AuthContext.getAdmin());
        return R.ok();
    }

    /** 资源池（管理员/店长） */
    @GetMapping("/pool")
    public R<PageResult<RentListItemVO>> pool(@RequestParam(required = false) Integer status,
                                              @RequestParam(required = false) String keyword,
                                              @RequestParam(defaultValue = "1") Integer page,
                                              @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(adminHouseService.rentPoolPage(status, keyword, page, size, AuthContext.getAdmin()));
    }

    /** 房源下拉选项 */
    @GetMapping("/options")
    public R<List<Map<String, Object>>> options() {
        return R.ok(adminHouseService.rentOptions(AuthContext.getAdmin()));
    }

    /** 上下架：{status: 0/1}，写 house_status_log */
    @PutMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id, @RequestBody StatusReq req) {
        adminHouseService.updateRentStatus(id, req.getStatus(), AuthContext.getAdmin());
        return R.ok();
    }

    /** 调租金：{rentPrice}（兼容 {totalPrice}），写 house_price_log */
    @PutMapping("/{id}/price")
    public R<Void> updatePrice(@PathVariable Long id, @RequestBody PriceReq req) {
        adminHouseService.updateRentPrice(id,
                req.getRentPrice() != null ? req.getRentPrice() : req.getTotalPrice(),
                AuthContext.getAdmin());
        return R.ok();
    }
}
