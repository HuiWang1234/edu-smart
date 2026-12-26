package com.smartedu.edusmart.common.exception;

/**
 * 业务异常：code 401 表示登录/鉴权失败，400 表示参数或业务校验失败，403 表示无权限
 */
public class BizException extends RuntimeException {

    private final int code;

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
