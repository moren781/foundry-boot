package com.foundry.framework.config;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

/**
 * 区域/浏览器语言自动识别
 * <p>识别顺序：浏览器 Accept-Language → 代理/网关国家地区请求头 → 服务器默认 Locale（美国服务器通常为 en，中国服务器为 zh）→ 配置的默认语言。</p>
 *
 * @author itorac
 */
@Component
public class LocaleDetectionService
{
    /** 中文使用地区 */
    private static final List<String> CHINESE_REGIONS = java.util.Arrays.asList("CN", "HK", "MO", "TW");

    /** 英语使用地区 */
    private static final List<String> ENGLISH_REGIONS = java.util.Arrays.asList("US", "GB", "UK", "AU", "CA", "NZ", "IE", "ZA");

    /** 可读取的国家/地区请求头（Cloudflare、AWS CloudFront、自定义网关） */
    private static final String[] REGION_HEADERS = { "CF-IPCountry", "CloudFront-Viewer-Country", "X-Country-Code", "X-Region-Code" };

    private final I18nProperties i18nProperties;

    public LocaleDetectionService(I18nProperties i18nProperties)
    {
        this.i18nProperties = i18nProperties;
    }

    /**
     * 自动识别语言编码（仅返回已配置支持的语言）
     */
    public String detect(HttpServletRequest request)
    {
        String lang = detectFromAcceptLanguage(request.getHeader("Accept-Language"));
        if (lang != null)
        {
            return lang;
        }
        lang = detectFromRegion(request);
        if (lang != null)
        {
            return lang;
        }
        lang = detectFromServerDefault();
        if (lang != null)
        {
            return lang;
        }
        return i18nProperties.getDefaultLang();
    }

    /**
     * 解析浏览器 Accept-Language（按 q 权重优先，仅取已支持语言）
     */
    private String detectFromAcceptLanguage(String header)
    {
        if (header == null || header.trim().isEmpty())
        {
            return null;
        }
        List<LangWeight> candidates = new ArrayList<>();
        String[] parts = header.split(",");
        for (String part : parts)
        {
            String[] segments = part.trim().split(";");
            String tag = segments[0].trim();
            if (tag.isEmpty())
            {
                continue;
            }
            double q = 1.0d;
            for (int i = 1; i < segments.length; i++)
            {
                String seg = segments[i].trim();
                if (seg.startsWith("q="))
                {
                    try
                    {
                        q = Double.parseDouble(seg.substring(2));
                    }
                    catch (NumberFormatException ignored)
                    {
                        q = 0d;
                    }
                }
            }
            String language = tag.replace('_', '-').split("-")[0].toLowerCase(Locale.ROOT);
            String mapped = mapLanguage(language);
            if (mapped != null)
            {
                candidates.add(new LangWeight(mapped, q));
            }
        }
        if (candidates.isEmpty())
        {
            return null;
        }
        candidates.sort(Comparator.comparingDouble((LangWeight w) -> w.weight).reversed());
        return candidates.get(0).lang;
    }

    private String mapLanguage(String language)
    {
        if ("zh".equals(language) && i18nProperties.isSupported("zh"))
        {
            return "zh";
        }
        if ("en".equals(language) && i18nProperties.isSupported("en"))
        {
            return "en";
        }
        if (i18nProperties.isSupported(language))
        {
            return i18nProperties.getOption(language).getCode();
        }
        return null;
    }

    /**
     * 读取网关/代理传入的国家地区代码（如 Cloudflare CF-IPCountry）
     */
    private String detectFromRegion(HttpServletRequest request)
    {
        String country = null;
        for (String header : REGION_HEADERS)
        {
            String value = request.getHeader(header);
            if (value != null && !value.trim().isEmpty() && !"XX".equalsIgnoreCase(value.trim()))
            {
                country = value.trim().toUpperCase(Locale.ROOT);
                break;
            }
        }
        if (country == null)
        {
            return null;
        }
        Map<String, String> configured = i18nProperties.getRegionLanguages();
        if (configured != null && !configured.isEmpty())
        {
            String lang = configured.get(country);
            if (lang != null && i18nProperties.isSupported(lang))
            {
                return i18nProperties.getOption(lang).getCode();
            }
        }
        if (CHINESE_REGIONS.contains(country) && i18nProperties.isSupported("zh"))
        {
            return "zh";
        }
        if (ENGLISH_REGIONS.contains(country) && i18nProperties.isSupported("en"))
        {
            return "en";
        }
        return null;
    }

    /**
     * 服务器所在区域默认语言：优先配置 server-default-lang，否则读取 JVM 默认 Locale（操作系统区域）
     */
    private String detectFromServerDefault()
    {
        String configured = i18nProperties.getServerDefaultLang();
        if (configured != null && !configured.trim().isEmpty() && i18nProperties.isSupported(configured.trim()))
        {
            return i18nProperties.getOption(configured.trim()).getCode();
        }
        String language = Locale.getDefault().getLanguage();
        if (language != null && i18nProperties.isSupported(language))
        {
            return i18nProperties.getOption(language).getCode();
        }
        return null;
    }

    private static class LangWeight
    {
        private final String lang;
        private final double weight;

        private LangWeight(String lang, double weight)
        {
            this.lang = lang;
            this.weight = weight;
        }
    }
}
