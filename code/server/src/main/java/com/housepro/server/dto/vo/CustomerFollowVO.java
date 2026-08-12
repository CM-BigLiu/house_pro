package com.housepro.server.dto.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 客户跟进记录（含经纪人姓名） */
@Data
public class CustomerFollowVO {
    private Long id;
    private Long customerId;
    private Long agentId;
    private String agentName;
    private String content;
    private LocalDateTime createTime;
}
