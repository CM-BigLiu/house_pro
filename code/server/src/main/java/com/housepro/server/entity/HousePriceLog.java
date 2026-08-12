package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 调价历史（出售为总价，出租为租金） */
@Data
@TableName("house_price_log")
public class HousePriceLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 1 出售 2 出租 */
    private Integer houseType;
    private Long houseId;
    private BigDecimal oldPrice;
    private BigDecimal newPrice;
    /** 操作人用户名 */
    private String createdBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
