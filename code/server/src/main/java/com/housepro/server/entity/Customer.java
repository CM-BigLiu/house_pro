package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 客户 */
@Data
@TableName("customer")
public class Customer {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String phone;
    /** 1 买卖客户 2 租赁客户 */
    private Integer type;
    /** 意向：区域/预算/户型等文本 */
    private String intent;
    /** 归属经纪人（agent.id） */
    private Long agentId;
    /** 0 潜在 1 跟进中 2 已成交 3 已流失 */
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
