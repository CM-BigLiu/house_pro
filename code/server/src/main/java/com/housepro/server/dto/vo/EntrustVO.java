package com.housepro.server.dto.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 委托单（管理端列表用，含委托人信息） */
@Data
public class EntrustVO {
    private Long id;
    private Long userId;
    /** 1 卖房 2 出租 */
    private Integer entrustType;
    private String communityName;
    private String layout;
    private BigDecimal area;
    private BigDecimal expectPrice;
    private String contactPhone;
    /** 0 待跟进 1 跟进中 2 已完成 */
    private Integer status;
    private LocalDateTime createTime;

    private String userPhone;
    private String userNickname;
}
