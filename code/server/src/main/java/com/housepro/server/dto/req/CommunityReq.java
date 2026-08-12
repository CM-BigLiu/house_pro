package com.housepro.server.dto.req;

import lombok.Data;

import java.math.BigDecimal;

/** 管理端新增小区：{bizcircleId, name, address, buildYear, avgPrice, lng, lat} */
@Data
public class CommunityReq {
    private Long bizcircleId;
    private String name;
    private String address;
    private String buildYear;
    private BigDecimal avgPrice;
    private BigDecimal lng;
    private BigDecimal lat;
}
