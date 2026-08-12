package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 角色（admin 管理员 / sales 业务员，可扩展） */
@Data
@TableName("sys_role")
public class SysRole {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 角色编码，对应 admin_user.role */
    private String code;
    private String name;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
