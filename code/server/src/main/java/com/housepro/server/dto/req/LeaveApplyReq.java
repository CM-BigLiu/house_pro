package com.housepro.server.dto.req;

import lombok.Data;

import java.time.LocalDateTime;

/** 申请请假：{leaveType, startTime, endTime, reason} */
@Data
public class LeaveApplyReq {
    /** 事假/病假/年假/其他 */
    private String leaveType;
    /** 格式 yyyy-MM-dd HH:mm:ss */
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String reason;
}
