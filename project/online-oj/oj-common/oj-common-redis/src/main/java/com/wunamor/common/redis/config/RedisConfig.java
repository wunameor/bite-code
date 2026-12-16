package com.wunamor.common.redis.config;

import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.cache.annotation.CachingConfigurerSupport;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis 配置。
 *
 * <p>配置 RedisTemplate 的序列化方式：key 和 Hash key 使用字符串，
 * value 和 Hash value 使用 Fastjson2 JSON 序列化器。
 * 必须排在 Boot 的 RedisAutoConfiguration 之前，保证这里提供的
 * redisTemplate 优先生效。
 */
@Configuration
@AutoConfigureBefore(RedisAutoConfiguration.class)
public class RedisConfig extends CachingConfigurerSupport {

    /**
     * 创建 RedisTemplate。
     *
     * @param connectionFactory Redis 连接工厂，由 Boot 自动配置提供
     * @return 配置好字符串 key 和 JSON value 序列化的模板
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        // value 和 Hash value 共用同一个 JSON 序列化器
        JsonRedisSerializer<Object> serializer = new JsonRedisSerializer<>(Object.class);

        // key 和 Hash key 使用字符串，方便在 redis-cli 中直接查看
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(serializer);
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(serializer);
        template.afterPropertiesSet();
        return template;
    }
}
