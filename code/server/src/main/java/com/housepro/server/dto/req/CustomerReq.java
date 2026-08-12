package com.housepro.server.dto.req;

import lombok.Data;

/** 客户新增/修改：{name, phone, type, intent?, agentId, remark?}，修改时还可带 status 流转 */
@Data
public class CustomerReq {
    private String name;
    private String phone;
    /** 1 买卖客户 2 租赁客户 */
    private Integer type;
    private String intent;
    /** 归属经纪人 agent.id */
    private Long agentId;
    /** 仅修改时生效：0 潜在 1 跟进中 2 已成交 3 已流失 */
    private Integer status;
    private String remark;
}
