package com.haohao.common;

import lombok.Getter;

/**
 * 响应状态码枚举
 *
 * @author haohao
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    ERROR(500, "操作失败"),

    // 认证相关 401-410
    UNAUTHORIZED(401, "未授权，请先登录"),
    TOKEN_EXPIRED(402, "Token已过期"),
    TOKEN_INVALID(403, "Token无效"),
    ACCESS_DENIED(405, "权限不足"),
    ACCOUNT_DISABLED(406, "账号已被禁用"),
    ACCOUNT_LOCKED(407, "账号已被锁定"),
    ACCOUNT_NOT_EXIST(408, "账号不存在"),
    PASSWORD_ERROR(409, "密码错误"),
    LOGIN_FAILED(410, "登录失败"),

    // 参数相关 411-420
    PARAM_ERROR(411, "参数错误"),
    PARAM_MISSING(412, "参数缺失"),
    PARAM_TYPE_ERROR(413, "参数类型错误"),
    PARAM_VALID_ERROR(414, "参数校验失败"),

    // 业务相关 421-450
    USER_EXIST(421, "用户名已存在"),
    EMAIL_EXIST(422, "邮箱已被注册"),
    PHONE_EXIST(423, "手机号已被注册"),
    DATA_NOT_EXIST(424, "数据不存在"),
    DATA_EXIST(425, "数据已存在"),
    OPERATION_FAILED(426, "操作失败"),

    // 系统相关 500+
    SYSTEM_ERROR(500, "系统错误"),
    SERVICE_UNAVAILABLE(503, "服务不可用");

    private final Integer code;
    private final String msg;

    ResultCode(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
