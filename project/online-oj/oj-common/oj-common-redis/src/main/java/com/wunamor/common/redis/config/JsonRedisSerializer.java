package com.wunamor.common.redis.config;

import com.alibaba.fastjson2.JSON;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.SerializationException;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * 基于 Fastjson2 的 Redis JSON 序列化器。
 *
 * <p>写入时把对象转成 JSON 字符串，读取时按指定类型反序列化；
 * null 值序列化为空字节数组，读取空字节数组返回 null。
 *
 * @param <T> 反序列化目标类型
 */
public class JsonRedisSerializer<T> implements RedisSerializer<T> {

    /** 序列化统一使用 UTF-8，避免中文乱码 */
    public static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;

    /** 反序列化目标类型 */
    private final Class<T> clazz;

    /**
     * @param clazz 反序列化目标类型
     */
    public JsonRedisSerializer(Class<T> clazz) {
        this.clazz = clazz;
    }

    /**
     * 将对象序列化成 JSON 字节数组。
     *
     * @param value 待序列化对象
     * @return JSON 字节数组；value 为 null 返回空数组
     * @throws SerializationException 序列化失败时抛出
     */
    @Override
    public byte[] serialize(T value) throws SerializationException {
        if (value == null) {
            return new byte[0];
        }
        return JSON.toJSONString(value).getBytes(DEFAULT_CHARSET);
    }

    /**
     * 将 JSON 字节数组反序列化成目标类型。
     *
     * @param bytes JSON 字节数组
     * @return 反序列化结果；bytes 为空或 null 返回 null
     * @throws SerializationException 反序列化失败时抛出
     */
    @Override
    public T deserialize(byte[] bytes) throws SerializationException {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        String json = new String(bytes, DEFAULT_CHARSET);
        return JSON.parseObject(json, clazz);
    }
}
