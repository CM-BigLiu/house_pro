package com.housepro.server.dto.req;

import lombok.Data;

/** 管理端登录：{username, password} */
@Data
public class AdminLoginReq {
    private String username;
    private String password;
}
