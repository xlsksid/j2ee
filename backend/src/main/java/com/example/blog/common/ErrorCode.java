package com.example.blog.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    SUCCESS(0, 200, "success"),
    BAD_REQUEST(40000, 400, "请求参数错误"),
    UNAUTHORIZED(40001, 401, "未登录或登录已过期"),
    FORBIDDEN(40003, 403, "无权限访问"),
    NOT_FOUND(40400, 404, "资源不存在"),
    CONFLICT(40900, 409, "资源已存在或冲突"),
    FAIL(50000, 500, "系统异常");

    private final int code;
    private final int httpStatus;
    private final String message;
}
