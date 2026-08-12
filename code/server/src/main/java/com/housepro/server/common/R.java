package com.housepro.server.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应体：{ "code": 0, "msg": "success", "data": ... }
 * code=0 成功，401 未登录，403 无权限，500 系统异常/业务异常。
 */
@Data
public class R<T> implements Serializable {

    public static final int SUCCESS = 0;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;
    public static final int ERROR = 500;

    private int code;
    private String msg;
    private T data;

    public R() {
    }

    public R(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static <T> R<T> ok() {
        return new R<>(SUCCESS, "success", null);
    }

    public static <T> R<T> ok(T data) {
        return new R<>(SUCCESS, "success", data);
    }

    public static <T> R<T> error(String msg) {
        return new R<>(ERROR, msg, null);
    }

    public static <T> R<T> error(int code, String msg) {
        return new R<>(code, msg, null);
    }
}
