package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 经纪人 */
@Data
@TableName("agent")
public class Agent {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String phone;
    /** 门店名称 */
    private String storeName;
    /** 职级，如 资深经纪人 */
    private String title;
    /** 信用分（5 分制） */
    private BigDecimal score;
    /** 1 在职 0 离职 */
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
