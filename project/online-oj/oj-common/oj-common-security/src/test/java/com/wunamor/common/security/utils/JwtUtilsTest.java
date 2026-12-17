package com.wunamor.common.security.utils;

import com.wunamor.common.security.constant.SecurityConstants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JwtUtils 单元测试，不依赖 Redis。
 */
class JwtUtilsTest {

    /** 测试用密钥，至少 32 个字符 */
    private static final String SECRET = "test-secret-key-for-jwt-utils-0123456789";

    /**
     * 验证生成的 JWT 可以解析，并且保留全部登录标识。
     */
    @Test
    void createAndParseToken() {
        Map<String, Object> claims = new HashMap<>();
        claims.put(SecurityConstants.USER_KEY, "userKey123");
        claims.put(SecurityConstants.USER_ID, 100L);
        claims.put(SecurityConstants.USER_NAME, "admin");
        claims.put(SecurityConstants.IDENTITY, 1);

        String token = JwtUtils.createToken(claims, SECRET);
        Claims parsed = JwtUtils.parseToken(token, SECRET);

        assertEquals("userKey123", JwtUtils.getUserKey(parsed));
        assertEquals(100L, JwtUtils.getUserId(parsed));
        assertEquals("admin", JwtUtils.getUserName(parsed));
        assertEquals(1, JwtUtils.getIdentity(parsed));
        // 登录过期时间由 Redis 控制，JWT 不设置 exp
        assertEquals(null, parsed.getExpiration());
    }

    /**
     * 验证密钥不足 32 个字符时拒绝签发和解析。
     */
    @Test
    void rejectWeakSecret() {
        Map<String, Object> claims = Map.of(SecurityConstants.USER_KEY, "userKey123");
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> JwtUtils.createToken(claims, "too-short"));
        assertTrue(error.getMessage().contains("32"));
        assertThrows(IllegalArgumentException.class, () -> JwtUtils.parseToken("any.token.value", "too-short"));
    }

    /**
     * 验证被篡改的 JWT 无法通过签名校验。
     */
    @Test
    void rejectTamperedToken() {
        String token = JwtUtils.createToken(Map.of(SecurityConstants.USER_KEY, "userKey123"), SECRET);
        String tampered = token.substring(0, token.length() - 2) + "xx";
        assertThrows(JwtException.class, () -> JwtUtils.parseToken(tampered, SECRET));
    }

    /**
     * 验证 JWT 中不存在的声明返回 null。
     */
    @Test
    void missingClaimsReturnNull() {
        // 至少保留一个非空声明，避免生成空载荷 JWT
        String token = JwtUtils.createToken(Map.of("other", "value"), SECRET);
        Claims claims = JwtUtils.parseToken(token, SECRET);
        assertEquals(null, JwtUtils.getUserKey(claims));
        assertEquals(null, JwtUtils.getUserId(claims));
        assertEquals(null, JwtUtils.getUserName(claims));
        assertEquals(null, JwtUtils.getIdentity(claims));
    }
}
