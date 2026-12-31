package com.foundry.framework.cache;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.Duration;
import java.util.HashSet;
import java.util.Set;
import java.util.Base64;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 多实例模式缓存实现（Redis 共享缓存，仅 cluster 模式启用）
 *
 * @author itorac
 */
@Component
@ConditionalOnProperty(name = "foundry.cluster.mode", havingValue = "cluster")
public class RedisCacheStore implements FoundryCacheStore
{
    private static final String PREFIX = "foundry:cache:";

    private final StringRedisTemplate redisTemplate;

    public RedisCacheStore(StringRedisTemplate redisTemplate)
    {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Object get(String namespace, String key)
    {
        String value = redisTemplate.opsForValue().get(fullKey(namespace, key));
        if (value == null)
        {
            return null;
        }
        // 计数器（原子自增）以纯数字字符串存储，无需反序列化
        if (value.matches("\\d+"))
        {
            return Long.valueOf(value);
        }
        return deserialize(value);
    }

    @Override
    public void put(String namespace, String key, Object value, long ttlSeconds)
    {
        if (value != null)
        {
            redisTemplate.opsForValue().set(fullKey(namespace, key), serialize(value), Duration.ofSeconds(ttlSeconds));
        }
    }

    @Override
    public void remove(String namespace, String key)
    {
        redisTemplate.delete(fullKey(namespace, key));
    }

    @Override
    public void clear(String namespace)
    {
        String pattern = PREFIX + namespace + ":*";
        Set<String> keys = scanKeys(pattern);
        if (!keys.isEmpty())
        {
            redisTemplate.delete(keys);
        }
    }

    @Override
    public Set<String> keys(String namespace)
    {
        String prefix = PREFIX + namespace + ":";
        Set<String> result = new HashSet<>();
        for (String key : scanKeys(prefix + "*"))
        {
            result.add(key.substring(prefix.length()));
        }
        return result;
    }

    @Override
    public long increment(String namespace, String key, long ttlSeconds)
    {
        String fullKey = fullKey(namespace, key);
        Long count = redisTemplate.opsForValue().increment(fullKey);
        if (count != null && count == 1L)
        {
            redisTemplate.expire(fullKey, Duration.ofSeconds(ttlSeconds));
        }
        return count == null ? 1L : count;
    }

    private Set<String> scanKeys(String pattern)
    {
        Set<String> keys = new HashSet<>();
        try (Cursor<String> cursor = redisTemplate.scan(ScanOptions.scanOptions().match(pattern).count(200).build()))
        {
            while (cursor.hasNext())
            {
                keys.add(cursor.next());
            }
        }
        return keys;
    }

    private String fullKey(String namespace, String key)
    {
        return PREFIX + namespace + ":" + key;
    }

    private static String serialize(Object value)
    {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream(); ObjectOutputStream oos = new ObjectOutputStream(bos))
        {
            oos.writeObject(value);
            return Base64.getEncoder().encodeToString(bos.toByteArray());
        }
        catch (Exception e)
        {
            throw new IllegalArgumentException("缓存对象序列化失败: " + value.getClass().getName(), e);
        }
    }

    private static Object deserialize(String value)
    {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(Base64.getDecoder().decode(value));
                ObjectInputStream ois = new ObjectInputStream(bis))
        {
            return ois.readObject();
        }
        catch (Exception e)
        {
            throw new IllegalArgumentException("缓存对象反序列化失败", e);
        }
    }
}
