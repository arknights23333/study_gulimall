package com.auth.constant;

/**
 * Auth 模块常量
 */
public class AuthServerConstant {

    /** 短信验证码 Redis 缓存前缀 */
    public static final String SMS_CODE_CACHE_PREFIX = "sms:code:";

    /** Session 中存储登录用户的 key */
    public static final String LOGIN_USER = "loginUser";
}
