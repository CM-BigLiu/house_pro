package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 请假申请 */
@Data
@TableName("leave_apply")
public class LeaveApply {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long agentId;
    /** 事假/病假/年假/其他 */
    private String leaveType;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String reason;
    /** 0 待审批 1 已批准 2 已驳回 */
    private Integer status;
    /** 审批人用户名 */
    private String auditor;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
