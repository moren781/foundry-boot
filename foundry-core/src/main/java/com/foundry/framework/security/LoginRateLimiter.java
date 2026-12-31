package com.foundry.framework.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.foundry.common.exception.ServiceException;
import com.foundry.framework.cache.FoundryCacheStore;

/**
 * 单 IP 登录失败限流（10 分钟窗口，单机内存 / 多实例 Redis 共享，防暴力破解）
 *
 * @author itorac
 */
@Component
public class LoginRateLimiter
{
    private static final String NAMESPACE = "login:ip";
    private static final long WINDOW_SECONDS = 600;

    @Value("${foundry.security.login-max-attempts-per-ip:30}")
    private int maxAttempts;

    @Autowired
    private FoundryCacheStore cacheStore;

    public void check(String ip)
    {
        if (ip == null)
        {
            return;
        }
        Object cached = cacheStore.get(NAMESPACE, ip);
        if (cached instanceof Number && ((Number) cached).longValue() >= maxAttempts)
        {
            throw new ServiceException("登录尝试过于频繁，请 10 分钟后再试");
        }
    }

    public void recordFailure(String ip)
    {
        if (ip != null)
        {
            cacheStore.increment(NAMESPACE, ip, WINDOW_SECONDS);
        }
    }

    public void clear(String ip)
    {
        if (ip != null)
        {
            cacheStore.remove(NAMESPACE, ip);
        }
    }
}
