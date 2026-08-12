package com.housepro.server.controller;

import com.housepro.server.common.AuthContext;
import com.housepro.server.common.BizException;
import com.housepro.server.common.PageResult;
import com.housepro.server.common.R;
import com.housepro.server.entity.Agent;
import com.housepro.server.service.StaffService;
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

/** 管理端：员工管理（经纪人档案 + 登录账号，仅 admin） */
@RestController
@RequestMapping("/api/admin/staff")
@RequiredArgsConstructor
public class AdminStaffController {

    private final StaffService staffService;

    /** 员工列表：?keyword=&page=&size= */
    @GetMapping("/list")
    public R<PageResult<Map<String, Object>>> list(@RequestParam(required = false) String keyword,
                                                   @RequestParam(defaultValue = "1") Integer page,
                                                   @RequestParam(defaultValue = "10") Integer size) {
        requireAdmin();
        return R.ok(staffService.page(keyword, page, size));
    }

    /** 新增员工：{name, phone, storeName, title, username?, password?, role?} */
    @PostMapping
    public R<Agent> create(@RequestBody Map<String, Object> req) {
        requireAdmin();
        return R.ok(staffService.create(req));
    }

    /** 修改员工：档案 + 账号角色/重置密码/开通账号 */
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody Map<String, Object> req) {
        requireAdmin();
        staffService.update(id, req);
        return R.ok();
    }

    /** 删除员工（有关联账号一并删除；有房源/客户关联时拒绝） */
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        requireAdmin();
        staffService.delete(id);
        return R.ok();
    }

    private void requireAdmin() {
        if (!"admin".equals(AuthContext.getAdmin().getRole())) {
            throw new BizException(403, "仅管理员可管理员工");
        }
    }
}
