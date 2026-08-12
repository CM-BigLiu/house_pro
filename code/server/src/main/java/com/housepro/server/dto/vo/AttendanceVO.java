package com.housepro.server.dto.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** 考勤记录（含经纪人姓名） */
@Data
public class AttendanceVO {
    private Long id;
    private Long agentId;
    private String agentName;
    /** 格式 yyyy-MM-dd */
    private LocalDate workDate;
    private LocalDateTime checkIn;
    private LocalDateTime checkOut;
    /** 0 正常 1 迟到 2 早退 3 旷工 4 请假 5 休息 */
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
}
