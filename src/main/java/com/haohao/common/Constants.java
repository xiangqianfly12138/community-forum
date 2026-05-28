package com.haohao.common;

/**
 * 系统常量类
 *
 * @author haohao
 */
public class Constants {

    private Constants() {}

    /** 正常状态 */
    public static final Integer STATUS_NORMAL = 1;
    
    /** 禁用状态 */
    public static final Integer STATUS_DISABLE = 0;

    /** 未删除 */
    public static final Integer NOT_DELETED = 0;

    /** 已删除 */
    public static final Integer DELETED = 1;

    /** 超级管理员角色Key */
    public static final String ROLE_ADMIN = "ROLE_ADMIN";

    /** 版主角色Key */
    public static final String ROLE_MODERATOR = "ROLE_MODERATOR";

    /** 普通用户角色Key */
    public static final String ROLE_USER = "ROLE_USER";

    /** Redis用户信息前缀 */
    public static final String REDIS_USER_PREFIX = "user:";

    /** Redis Token前缀 */
    public static final String REDIS_TOKEN_PREFIX = "token:";

    /** Redis验证码前缀 */
    public static final String REDIS_CAPTCHA_PREFIX = "captcha:";

    /** 默认头像 */
    public static final String DEFAULT_AVATAR = "https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png";

    /** 审核状态-待审核 */
    public static final Integer AUDIT_PENDING = 0;

    /** 审核状态-通过 */
    public static final Integer AUDIT_PASS = 1;

    /** 审核状态-不通过 */
    public static final Integer AUDIT_REJECT = 2;
}
