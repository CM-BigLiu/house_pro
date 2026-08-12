package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 客户跟进记录 */
@Data
@TableName("customer_follow")
public class CustomerFollow {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long customerId;
    private Long agentId;
    private String content;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
