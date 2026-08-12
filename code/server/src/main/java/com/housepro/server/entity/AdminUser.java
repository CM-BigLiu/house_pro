package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 管理端账号（密码演示明文） */
@Data
@TableName("admin_user")
public class AdminUser {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    /** admin / agent */
    private String role;
    /** role=agent 时关联 agent.id */
    private Long agentId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
