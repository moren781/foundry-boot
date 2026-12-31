package com.foundry.framework.security;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import com.foundry.common.exception.ServiceException;
import com.foundry.framework.cache.CaffeineCacheStore;

class LoginRateLimiterTest
{
    @Test
    void blocksAfterMaxFailures()
    {
        LoginRateLimiter limiter = new LoginRateLimiter();
        ReflectionTestUtils.setField(limiter, "cacheStore", new CaffeineCacheStore());
        ReflectionTestUtils.setField(limiter, "maxAttempts", 3);

        for (int i = 0; i < 3; i++)
        {
            assertDoesNotThrow(() -> limiter.check("10.0.0.1"));
            limiter.recordFailure("10.0.0.1");
        }
        assertThrows(ServiceException.class, () -> limiter.check("10.0.0.1"));
        assertDoesNotThrow(() -> limiter.check("10.0.0.2"));

        limiter.clear("10.0.0.1");
        assertDoesNotThrow(() -> limiter.check("10.0.0.1"));
    }
}
