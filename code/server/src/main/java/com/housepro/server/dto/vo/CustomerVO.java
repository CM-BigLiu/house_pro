package com.housepro.server.dto.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 客户列表项（含归属经纪人姓名与最近跟进时间） */
@Data
public class CustomerVO {
    private Long id;
    private String name;
    private String phone;
    /** 1 买卖客户 2 租赁客户 */
    private Integer type;
    private String intent;
    private Long agentId;
    private String agentName;
    /** 0 潜在 1 跟进中 2 已成交 3 已流失 */
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    /** 最近跟进时间（无跟进为 null） */
    private LocalDateTime lastFollowTime;
}
