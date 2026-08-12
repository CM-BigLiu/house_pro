package com.housepro.server.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.housepro.server.common.AdminSession;
import com.housepro.server.common.BizException;
import com.housepro.server.entity.SysMenu;
import com.housepro.server.entity.SysRole;
import com.housepro.server.entity.SysRoleMenu;
import com.housepro.server.mapper.SysMenuMapper;
import com.housepro.server.mapper.SysRoleMapper;
import com.housepro.server.mapper.SysRoleMenuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 菜单与权限：菜单树维护、角色维护、角色-菜单授权、按角色下发可见菜单。
 * admin_user.role 对应 sys_role.code；admin 角色默认可见全部启用菜单。
 */
@Service
@RequiredArgsConstructor
public class SysMenuService {

    private final SysMenuMapper sysMenuMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;

    /** 当前登录用户可见菜单树（仅启用；按角色授权过滤，admin 角色返回全部） */
    public List<Map<String, Object>> myMenus(AdminSession session) {
        List<SysMenu> all = sysMenuMapper.selectList(new QueryWrapper<SysMenu>()
                .eq("status", 1).orderByAsc("sort").orderByAsc("id"));
        if (!"admin".equals(session.getRole())) {
            SysRole role = sysRoleMapper.selectOne(new QueryWrapper<SysRole>()
                    .eq("code", session.getRole()).last("LIMIT 1"));
            Set<Long> menuIds = role == null ? Set.of()
                    : sysRoleMenuMapper.selectList(new QueryWrapper<SysRoleMenu>()
                            .eq("role_id", role.getId()))
                    .stream().map(SysRoleMenu::getMenuId).collect(Collectors.toSet());
            all = all.stream().filter(m -> menuIds.contains(m.getId())).collect(Collectors.toList());
        }
        return buildTree(all);
    }

    /** 全量菜单树（含停用，菜单管理/角色授权用） */
    public List<Map<String, Object>> tree() {
        List<SysMenu> all = sysMenuMapper.selectList(new QueryWrapper<SysMenu>()
                .orderByAsc("sort").orderByAsc("id"));
        return buildTree(all);
    }

    /** 新增菜单 */
    public SysMenu createMenu(SysMenu req) {
        validateMenu(req);
        sysMenuMapper.insert(req);
        return req;
    }

    /** 修改菜单 */
    public void updateMenu(Long id, SysMenu req) {
        SysMenu exist = requireMenu(id);
        validateMenu(req);
        if (java.util.Objects.equals(id, req.getParentId())) {
            throw new BizException("父菜单不能是自己");
        }
        exist.setParentId(req.getParentId());
        exist.setTitle(req.getTitle());
        exist.setPath(req.getPath());
        exist.setIcon(req.getIcon());
        exist.setSort(req.getSort());
        exist.setStatus(req.getStatus());
        sysMenuMapper.updateById(exist);
    }

    /** 删除菜单：有子菜单或已被角色引用时拒绝 */
    public void deleteMenu(Long id) {
        requireMenu(id);
        if (sysMenuMapper.selectCount(new QueryWrapper<SysMenu>().eq("parent_id", id)) > 0) {
            throw new BizException("存在子菜单，请先删除子菜单");
        }
        if (sysRoleMenuMapper.selectCount(new QueryWrapper<SysRoleMenu>().eq("menu_id", id)) > 0) {
            throw new BizException("该菜单已被角色引用，请先解除授权");
        }
        sysMenuMapper.deleteById(id);
    }

