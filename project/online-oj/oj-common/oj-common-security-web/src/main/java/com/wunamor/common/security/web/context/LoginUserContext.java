package com.wunamor.common.security.web.context;

import com.wunamor.common.security.domain.LoginUser;

/**
 * 当前请求的登录用户上下文。
 *
 * <p>由拦截器在请求开始时写入，请求结束时清理，避免线程复用导致用户串号。
 */
public final class LoginUserContext {

    /** 当前线程绑定的登录用户 */
    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private LoginUserContext() {
    }

    /**
     * 保存当前请求的登录用户。
     *
     * @param loginUser 登录用户
     */
    public static void set(LoginUser loginUser) {
        HOLDER.set(loginUser);
    }

    /**
     * 获取当前请求的登录用户。
     *
     * @return 登录用户；未登录返回 null
     */
    public static LoginUser getLoginUser() {
        return HOLDER.get();
    }

    /**
     * 获取当前请求的用户 ID。
     *
     * @return 用户 ID；未登录返回 null
     */
    public static Long getUserId() {
        LoginUser loginUser = HOLDER.get();
        return loginUser == null ? null : loginUser.getUserId();
    }

    /**
     * 清理当前线程的登录用户，必须在请求结束时调用。
     */
    public static void clear() {
        HOLDER.remove();
    }
}
