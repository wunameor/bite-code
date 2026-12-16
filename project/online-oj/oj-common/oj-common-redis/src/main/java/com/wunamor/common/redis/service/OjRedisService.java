package com.wunamor.common.redis.service;

import com.alibaba.fastjson2.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Redis 通用操作封装。
 *
 * <p>同一个类内按 key、对象/String、List、Hash 用注释分块，
 * 业务服务通过注入本类使用常用缓存操作，不直接依赖 RedisTemplate。
 */
@Component
public class OjRedisService {

    /** 底层 Redis 模板，序列化方式由 RedisConfig 配置 */
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    //************************ 操作key ***************************

    /**
     * 判断 key 是否存在。
     *
     * @param key Redis 键
     * @return true 存在，false 不存在
     */
    public Boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }

    /**
     * 设置 key 的有效时间，单位秒。
     *
     * @param key     Redis 键
     * @param timeout 超时时间，单位秒
     * @return true 设置成功，false 设置失败
     */
    public boolean expire(final String key, final long timeout) {
        return expire(key, timeout, TimeUnit.SECONDS);
    }

    /**
     * 设置 key 的有效时间。
     *
     * @param key     Redis 键
     * @param timeout 超时时间
     * @param unit    时间单位
     * @return true 设置成功，false 设置失败
     */
    public boolean expire(final String key, final long timeout, final TimeUnit unit) {
        return Boolean.TRUE.equals(redisTemplate.expire(key, timeout, unit));
    }

    /**
     * 删除单个对象。
     *
     * @param key Redis 键
     * @return true 删除成功，false 删除失败
     */
    public boolean deleteObject(final String key) {
        return Boolean.TRUE.equals(redisTemplate.delete(key));
    }

    //************************ 操作String类型 ***************************

    /**
     * 缓存基本的对象，例如 Integer、String、实体类等。
     *
     * @param key   缓存的键值
     * @param value 缓存的值
     * @param <T>   值类型
     */
    public <T> void setCacheObject(final String key, final T value) {
        redisTemplate.opsForValue().set(key, value);
    }

    /**
     * 缓存基本的对象并设置过期时间。
     *
     * @param key      缓存的键值
     * @param value    缓存的值
     * @param timeout  时间
     * @param timeUnit 时间颗粒度
     * @param <T>      值类型
     */
    public <T> void setCacheObject(final String key, final T value,
                                   final Long timeout, final TimeUnit timeUnit) {
        redisTemplate.opsForValue().set(key, value, timeout, timeUnit);
    }

    /**
     * 获取缓存的基本对象。
     *
     * @param key   缓存键值
     * @param clazz 结果对象类型
     * @param <T>   结果泛型
     * @return 缓存值；key 不存在返回 null
     */
    @SuppressWarnings("unchecked")
    public <T> T getCacheObject(final String key, final Class<T> clazz) {
        ValueOperations<String, Object> operation = redisTemplate.opsForValue();
        Object value = operation.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof String) {
            return (T) value;
        }
        return JSON.parseObject(String.valueOf(value), clazz);
    }

    //************************ 操作list结构 ***************************

    /**
     * 获取 List 中存储数据的数量。
     *
     * @param key Redis 键
     * @return 元素数量
     */
    public Long getListSize(final String key) {
        return redisTemplate.opsForList().size(key);
    }

    /**
     * 获取 List 中指定范围的数据。
     *
     * @param key   Redis 键
     * @param start 起始下标
     * @param end   结束下标，-1 表示最后一个
     * @param clazz 元素类型
     * @param <T>   元素泛型
     * @return 指定范围的数据；范围为空返回 null
     */
    public <T> List<T> getCacheListByRange(final String key, long start,
                                          long end, Class<T> clazz) {
        List<Object> range = redisTemplate.opsForList().range(key, start, end);
        if (CollectionUtils.isEmpty(range)) {
            return null;
        }
        return JSON.parseArray(JSON.toJSONString(range), clazz);
    }

    /**
     * 从 List 右侧批量插入数据。
     *
     * @param key    Redis 键
     * @param values 待插入数据
     * @param <T>    元素类型
     * @return 插入后 List 的长度
     */
    public <T> Long rightPushAll(final String key, Collection<T> values) {
        // 展开成数组，避免 Collection 被当成单个元素写入 List
        return redisTemplate.opsForList().rightPushAll(key, values.toArray());
    }

    /**
     * 从 List 左侧插入单条数据。
     *
     * @param key   Redis 键
     * @param value 待插入数据
     * @param <T>   元素类型
     * @return 插入后 List 的长度
     */
    public <T> Long leftPushForList(final String key, T value) {
        return redisTemplate.opsForList().leftPush(key, value);
    }

    /**
     * 从 List 中删除指定数据，只删除一次。
     *
     * @param key   Redis 键
     * @param value 待删除数据
     * @param <T>   元素类型
     * @return 实际删除的数量
     */
    public <T> Long removeForList(final String key, T value) {
        return redisTemplate.opsForList().remove(key, 1L, value);
    }

    //************************ 操作Hash类型 ***************************

    /**
     * 获取 Hash 中指定字段的值。
     *
     * @param key   Redis 键
     * @param hKey  Hash 字段名
     * @param clazz 结果对象类型
     * @param <T>   结果泛型
     * @return 字段值；字段不存在返回 null
     */
    public <T> T getCacheMapValue(final String key, final String hKey, Class<T> clazz) {
        Object cacheMapValue = redisTemplate.opsForHash().get(key, hKey);
        if (cacheMapValue != null) {
            // 字符串、数字等标量反序列化后已经是目标类型，直接返回
            if (clazz.isInstance(cacheMapValue)) {
                return clazz.cast(cacheMapValue);
            }
            return JSON.parseObject(String.valueOf(cacheMapValue), clazz);
        }
        return null;
    }

    /**
     * 获取 Hash 中多个字段的值。
     *
     * @param key   Redis 键
     * @param hKeys Hash 字段集合
     * @param clazz 结果对象类型
     * @param <T>   结果泛型
     * @return 字段值集合，顺序与传入字段一致
     */
    public <T> List<T> getMultiCacheMapValue(final String key,
                                            final Collection<String> hKeys, Class<T> clazz) {
        List<Object> list = redisTemplate.<String, Object>opsForHash().multiGet(key, hKeys);
        List<T> result = new ArrayList<>();
        for (Object item : list) {
            if (item == null) {
                result.add(null);
            } else if (clazz.isInstance(item)) {
                // 标量已经是目标类型，直接转换
                result.add(clazz.cast(item));
            } else {
                result.add(JSON.parseObject(JSON.toJSONString(item), clazz));
            }
        }
        return result;
    }

    /**
     * 往 Hash 中存入单个字段。
     *
     * @param key   Redis 键
     * @param hKey  Hash 字段名
     * @param value 字段值
     * @param <T>   值类型
     */
    public <T> void setCacheMapValue(final String key, final String hKey, final T value) {
        redisTemplate.opsForHash().put(key, hKey, value);
    }

    /**
     * 缓存整个 Map。
     *
     * @param key     Redis 键
     * @param dataMap 待缓存的 Map，为 null 时不操作
     * @param <K>     字段类型
     * @param <T>     值类型
     */
    public <K, T> void setCacheMap(final String key, final Map<K, T> dataMap) {
        if (dataMap != null) {
            redisTemplate.opsForHash().putAll(key, dataMap);
        }
    }

    /**
     * 删除 Hash 中的指定字段。
     *
     * @param key  Redis 键
     * @param hKey Hash 字段名
     * @return 实际删除的字段数量
     */
    public Long deleteCacheMapValue(final String key, final String hKey) {
        return redisTemplate.opsForHash().delete(key, hKey);
    }
}
