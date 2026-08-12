package com.housepro.server.dto.req;

import lombok.Data;

import java.math.BigDecimal;

/** 业主委托：{entrustType, communityName, layout, area, expectPrice, contactPhone} */
@Data
public class EntrustReq {
    /** 1 卖房 2 出租 */
    private Integer entrustType;
    private String communityName;
    private String layout;
    private BigDecimal area;
    private BigDecimal expectPrice;
    private String contactPhone;
}
