package com.housepro.server.dto.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 钥匙记录（管理端列表用） */
@Data
public class KeyRecordVO {
    private Long id;
    private Integer houseType;
    private Long houseId;
    private String houseTitle;
    private Long agentId;
    private String agentName;
    /** 0 托管 1 借出 2 归还 */
    private Integer action;
    private LocalDateTime actionTime;
    private String remark;
    private LocalDateTime createTime;
}
