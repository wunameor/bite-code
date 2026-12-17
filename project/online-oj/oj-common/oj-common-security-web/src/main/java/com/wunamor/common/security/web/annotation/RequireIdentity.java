package com.wunamor.common.security.web.annotation;

import com.wunamor.common.security.enums.UserIdentity;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记接口或控制器需要的用户身份。
 *
 * <p>未标注的接口默认只要求已登录；标注后在登录校验通过后额外校验身份。
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireIdentity {

    /**
     * 允许访问的用户身份。
     *
     * @return 身份枚举
     */
    UserIdentity value();
}
