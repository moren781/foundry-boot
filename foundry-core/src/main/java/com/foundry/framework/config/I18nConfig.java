package com.foundry.framework.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

/**
 * 多语言资源与 Locale 解析配置
 * <p>后台管理支持 /manage/** 下的 ?lang= 切换与浏览器/区域自动识别。</p>
 *
 * @author itorac
 */
@Configuration
public class I18nConfig implements WebMvcConfigurer
{
    @Bean
    public LocaleResolver localeResolver(I18nProperties i18nProperties, LocaleDetectionService localeDetectionService)
    {
        return new FoundryLocaleResolver(i18nProperties, localeDetectionService);
    }

    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor()
    {
        LocaleChangeInterceptor lci = new LocaleChangeInterceptor();
        lci.setParamName("lang");
        return lci;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry)
    {
        // 后台管理接受 ?lang= 切换语言
        registry.addInterceptor(localeChangeInterceptor()).addPathPatterns("/manage/**");
    }
}