    /** 角色列表，含每个角色的 menuIds */
    public List<Map<String, Object>> roleList() {
        List<SysRole> roles = sysRoleMapper.selectList(new QueryWrapper<SysRole>().orderByAsc("id"));
        List<SysRoleMenu> links = sysRoleMenuMapper.selectList(null);
        Map<Long, List<Long>> roleMenuMap = links.stream().collect(Collectors.groupingBy(
                SysRoleMenu::getRoleId, Collectors.mapping(SysRoleMenu::getMenuId, Collectors.toList())));
        List<Map<String, Object>> result = new ArrayList<>();
        for (SysRole r : roles) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", r.getId());
            item.put("code", r.getCode());
            item.put("name", r.getName());
            item.put("remark", r.getRemark());
            item.put("menuIds", roleMenuMap.getOrDefault(r.getId(), List.of()));
            result.add(item);
        }
        return result;
    }

    /** 新增角色 */
    public SysRole createRole(SysRole req) {
        if (req == null || !StringUtils.hasText(req.getCode()) || !StringUtils.hasText(req.getName())) {
            throw new BizException("角色编码和名称不能为空");
        }
        if (sysRoleMapper.selectCount(new QueryWrapper<SysRole>().eq("code", req.getCode())) > 0) {
            throw new BizException("角色编码已存在");
        }
        sysRoleMapper.insert(req);
        return req;
    }

    /** 修改角色（名称/备注；内置 admin 角色禁止改编码） */
    public void updateRole(Long id, SysRole req) {
        SysRole exist = requireRole(id);
        if ("admin".equals(exist.getCode()) && StringUtils.hasText(req.getCode())
                && !"admin".equals(req.getCode())) {
            throw new BizException("内置 admin 角色禁止修改编码");
        }
        if (StringUtils.hasText(req.getName())) {
            exist.setName(req.getName());
        }
        exist.setRemark(req.getRemark());
        sysRoleMapper.updateById(exist);
    }

    /** 删除角色：内置 admin/sales 禁止删除；有账号引用时拒绝 */
    public void deleteRole(Long id, com.housepro.server.mapper.AdminUserMapper adminUserMapper) {
        SysRole exist = requireRole(id);
        if ("admin".equals(exist.getCode()) || "sales".equals(exist.getCode()) || "store_manager".equals(exist.getCode())) {
            throw new BizException("内置角色禁止删除");
        }
        if (adminUserMapper.selectCount(new QueryWrapper<com.housepro.server.entity.AdminUser>()
                .eq("role", exist.getCode())) > 0) {
            throw new BizException("该角色下存在账号，无法删除");
        }
        sysRoleMenuMapper.delete(new QueryWrapper<SysRoleMenu>().eq("role_id", id));
        sysRoleMapper.deleteById(id);
    }

    /** 整体覆盖角色菜单授权 {menuIds} */
    public void assignMenus(Long roleId, List<Long> menuIds) {
        requireRole(roleId);
        sysRoleMenuMapper.delete(new QueryWrapper<SysRoleMenu>().eq("role_id", roleId));
        if (menuIds != null) {
            for (Long menuId : menuIds) {
                if (menuId == null || sysMenuMapper.selectById(menuId) == null) {
                    continue;
                }
                SysRoleMenu link = new SysRoleMenu();
                link.setRoleId(roleId);
                link.setMenuId(menuId);
                sysRoleMenuMapper.insert(link);
            }
        }
    }

    private void validateMenu(SysMenu req) {
        if (req == null || !StringUtils.hasText(req.getTitle())) {
            throw new BizException("菜单标题不能为空");
        }
        if (req.getParentId() == null) {
            req.setParentId(0L);
        }
        if (req.getParentId() != 0 && sysMenuMapper.selectById(req.getParentId()) == null) {
            throw new BizException("父菜单不存在");
        }
        if (req.getSort() == null) {
            req.setSort(0);
        }
        if (req.getStatus() == null) {
            req.setStatus(1);
        }
    }

    private SysMenu requireMenu(Long id) {
        SysMenu exist = sysMenuMapper.selectById(id);
        if (exist == null) {
            throw new BizException("菜单不存在");
        }
        return exist;
    }

    private SysRole requireRole(Long id) {
        SysRole exist = sysRoleMapper.selectById(id);
        if (exist == null) {
            throw new BizException("角色不存在");
        }
        return exist;
    }

    /** 平铺列表 → 树（children 嵌套），保持 sort 序 */
    private List<Map<String, Object>> buildTree(List<SysMenu> all) {
        Map<Long, Map<String, Object>> nodeMap = new LinkedHashMap<>();
        for (SysMenu m : all) {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("id", m.getId());
            node.put("parentId", m.getParentId());
            node.put("title", m.getTitle());
            node.put("path", m.getPath());
            node.put("icon", m.getIcon());
            node.put("sort", m.getSort());
            node.put("status", m.getStatus());
            node.put("children", new ArrayList<Map<String, Object>>());
            nodeMap.put(m.getId(), node);
        }
        List<Map<String, Object>> roots = new ArrayList<>();
        for (Map<String, Object> node : nodeMap.values()) {
            Long parentId = (Long) node.get("parentId");
            if (parentId != null && parentId != 0 && nodeMap.containsKey(parentId)) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> children =
                        (List<Map<String, Object>>) nodeMap.get(parentId).get("children");
                children.add(node);
            } else {
                roots.add(node);
            }
        }
        return roots;
    }
}
