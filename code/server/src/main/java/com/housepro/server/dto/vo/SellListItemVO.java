package com.housepro.server.dto.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 出售房源列表项（含首图、小区名） */
@Data
public class SellListItemVO {
    private Long id;
    private Long unitId;
    private Long communityId;
    private String communityName;
    private String title;
    private String layout;
    private BigDecimal area;
    private String orientation;
    private String floorInfo;
    private BigDecimal totalPrice;
    private BigDecimal unitPrice;
    private String decoration;
    private String tags;
    /** 0 下架 1 上架（C 端列表恒为 1，管理端列表用） */
    private Integer status;
    private Long agentId;
    private String agentName;
    /** 首图 URL */
    private String coverImage;
    private LocalDateTime createTime;
}
