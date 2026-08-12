package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 房源状态流水（验真追溯） */
@Data
@TableName("house_status_log")
public class HouseStatusLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 1 出售 2 出租 */
    private Integer houseType;
    private Long houseId;
    /** online / offline / price / survey */
    private String changeType;
    private Integer fromStatus;
    private Integer toStatus;
    /** 操作人用户名 */
    private String operator;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
