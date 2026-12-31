package com.foundry.framework.web.service;

import java.util.Set;
import java.util.TreeSet;
import org.springframework.stereotype.Service;
import com.foundry.common.utils.CacheUtils;

/**
 * 缓存操作处理
 *
 * @author itorac
 */
@Service
public class CacheService
{
    public String[] getCacheNames()
    {
        return CacheUtils.getCacheNames();
    }

    public Set<String> getCacheKeys(String cacheName)
    {
        return new TreeSet<>(CacheUtils.getCacheKeys(cacheName));
    }

    public Object getCacheValue(String cacheName, String cacheKey)
    {
        return CacheUtils.get(cacheName, cacheKey);
    }

    public void clearCacheName(String cacheName)
    {
        CacheUtils.removeAll(cacheName);
    }

    public void clearCacheKey(String cacheName, String cacheKey)
    {
        CacheUtils.remove(cacheName, cacheKey);
    }

    public void clearAll()
    {
        for (String cacheName : getCacheNames())
        {
            CacheUtils.removeAll(cacheName);
        }
    }
}
