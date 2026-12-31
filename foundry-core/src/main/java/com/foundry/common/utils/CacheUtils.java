package com.foundry.common.utils;

import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.foundry.framework.cache.FoundryCacheStore;

/**
 * 本地/分布式缓存工具类（委托给 FoundryCacheStore，按部署模式自动选择 Caffeine 或 Redis）
 *
 * @author itorac
 */
@Component
public class CacheUtils
{
    private static final String SYS_CACHE = "sys-cache";

    private static FoundryCacheStore cacheStore;

    @Autowired
    public CacheUtils(FoundryCacheStore cacheStore)
    {
        CacheUtils.cacheStore = cacheStore;
    }

    private static FoundryCacheStore store()
    {
        if (cacheStore == null)
        {
            throw new IllegalStateException("CacheUtils 尚未由 Spring 容器初始化");
        }
        return cacheStore;
    }

    /**
     * 供非 Spring 环境（如纯单元测试）显式设置缓存存储
     */
    public static void setCacheStore(FoundryCacheStore store)
    {
        CacheUtils.cacheStore = store;
    }

    public static Object get(String key)
    {
        return get(SYS_CACHE, key);
    }

    public static Object get(String key, Object defaultValue)
    {
        Object value = get(key);
        return value != null ? value : defaultValue;
    }

    public static void put(String key, Object value)
    {
        put(SYS_CACHE, key, value);
    }

    public static void remove(String key)
    {
        remove(SYS_CACHE, key);
    }

    public static Object get(String cacheName, String key)
    {
        return store().get(cacheName, key);
    }

    public static Object get(String cacheName, String key, Object defaultValue)
    {
        Object value = get(cacheName, key);
        return value != null ? value : defaultValue;
    }

    public static void put(String cacheName, String key, Object value)
    {
        store().put(cacheName, key, value, 1800);
    }

    public static void remove(String cacheName, String key)
    {
        store().remove(cacheName, key);
    }

    public static void removeAll(String cacheName)
    {
        store().clear(cacheName);
    }

    public static void removeByKeys(Set<String> keys)
    {
        removeByKeys(SYS_CACHE, keys);
    }

    public static void removeByKeys(String cacheName, Set<String> keys)
    {
        for (String key : keys)
        {
            remove(cacheName, key);
        }
    }

    public static Set<String> getCacheKeys(String cacheName)
    {
        return store().keys(cacheName);
    }

    public static String[] getCacheNames()
    {
        // 缓存命名空间由具体业务按需创建，监控页面展示已使用的命名空间
        return new String[] { SYS_CACHE, "sys-config", "sys-dict", "authz", "login:retry", "login:ip", "ip:location" };
    }
}
