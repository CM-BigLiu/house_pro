package com.housepro.server.dto.req;

import lombok.Data;

/** C 端注册：{phone, password, nickname} */
@Data
public class RegisterReq {
    private String phone;
    private String password;
    private String nickname;
}
