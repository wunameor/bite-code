package com.wunamor.common.security.web.service;

import com.wunamor.common.redis.service.OjRedisService;
import com.wunamor.common.security.config.JwtProperties;
import com.wunamor.common.security.constant.CacheConstants;
import com.wunamor.common.security.constant.SecurityConstants;
import com.wunamor.common.security.domain.LoginUser;
import com.wunamor.common.security.utils.JwtUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 登录令牌服务。
 *
 * <p>JWT 承载 userKey 等标识，Redis 保存完整 LoginUser 并控制有效期，
 * 管理员和普通用户共用这一套签发、查询、续期和删除逻辑。
 */
public class TokenService {

    /** Redis 登录态操作 */
    private final OjRedisService redisService;

    /** JWT 和登录态有效期配置 */
    private final JwtProperties jwtProperties;

    public TokenService(OjRedisService redisService, JwtProperties jwtProperties) {
        this.redisService = redisService;
        this.jwtProperties = jwtProperties;
    }

    /**
     * 创建登录令牌并写入 Redis 登录态。
     *
     * <p>副作用：向 Redis 写入 {@code login_tokens:{userKey}}。
     *
     * @param loginUser 登录用户，会被写入 userKey 和登录时间
     * @return JWT 令牌
     */
    public String createToken(LoginUser loginUser) {
        String userKey = UUID.randomUUID().toString().replace("-", "");
        loginUser.setToken(userKey);
        if (loginUser.getLoginTime() == null) {
            loginUser.setLoginTime(LocalDateTime.now());
        }
        refreshToken(loginUser);

        // JWT 只放非敏感标识，完整用户信息留在 Redis
        Map<String, Object> claims = new HashMap<>();
        claims.put(SecurityConstants.USER_KEY, userKey);
        claims.put(SecurityConstants.USER_ID, loginUser.getUserId());
            claims.put(SecurityConstants.USER_NAME, loginUser.getUserName());
        claims.put(SecurityConstants.IDENTITY, loginUser.getIdentity());
        return JwtUtils.createToken(claims, jwtProperties.getSecret());
    }

    /**
     * 根据 userKey 查询登录用户。
     *
     * @param userKey JWT 中的登录态标识
     * @return 登录用户；不存在或已过期返回 null
     */
    public LoginUser getLoginUser(String userKey) {
        if (userKey == null || userKey.isEmpty()) {
            return null;
        }
        return redisService.getCacheObject(getTokenKey(userKey), LoginUser.class);
    }

    /**
     * 刷新 Redis 登录态有效期。
     *
     * @param loginUser 登录用户，必须已设置 token
     */
    public void refreshToken(LoginUser loginUser) {
        redisService.setCacheObject(
                getTokenKey(loginUser.getToken()),
                loginUser,
                jwtProperties.getExpireMinutes(),
                TimeUnit.MINUTES
        );
    }

    /**
     * 删除登录态，用于退出登录或强制下线。
     *
     * @param userKey JWT 中的登录态标识
     */
    public void deleteToken(String userKey) {
        if (userKey != null && !userKey.isEmpty()) {
            redisService.deleteObject(getTokenKey(userKey));
        }
    }

    /**
     * 拼接登录态 Redis key。
     *
     * @param userKey 登录态标识
     * @return 完整 Redis key
     */
    private String getTokenKey(String userKey) {
        return CacheConstants.LOGIN_TOKEN_KEY + userKey;
    }
}
