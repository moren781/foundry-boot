package com.foundry.framework.config;

import java.util.Locale;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

/**
 * 后台管理多语言解析器
 * <p>优先 ?lang= 与 Cookie/Session 显式选择；登录/注册入口固定默认中文，
 * 进入后台后按浏览器语言 → 区域请求头 → 服务器默认 Locale 自动识别。</p>
 *
 * @author itorac
 */
public class FoundryLocaleResolver implements LocaleResolver
{
    /** 当前请求解析出的语言编码，供控制器/模板读取 */
    public static final String LANG_REQUEST_ATTR = FoundryLocaleResolver.class.getName() + ".LANG";

    /** 后台显式语言选择（Session） */
    public static final String ADMIN_LANG_SESSION_ATTR = FoundryLocaleResolver.class.getName() + ".ADMIN_LANG";

    /** 后台语言偏好 Cookie */
    public static final String LANG_COOKIE = "foundry_lang";

    private final I18nProperties i18nProperties;

    private final LocaleDetectionService localeDetectionService;

    public FoundryLocaleResolver(I18nProperties i18nProperties, LocaleDetectionService localeDetectionService)
    {
        this.i18nProperties = i18nProperties;
        this.localeDetectionService = localeDetectionService;
    }

    @Override
    public Locale resolveLocale(HttpServletRequest request)
    {
        String path = pathWithinApplication(request);
        String lang = resolveAdminLang(request, path);
        request.setAttribute(LANG_REQUEST_ATTR, lang);
        return i18nProperties.toLocale(lang);
    }

    @Override
    public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale)
    {
        String lang = i18nProperties.langOf(locale);
        request.getSession().setAttribute(ADMIN_LANG_SESSION_ATTR, lang);
        request.getSession().setAttribute(SessionLocaleResolver.LOCALE_SESSION_ATTRIBUTE_NAME, locale);
        if (response != null)
        {
            Cookie cookie = new Cookie(LANG_COOKIE, lang);
            String contextPath = request.getContextPath();
            cookie.setPath(contextPath == null || contextPath.isEmpty() ? "/" : contextPath);
            cookie.setMaxAge(365 * 24 * 3600);
            cookie.setHttpOnly(true);
            cookie.setSecure(request.isSecure());
            response.addCookie(cookie);
        }
    }

    /**
     * 后台管理语言：?lang= > Session > Cookie > 浏览器/区域/服务器自动识别
     * <p>登录/注册等未登录入口不参与自动识别，固定使用默认语言（中文），
     * 避免英文浏览器或海外服务器部署时登录页直接变英文；进入后台后再按访问环境自动识别。</p>
     */
    private String resolveAdminLang(HttpServletRequest request, String path)
    {
        String paramLang = request.getParameter("lang");
        if (i18nProperties.isSupported(paramLang))
        {
            String lang = paramLang.toLowerCase(Locale.ROOT);
            request.getSession().setAttribute(ADMIN_LANG_SESSION_ATTR, lang);
            return lang;
        }
        Object sessionLang = request.getSession().getAttribute(ADMIN_LANG_SESSION_ATTR);
        if (sessionLang instanceof String && i18nProperties.isSupported(sessionLang.toString()))
        {
            return sessionLang.toString().toLowerCase(Locale.ROOT);
        }
        Object sessionLocale = request.getSession().getAttribute(SessionLocaleResolver.LOCALE_SESSION_ATTRIBUTE_NAME);
        if (sessionLocale instanceof Locale)
        {
            String lang = i18nProperties.langOf((Locale) sessionLocale);
            if (i18nProperties.isSupported(lang))
            {
                return lang;
            }
        }
        String cookieLang = readLangCookie(request);
        if (cookieLang != null)
        {
            return cookieLang;
        }
        if (isLoginEntry(path))
        {
            return i18nProperties.getDefaultLang();
        }
        return localeDetectionService.detect(request);
    }

    /**
     * 未登录入口页面（登录、注册），这些页面固定默认语言，切换语言仍由 ?lang= 显式控制
     */
    private boolean isLoginEntry(String path)
    {
        return "/manage/login".equals(path) || "/manage/register".equals(path)
                || "/manage/unlock".equals(path) || "/manage".equals(path) || "/manage/".equals(path);
    }

    private String readLangCookie(HttpServletRequest request)
    {
        Cookie[] cookies = request.getCookies();
        if (cookies == null)
        {
            return null;
        }
        for (Cookie cookie : cookies)
        {
            if (LANG_COOKIE.equals(cookie.getName()) && i18nProperties.isSupported(cookie.getValue()))
            {
                return cookie.getValue().toLowerCase(Locale.ROOT);
            }
        }
        return null;
    }

    private String pathWithinApplication(HttpServletRequest request)
    {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath))
        {
            uri = uri.substring(contextPath.length());
        }
        return uri == null || uri.isEmpty() ? "/" : uri;
    }
}
