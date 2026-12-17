package com.wunamor.common.security.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户身份。
 *
 * <p>管理员和普通用户共用登录链路，只在身份值上区分。
 */
@Getter
@AllArgsConstructor
public enum UserIdentity {

    /** 普通用户 */
    ORDINARY(0, "普通用户"),

    /** 后台管理员 */
    ADMIN(1, "管理员");

    /** 存入 JWT 和 Redis 的身份值 */
    private final Integer value;

    /** 身份说明 */
    private final String desc;
}
