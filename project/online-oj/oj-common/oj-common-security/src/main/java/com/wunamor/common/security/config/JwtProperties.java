package com.wunamor.common.security.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT 配置。
 *
 * <p>对应 Nacos 的 {@code oj-security.yaml}：
 * <pre>
 * jwt:
 *   secret: 至少 32 个字符的随机字符串
 *   expire-minutes: 720
 * </pre>
 */
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /** 签名密钥，HS256 至少需要 32 个字符，禁止提交真实值到仓库 */
    private String secret;

    /** 登录态在 Redis 中的有效期，单位分钟 */
    private long expireMinutes = 720L;

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public long getExpireMinutes() {
        return expireMinutes;
    }

    public void setExpireMinutes(long expireMinutes) {
        this.expireMinutes = expireMinutes;
    }
}
