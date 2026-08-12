package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 后台菜单 */
@Data
@TableName("sys_menu")
public class SysMenu {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 父菜单 ID（0 顶级） */
    private Long parentId;
    private String title;
    /** 路由路径（分组可为空） */
    private String path;
    /** Element Plus 图标名 */
    private String icon;
    private Integer sort;
    /** 0 停用 1 启用 */
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
