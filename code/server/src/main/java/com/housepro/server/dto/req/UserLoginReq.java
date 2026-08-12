package com.housepro.server.dto.req;

import lombok.Data;

/** C 端登录：{phone, password} */
@Data
public class UserLoginReq {
    private String phone;
    private String password;
}
