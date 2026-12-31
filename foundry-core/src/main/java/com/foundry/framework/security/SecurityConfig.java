package com.foundry.framework.security;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.ServletListenerRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.RememberMeServices;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.CompositeSessionAuthenticationStrategy;
import org.springframework.security.web.authentication.session.ConcurrentSessionControlAuthenticationStrategy;
import org.springframework.security.web.authentication.session.RegisterSessionAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import com.foundry.common.utils.StringUtils;
import com.foundry.framework.security.filter.CsrfValidateFilter;
import com.foundry.framework.security.filter.RememberMeSessionFilter;

/**
 * Spring Security 7 配置（Session 会话认证 + 可选 CSRF 校验）
 *
 * @author itorac
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig
{
    @Value("${foundry.security.login-url:/manage/login}")
    private String loginUrl;

    @Value("${foundry.security.max-session:-1}")
    private int maxSession;

    @Value("${foundry.security.remember-me-enabled:true}")
    private boolean rememberMeEnabled;

    @Value("${foundry.security.remember-me-key:}")
    private String rememberMeKey;

    @Value("${foundry.security.remember-me-validity-days:30}")
    private int rememberMeValidityDays;

    @Value("${foundry.security.require-remember-me-key:false}")
    private boolean requireRememberMeKey;

    @Value("${foundry.security.hsts-enabled:false}")
    private boolean hstsEnabled;

    @Value("${csrf.enabled:true}")
    private boolean csrfEnabled;

    @Value("${csrf.whites:/druid}")
    private String csrfWhites;

    @Autowired
    private FoundryAuthenticationProvider authenticationProvider;

    @Autowired
    private FoundryAuthenticationEntryPoint authenticationEntryPoint;

    @Autowired
    private FoundryAccessDeniedHandler accessDeniedHandler;

    @Autowired
    private FoundryLogoutHandler logoutHandler;

    @Autowired
    private FoundryUserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, SessionRegistry sessionRegistry,
            SecurityContextRepository securityContextRepository, RememberMeServices rememberMeServices) throws Exception
    {
        http.csrf(AbstractHttpConfigurer::disable);

        http.headers(headers -> headers
                // 由 Spring ResourceHttpRequestHandler 为带版本号的静态资源设置长缓存；
                // 动态 /manage/** 响应由下方 HeaderWriter 单独设置 no-store，避免敏感数据被缓存
                .cacheControl(cache -> cache.disable())
                .addHeaderWriter((request, response) -> {
                    String uri = request.getRequestURI();
                    // 动态 /manage/** 与 Druid 登录入口禁止浏览器缓存，避免升级登录后仍命中旧的免登录页面
                    if (uri.startsWith("/manage/") || "/druid/index.html".equals(uri) || "/druid/login.html".equals(uri))
                    {
                        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
                        response.setHeader("Pragma", "no-cache");
                    }
                })
                .frameOptions(frame -> frame.sameOrigin())
                .referrerPolicy(referrer -> referrer.policy(
                        org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                .permissionsPolicyHeader(policy -> policy.policy("camera=(), microphone=(), geolocation=()"))
                .httpStrictTransportSecurity(hsts -> {
                    if (hstsEnabled)
                    {
                        hsts.includeSubDomains(true).maxAgeInSeconds(31536000);
                    }
                    else
                    {
                        hsts.disable();
                    }
                }));

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(
                        "/favicon.ico", "/manage/favicon.ico", "/foundry.png**",
                        "/vendor/**", "/vue/**", "/foundry/**", "/img/**",
                        "/druid/**", "/error", "/actuator/health",
                        "/manage/captcha/**", "/manage/login", "/manage/register", "/manage/unauth")
                .permitAll()
                .anyRequest().authenticated());

        http.formLogin(AbstractHttpConfigurer::disable);
        http.httpBasic(AbstractHttpConfigurer::disable);

        http.securityContext(context -> context.securityContextRepository(securityContextRepository));

        http.sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                .sessionFixation(fixation -> fixation.changeSessionId())
                .maximumSessions(maxSession > 0 ? maxSession : -1)
                .maxSessionsPreventsLogin(false)
                .expiredUrl(loginUrl + "?kickout=1")
                .sessionRegistry(sessionRegistry));

        http.logout(logout -> logout
                .logoutRequestMatcher(request -> "/manage/logout".equals(request.getServletPath())
                        && "POST".equalsIgnoreCase(request.getMethod()))
                .addLogoutHandler(logoutHandler)
                .logoutSuccessUrl(loginUrl)
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID", "SESSION", "remember-me"));

        if (rememberMeEnabled)
        {
            http.rememberMe(remember -> remember.rememberMeServices(rememberMeServices));
        }

        http.exceptionHandling(exception -> exception
                .authenticationEntryPoint(authenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler));

        if (csrfEnabled)
        {
            List<String> whites = StringUtils.str2List(csrfWhites, ",");
            http.addFilterBefore(new CsrfValidateFilter(whites), AuthorizationFilter.class);
        }

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager()
    {
        return new ProviderManager(List.of(authenticationProvider));
    }

    @Bean
    public SecurityContextRepository securityContextRepository()
    {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public SessionAuthenticationStrategy sessionAuthenticationStrategy(SessionRegistry sessionRegistry)
    {
        List<SessionAuthenticationStrategy> delegates = new ArrayList<>();
        ConcurrentSessionControlAuthenticationStrategy concurrent = new ConcurrentSessionControlAuthenticationStrategy(sessionRegistry);
        concurrent.setMaximumSessions(maxSession > 0 ? maxSession : -1);
        concurrent.setExceptionIfMaximumExceeded(false);
        delegates.add(concurrent);
        delegates.add(new ChangeSessionIdAuthenticationStrategy());
        delegates.add(new RegisterSessionAuthenticationStrategy(sessionRegistry));
        return new CompositeSessionAuthenticationStrategy(delegates);
    }

    @Bean
    public RememberMeServices rememberMeServices()
    {
        if (requireRememberMeKey && StringUtils.isEmpty(rememberMeKey))
        {
            throw new IllegalStateException("生产环境必须配置 foundry.security.remember-me-key（FOUNDRY_REMEMBER_ME_KEY）");
        }
        String key = StringUtils.isNotEmpty(rememberMeKey) ? rememberMeKey : UUID.randomUUID().toString();
        TokenBasedRememberMeServices services = new TokenBasedRememberMeServices(key, userDetailsService);
        services.setParameter("rememberMe");
        services.setCookieName("remember-me");
        services.setTokenValiditySeconds(rememberMeValidityDays * 24 * 3600);
        return services;
    }

    @Bean
    public ServletListenerRegistrationBean<HttpSessionEventPublisher> httpSessionEventPublisher()
    {
        return new ServletListenerRegistrationBean<>(new HttpSessionEventPublisher());
    }
}
