package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 钥匙记录 */
@Data
@TableName("key_record")
public class KeyRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 1 出售 2 出租 */
    private Integer houseType;
    private Long houseId;
    private Long agentId;
    /** 0 托管 1 借出 2 归还 */
    private Integer action;
    private LocalDateTime actionTime;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
