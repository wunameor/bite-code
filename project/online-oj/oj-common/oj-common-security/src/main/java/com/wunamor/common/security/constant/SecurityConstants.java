package com.wunamor.common.security.constant;

/**
 * 认证请求头和 JWT claims 常量。
 */
public final class SecurityConstants {

    /** 请求头名称 */
    public static final String AUTHENTICATION = "Authorization";

    /** Bearer 令牌前缀，注意末尾带空格 */
    public static final String PREFIX = "Bearer ";

    /** JWT 中的用户唯一标识 key，用于查询 Redis 登录态 */
    public static final String USER_KEY = "user_key";

    /** JWT 中的用户 ID */
    public static final String USER_ID = "user_id";

    /** JWT 中的用户名 */
    public static final String USER_NAME = "user_name";

    /** JWT 中的用户身份 */
    public static final String IDENTITY = "identity";

    private SecurityConstants() {
    }
}
