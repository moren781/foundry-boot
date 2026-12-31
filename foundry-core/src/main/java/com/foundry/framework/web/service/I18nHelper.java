package com.foundry.framework.web.service;

import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import com.foundry.framework.config.I18nProperties;
import com.foundry.framework.config.I18nProperties.LocaleOption;

/**
 * 后台多语言辅助工具（模板与控制器中读取当前语言信息）
 *
 * @author itorac
 */
@Component("i18n")
public class I18nHelper
{
    @Autowired
    private I18nProperties i18nProperties;

    /** 当前语言编码 */
    public String lang()
    {
        Locale locale = LocaleContextHolder.getLocale();
        return i18nProperties.langOf(locale);
    }

    /** 当前语言 BCP47 标签（html lang） */
    public String tag()
    {
        return tag(lang());
    }

    public String tag(String lang)
    {
        LocaleOption option = i18nProperties.getOption(lang);
        return option != null && option.getTag() != null ? option.getTag() : i18nProperties.getDefaultOption().getTag();
    }

    /** 支持的语言列表（语言切换器循环用） */
    public List<LocaleOption> locales()
    {
        return i18nProperties.getLocales();
    }

    /** 当前语言配置 */
    public LocaleOption current()
    {
        LocaleOption option = i18nProperties.getOption(lang());
        return option == null ? i18nProperties.getDefaultOption() : option;
    }
}
