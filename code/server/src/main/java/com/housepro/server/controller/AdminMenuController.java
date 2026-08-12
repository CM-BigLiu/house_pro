package com.housepro.server.controller;

import com.housepro.server.common.AuthContext;
import com.housepro.server.common.R;
import com.housepro.server.entity.SysMenu;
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

/** 管理端：菜单管理 + 当前用户可见菜单 */
@RestController
@RequestMapping("/api/admin/menu")
@RequiredArgsConstructor
public class AdminMenuController {

    private final SysMenuService sysMenuService;

    /** 当前登录用户可见菜单树（按角色授权过滤） */
    @GetMapping("/my")
    public R<List<Map<String, Object>>> my() {
        return R.ok(sysMenuService.myMenus(AuthContext.getAdmin()));
    }

    /** 全量菜单树（含停用，admin） */
    @GetMapping("/tree")
    public R<List<Map<String, Object>>> tree() {
        requireAdmin();
        return R.ok(sysMenuService.tree());
    }

    /** 新增菜单（admin） */
    @PostMapping
    public R<SysMenu> create(@RequestBody SysMenu req) {
        requireAdmin();
        return R.ok(sysMenuService.createMenu(req));
    }

    /** 修改菜单（admin） */
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody SysMenu req) {
        requireAdmin();
        sysMenuService.updateMenu(id, req);
        return R.ok();
    }

    /** 删除菜单（admin；有子菜单或已被角色引用时拒绝） */
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        requireAdmin();
        sysMenuService.deleteMenu(id);
        return R.ok();
    }

    private void requireAdmin() {
        if (!"admin".equals(AuthContext.getAdmin().getRole())) {
            throw new com.housepro.server.common.BizException(403, "仅管理员可管理菜单");
        }
    }
}
