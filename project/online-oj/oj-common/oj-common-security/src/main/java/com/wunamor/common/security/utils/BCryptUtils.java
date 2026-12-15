package com.wunamor.common.security.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码加密工具类。
 *
 * <p>使用 BCrypt 算法生成不可逆的密码哈希，并提供明文与哈希的比对。
 * 注意：BCrypt 只使用密码的前 72 字节，超长部分会被忽略。
 */
public final class BCryptUtils {

    /**
     * 编码器线程安全，复用同一个实例即可。
     */
    private static final PasswordEncoder ENCODER = new BCryptPasswordEncoder();

    private BCryptUtils() {
    }

    /**
     * 生成加密后的密文。
     *
     * @param password 明文密码
     * @return BCrypt 哈希字符串
     */
    public static String encryptPassword(String password) {
        return ENCODER.encode(password);
    }

    /**
     * 判断明文密码与密文是否匹配。
     *
     * @param rawPassword     明文密码
     * @param encodedPassword 加密后的密文
     * @return true 表示匹配
     */
    public static boolean matchesPassword(String rawPassword, String encodedPassword) {
        return ENCODER.matches(rawPassword, encodedPassword);
    }
}
