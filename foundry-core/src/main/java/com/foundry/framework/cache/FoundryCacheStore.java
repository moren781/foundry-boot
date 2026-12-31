package com.foundry.framework.cache;

import java.util.Set;

/**
 * 缓存存储抽象：single 模式使用本地 Caffeine，cluster 模式使用 Redis 共享缓存
 *
 * @author itorac
 */
public interface FoundryCacheStore
{
    Object get(String namespace, String key);

    void put(String namespace, String key, Object value, long ttlSeconds);

    void remove(String namespace, String key);

    void clear(String namespace);

    Set<String> keys(String namespace);

    /** 原子自增（用于登录失败计数与 IP 限流），返回自增后的值 */
    long increment(String namespace, String key, long ttlSeconds);
}
