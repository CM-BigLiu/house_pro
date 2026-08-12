package com.housepro.server.common;

import lombok.Getter;

/**
 * 业务异常：由全局异常处理器转为统一响应体。
 * 默认 code=500；未登录 401、无权限 403 场景可显式指定 code。
 */
@Getter
public class BizException extends RuntimeException {

    private final int code;

    public BizException(String msg) {
        this(R.ERROR, msg);
    }

    public BizException(int code, String msg) {
        super(msg);
        this.code = code;
    }
}
