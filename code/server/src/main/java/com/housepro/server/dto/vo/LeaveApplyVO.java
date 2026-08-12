package com.housepro.server.dto.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 请假申请（含经纪人姓名） */
@Data
public class LeaveApplyVO {
    private Long id;
    private Long agentId;
    private String agentName;
    private String leaveType;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String reason;
    /** 0 待审批 1 已批准 2 已驳回 */
    private Integer status;
    private String auditor;
    private LocalDateTime createTime;
}
