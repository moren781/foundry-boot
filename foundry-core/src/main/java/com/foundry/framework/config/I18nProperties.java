package com.foundry.framework.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import lombok.Data;

/**
 * 多语言配置（语言列表、Locale 标签）
 * <p>新增语言只需在 application.yml 的 foundry.i18n.locales 中增加一项，
 * 并补充对应 messages_xx.properties，无需改动代码。</p>
 *
 * @author itorac
 */
@Data
@Component
@ConfigurationProperties(prefix = "foundry.i18n")
public class I18nProperties
{
    /** 默认语言编码（中文） */
    private String defaultLang = "zh";

    /** 支持的语言列表，第一项建议为默认语言 */
    private List<LocaleOption> locales = new ArrayList<>();

    /** 服务器区域默认语言（可选，如 us 服务器填 en、中国服务器填 zh；为空时读取 JVM/操作系统默认 Locale） */
    private String serverDefaultLang;

    /** 国家和地区代码到语言的映射（可选覆盖，如 US: en、CN: zh；未配置时使用内置列表） */
    private Map<String, String> regionLanguages = new LinkedHashMap<>();

    /**
     * 单个语言配置
     */
    @Data
    public static class LocaleOption
    {
        /** 语言编码（zh/en/ja...） */
        private String code;

        /** BCP 47 标签（zh-CN/en-US/ja-JP），用于 html lang 与 hreflang */
        private String tag;

        /** 语言切换器显示名称（简体中文 / English） */
        private String label;
    }

    /**
     * 根据语言编码获取配置
     */
    public LocaleOption getOption(String lang)
    {
        if (lang == null || locales == null)
        {
            return null;
        }
        for (LocaleOption option : locales)
        {
            if (lang.equalsIgnoreCase(option.getCode()))
            {
                return option;
            }
        }
        return null;
    }

    /**
     * 默认语言配置
     */
    public LocaleOption getDefaultOption()
    {
        LocaleOption option = getOption(defaultLang);
        if (option != null)
        {
            return option;
        }
        LocaleOption fallback = new LocaleOption();
        fallback.setCode(defaultLang == null ? "zh" : defaultLang);
        fallback.setTag("zh-CN");
        fallback.setLabel("简体中文");
        return fallback;
    }

    /**
     * 是否支持某语言编码
     */
    public boolean isSupported(String lang)
    {
        return getOption(lang) != null;
    }

    /**
     * 是否默认语言
     */
    public boolean isDefault(String lang)
    {
        return lang == null || lang.equalsIgnoreCase(defaultLang);
    }

    /**
     * 根据 Locale 反查语言编码
     */
    public String langOf(Locale locale)
    {
        if (locale != null && locales != null)
        {
            String tag = locale.toLanguageTag();
            for (LocaleOption option : locales)
            {
                if (tag.equalsIgnoreCase(option.getTag()) || option.getCode().equalsIgnoreCase(locale.getLanguage()))
                {
                    return option.getCode();
                }
            }
        }
        return defaultLang;
    }

    /**
     * 按语言编码生成 Locale
     */
    public Locale toLocale(String lang)
    {
        LocaleOption option = getOption(lang);
        if (option == null || option.getTag() == null)
        {
            return Locale.SIMPLIFIED_CHINESE;
        }
        return Locale.forLanguageTag(option.getTag());
    }

    /**
     * 非默认语言列表（后台语言页签用）
     */
    public List<LocaleOption> getExtraLocales()
    {
        List<LocaleOption> extra = new ArrayList<>();
        if (locales != null)
        {
            for (LocaleOption option : locales)
            {
                if (!isDefault(option.getCode()))
                {
                    extra.add(option);
                }
            }
        }
        return extra;
    }
}
