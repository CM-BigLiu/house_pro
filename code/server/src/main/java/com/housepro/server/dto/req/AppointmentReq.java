package com.housepro.server.dto.req;

import lombok.Data;

import java.time.LocalDateTime;

/** 创建预约：{houseType, houseId, appointTime, remark} */
@Data
public class AppointmentReq {
    /** 1 出售 2 出租 */
    private Integer houseType;
    private Long houseId;
    /** 格式 yyyy-MM-dd HH:mm:ss */
    private LocalDateTime appointTime;
    private String remark;
}
