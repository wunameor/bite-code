package com.wunamor.common.security.constant;

/**
 * 登录态缓存常量。
 */
public final class CacheConstants {

    /** 登录态默认有效期，单位分钟 */
    public static final long EXPIRATION = 720L;

    /** 登录态缓存 key 前缀，完整 key 为 login_tokens:{userKey} */
    public static final String LOGIN_TOKEN_KEY = "login_tokens:";

    private CacheConstants() {
    }
}
