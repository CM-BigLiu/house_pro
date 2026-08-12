package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** ACN 房源协作角色 */
@Data
@TableName("house_role")
public class HouseRole {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 1 出售 2 出租 */
    private Integer houseType;
    private Long houseId;
    private Long agentId;
    /** record/maintain/key/survey/showing/deal */
    private String role;
    /** 分佣比例（%） */
    private BigDecimal commissionPct;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
