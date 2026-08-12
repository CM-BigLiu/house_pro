package com.housepro.server.dto.req;

import lombok.Data;

/**
 * 通用状态请求：{status, remark?}
 * 复用于：房源上下架(0/1)、委托跟进(0/1/2)、实勘审核(1/2)、考勤标记(0/3/5，remark 可选)。
 */
@Data
public class StatusReq {
    private Integer status;
    /** 考勤标记等场景的可选备注 */
    private String remark;
}
