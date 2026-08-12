package com.housepro.server.dto.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 我的收藏列表项 */
@Data
public class FavoriteVO {
    private Long id;
    /** 1 出售 2 出租 */
    private Integer houseType;
    private Long houseId;
    private String title;
    private String communityName;
    private String layout;
    private BigDecimal area;
    /** 出售为总价（元），出租为租金（元/月） */
    private BigDecimal price;
    private String coverImage;
    private LocalDateTime createTime;
}
