package com.wunamor.common.security.domain;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 登录用户信息。
 *
 * <p>JWT 中只保存 userKey 等非敏感字段，完整信息存放在 Redis 的
 * {@code login_tokens:{userKey}} 中，由 Redis TTL 控制登录有效期。
 */
@Data
public class LoginUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 登录态唯一标识，对应 Redis key 后缀 */
    private String token;

    /** 用户 ID */
    private Long userId;

    /** 登录名 */
    private String userName;

    /** 昵称，普通用户可使用，管理员可为空 */
    private String nickName;

    /** 用户身份，对应 UserIdentity.value */
    private Integer identity;

    /** 登录时间 */
    private LocalDateTime loginTime;
}
