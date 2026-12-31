package com.foundry.framework.cache;

import java.time.Duration;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

/**
 * 单机模式缓存实现（Caffeine 本地内存，零外部依赖）
 *
 * @author itorac
 */
@Component
@ConditionalOnProperty(name = "foundry.cluster.mode", havingValue = "single", matchIfMissing = true)
public class CaffeineCacheStore implements FoundryCacheStore
{
    private final ConcurrentMap<String, Cache<String, Object>> caches = new ConcurrentHashMap<>();

    private final ConcurrentMap<String, Cache<String, AtomicLong>> counters = new ConcurrentHashMap<>();

    @Override
    public Object get(String namespace, String key)
    {
        Object value = caches.computeIfAbsent(namespace, k -> newCache()).getIfPresent(key);
        if (value != null)
        {
            return value;
        }
        Cache<String, AtomicLong> counter = counters.get(namespace);
        return counter == null ? null : counter.getIfPresent(key);
    }

    @Override
    public void put(String namespace, String key, Object value, long ttlSeconds)
    {
        if (value != null)
        {
            caches.computeIfAbsent(namespace, k -> newCache()).put(key, value);
        }
    }

    @Override
    public void remove(String namespace, String key)
    {
        Cache<String, Object> cache = caches.get(namespace);
        if (cache != null)
        {
            cache.invalidate(key);
        }
        Cache<String, AtomicLong> counter = counters.get(namespace);
        if (counter != null)
        {
            counter.invalidate(key);
        }
    }

    @Override
    public void clear(String namespace)
    {
        Cache<String, Object> cache = caches.remove(namespace);
        if (cache != null)
        {
            cache.invalidateAll();
        }
        Cache<String, AtomicLong> counter = counters.remove(namespace);
        if (counter != null)
        {
            counter.invalidateAll();
        }
    }

    @Override
    public Set<String> keys(String namespace)
    {
        Set<String> result = new java.util.HashSet<>();
        Cache<String, Object> cache = caches.get(namespace);
        if (cache != null)
        {
            result.addAll(cache.asMap().keySet());
        }
        Cache<String, AtomicLong> counter = counters.get(namespace);
        if (counter != null)
        {
            result.addAll(counter.asMap().keySet());
        }
        return result;
    }

    @Override
    public long increment(String namespace, String key, long ttlSeconds)
    {
        Cache<String, AtomicLong> cache = counters.computeIfAbsent(namespace, k -> Caffeine.newBuilder()
                .maximumSize(10000)
                .expireAfterWrite(Duration.ofSeconds(ttlSeconds))
                .build());
        return cache.asMap().computeIfAbsent(key, k -> new AtomicLong()).incrementAndGet();
    }

    private Cache<String, Object> newCache()
    {
        return Caffeine.newBuilder().maximumSize(10000).expireAfterWrite(Duration.ofMinutes(30)).build();
    }
}
