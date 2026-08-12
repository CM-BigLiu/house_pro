package com.housepro.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** 考勤（唯一键 agent_id + work_date，每人每天一条） */
@Data
@TableName("attendance")
public class Attendance {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long agentId;
    /** 考勤日期 */
    private LocalDate workDate;
    /** 上班打卡时间 */
    private LocalDateTime checkIn;
    /** 下班打卡时间 */
    private LocalDateTime checkOut;
    /** 0 正常 1 迟到 2 早退 3 旷工 4 请假 5 休息 */
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
