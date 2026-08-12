package com.housepro.server.controller;

import com.housepro.server.common.AuthContext;
import com.housepro.server.common.PageResult;
import com.housepro.server.common.R;
import com.housepro.server.dto.req.CustomerFollowReq;
import com.housepro.server.dto.req.CustomerReq;
import com.housepro.server.dto.vo.CustomerFollowVO;
import com.housepro.server.dto.vo.CustomerVO;
import com.housepro.server.entity.Customer;
import com.housepro.server.service.CustomerService;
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

import java.util.List;

/** 管理端：客户管理（买卖客户 type=1 / 租赁客户 type=2） */
@RestController
@RequestMapping("/api/admin/customer")
@RequiredArgsConstructor
public class AdminCustomerController {

    private final CustomerService customerService;

    /** 客户列表：?type=&status=&keyword=&page=&size= */
    @GetMapping("/list")
    public R<PageResult<CustomerVO>> list(@RequestParam(required = false) Integer type,
                                          @RequestParam(required = false) Integer status,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(defaultValue = "1") Integer page,
                                          @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(customerService.page(type, status, keyword, page, size, AuthContext.getAdmin()));
    }

    /** 新增客户 */
    @PostMapping
    public R<Customer> create(@RequestBody CustomerReq req) {
        return R.ok(customerService.create(req, AuthContext.getAdmin()));
    }

    /** 修改客户（含 status 流转） */
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody CustomerReq req) {
        customerService.update(id, req, AuthContext.getAdmin());
        return R.ok();
    }

    /** 删除客户（级联删跟进记录） */
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        customerService.delete(id, AuthContext.getAdmin());
        return R.ok();
    }

    /** 跟进记录列表（时间倒序） */
    @GetMapping("/{id}/follows")
    public R<List<CustomerFollowVO>> follows(@PathVariable Long id) {
        return R.ok(customerService.follows(id));
    }

    /** 添加跟进：{content}；客户为潜在状态时自动变跟进中 */
    @PostMapping("/{id}/follow")
    public R<Void> addFollow(@PathVariable Long id, @RequestBody CustomerFollowReq req) {
        customerService.addFollow(id, req, AuthContext.getAdmin());
        return R.ok();
    }
}
