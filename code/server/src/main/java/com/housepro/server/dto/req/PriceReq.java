package com.housepro.server.dto.req;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 调价请求：出售用 {totalPrice}，出租用 {rentPrice}（兼容 totalPrice 兜底）。
 */
@Data
public class PriceReq {
    private BigDecimal totalPrice;
    private BigDecimal rentPrice;
}
