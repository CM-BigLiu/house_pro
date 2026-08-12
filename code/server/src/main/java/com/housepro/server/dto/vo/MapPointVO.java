package com.housepro.server.dto.vo;

import lombok.Data;

import java.math.BigDecimal;

/** 地图找房点位：按商圈聚合 {bizcircleId, name, lng, lat, count, avgPrice} */
@Data
public class MapPointVO {
    private Long bizcircleId;
    private String name;
    private BigDecimal lng;
    private BigDecimal lat;
    private Long count;
    /** 出售为平均总价（元），出租为平均租金（元/月） */
    private BigDecimal avgPrice;
}
