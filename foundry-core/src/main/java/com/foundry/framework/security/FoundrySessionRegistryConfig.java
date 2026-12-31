package com.foundry.framework.security;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.security.SpringSessionBackedSessionRegistry;

/**
 * 会话注册表：single 模式内存实现，cluster 模式由 Redis 共享实现
 *
 * @author itorac
 */
@Configuration
public class FoundrySessionRegistryConfig
{
    @Bean
    @ConditionalOnProperty(name = "foundry.cluster.mode", havingValue = "single", matchIfMissing = true)
    public SessionRegistry sessionRegistry()
    {
        return new SessionRegistryImpl();
    }

    @Bean
    @ConditionalOnProperty(name = "foundry.cluster.mode", havingValue = "cluster")
    public SessionRegistry clusterSessionRegistry(FindByIndexNameSessionRepository<?> sessionRepository)
    {
        return new SpringSessionBackedSessionRegistry<>(sessionRepository);
    }
}
