package com.housepro.server.dto.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 出租房源列表项（含首图、小区名） */
@Data
public class RentListItemVO {
    private Long id;
    private Long unitId;
    private Long communityId;
    private String communityName;
    private String title;
    private String layout;
    private BigDecimal area;
    private String orientation;
    private String floorInfo;
    private BigDecimal rentPrice;
    private String deposit;
    /** 1 整租 2 合租 */
    private Integer rentType;
    private String tags;
    private Integer status;
    private Long agentId;
    private String agentName;
    private String coverImage;
    private LocalDateTime createTime;
}
