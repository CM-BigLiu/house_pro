package com.housepro.server.dto.req;

import lombok.Data;

/** 钥匙登记：{houseType, houseId, action, remark} */
@Data
public class KeyReq {
    /** 1 出售 2 出租 */
    private Integer houseType;
    private Long houseId;
    /** 0 托管 1 借出 2 归还 */
    private Integer action;
    private String remark;
}
