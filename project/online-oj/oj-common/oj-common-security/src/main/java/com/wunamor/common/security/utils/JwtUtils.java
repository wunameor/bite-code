package com.wunamor.common.security.utils;

import com.wunamor.common.security.constant.SecurityConstants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * JWT 工具类。
 *
 * <p>JWT 只负责签名校验和承载非敏感标识，登录过期时间由 Redis 控制，
 * 因此这里不设置 JWT 的 exp，避免 Redis 续期后 JWT 已过期。
 */
public final class JwtUtils {

    /** HS256 对密钥长度的最低要求 */
    private static final int MIN_SECRET_LENGTH = 32;

    private JwtUtils() {
    }

    /**
     * 生成 JWT。
     *
     * @param claims 非敏感声明
     * @param secret 签名密钥，至少 32 个字符
     * @return 紧凑格式 JWT
     */
    public static String createToken(Map<String, Object> claims, String secret) {
        SecretKey key = buildKey(secret);
        return Jwts.builder()
                .setClaims(claims)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 解析并校验 JWT 签名。
     *
     * @param token  JWT
     * @param secret 签名密钥
     * @return JWT 声明
     * @throws io.jsonwebtoken.JwtException 签名不合法、格式错误等
     */
    public static Claims parseToken(String token, String secret) {
        SecretKey key = buildKey(secret);
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 从 JWT 声明中获取登录态 key。
     *
     * @param claims JWT 声明
     * @return 登录态 key；不存在返回 null
     */
    public static String getUserKey(Claims claims) {
        Object value = claims.get(SecurityConstants.USER_KEY);
        return value == null ? null : String.valueOf(value);
    }

    /**
     * 从 JWT 声明中获取用户 ID。
     *
     * @param claims JWT 声明
     * @return 用户 ID；不存在返回 null
     */
    public static Long getUserId(Claims claims) {
        Object value = claims.get(SecurityConstants.USER_ID);
        if (value instanceof Number number) {
            return number.longValue();
        }
        return value == null ? null : Long.valueOf(String.valueOf(value));
    }

    /**
     * 从 JWT 声明中获取用户名。
     *
     * @param claims JWT 声明
     * @return 用户名；不存在返回 null
     */
    public static String getUserName(Claims claims) {
        Object value = claims.get(SecurityConstants.USER_NAME);
        return value == null ? null : String.valueOf(value);
    }

    /**
     * 从 JWT 声明中获取用户身份。
     *
     * @param claims JWT 声明
     * @return 身份值；不存在返回 null
     */
    public static Integer getIdentity(Claims claims) {
        Object value = claims.get(SecurityConstants.IDENTITY);
        if (value instanceof Number number) {
            return number.intValue();
        }
        return value == null ? null : Integer.valueOf(String.valueOf(value));
    }

    /**
     * 构建 HS256 密钥。
     *
     * @param secret 密钥字符串
     * @return HMAC 密钥
     */
    private static SecretKey buildKey(String secret) {
        if (secret == null || secret.length() < MIN_SECRET_LENGTH) {
            throw new IllegalArgumentException("jwt.secret 至少需要 " + MIN_SECRET_LENGTH + " 个字符");
        }
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
}
