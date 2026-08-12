package com.housepro.server.controller;

import com.housepro.server.common.R;
import com.housepro.server.entity.SysRole;
import com.housepro.server.mapper.AdminUserMapper;
import com.housepro.server.service.SysMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** 管理端：权限管理（角色 + 角色菜单授权，仅 admin） */
@RestController
@RequestMapping("/api/admin/role")
@RequiredArgsConstructor
public class AdminRoleController {

    private final SysMenuService sysMenuService;
    private final AdminUserMapper adminUserMapper;

    /** 角色列表（含 menuIds） */
    @GetMapping("/list")
    public R<List<Map<String, Object>>> list() {
        requireAdmin();
        return R.ok(sysMenuService.roleList());
    }

    /** 新增角色：{code, name, remark?} */
    @PostMapping
    public R<SysRole> create(@RequestBody SysRole req) {
        requireAdmin();
        return R.ok(sysMenuService.createRole(req));
    }

    /** 修改角色：{name, remark?}（内置 admin 禁止改编码） */
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody SysRole req) {
        requireAdmin();
        sysMenuService.updateRole(id, req);
        return R.ok();
    }

    /** 删除角色（内置 admin/sales 禁止；有账号引用时拒绝） */
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        requireAdmin();
        sysMenuService.deleteRole(id, adminUserMapper);
        return R.ok();
    }

    /** 角色菜单授权（整体覆盖）：{menuIds: []} */
    @PutMapping("/{id}/menus")
    @SuppressWarnings("unchecked")
    public R<Void> assignMenus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        requireAdmin();
        Object menuIds = body.get("menuIds");
        List<Long> ids = menuIds instanceof List<?>
                ? ((List<Object>) menuIds).stream().map(o -> Long.valueOf(o.toString())).toList()
                : List.of();
        sysMenuService.assignMenus(id, ids);
        return R.ok();
    }

    private void requireAdmin() {
        if (!"admin".equals(com.housepro.server.common.AuthContext.getAdmin().getRole())) {
            throw new com.housepro.server.common.BizException(403, "仅管理员可管理角色");
        }
    }
}
