package com.foundry.framework.web.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.foundry.common.utils.StringUtils;
import com.foundry.system.domain.SysConfig;
import com.foundry.system.service.ISysConfigService;

/**
 * 后台登录/注册页展示配置
 * <p>复用 sys_config 参数表，键名统一 login.* 前缀；每种语言一个键（如 login.slogan / login.slogan.en），
 * 未配置时按 login.slogan → 内置默认值兜底。能力条目用换行分隔。</p>
 *
 * @author itorac
 */
@Service
public class LoginPageService
{
    /** 默认品牌名 */
    public static final String DEFAULT_BRAND = "Foundry Boot";

    /** 默认页面标题 */
    public static final String DEFAULT_TITLE = "系统登录";

    /** 默认欢迎语 */
    public static final String DEFAULT_WELCOME = "欢迎使用";

    /** 默认标语 */
    public static final String DEFAULT_SLOGAN = "人生来是自由的，却无处不收枷锁的约束";

    /** 默认表单标题 */
    public static final String DEFAULT_FORM_TITLE = "登录：";

    /** 默认用户名占位符 */
    public static final String DEFAULT_USERNAME = "用户名";

    /** 默认密码占位符 */
    public static final String DEFAULT_PASSWORD = "密码";

    /** 默认验证码占位符 */
    public static final String DEFAULT_CAPTCHA = "验证码";

    /** 默认记住我 */
    public static final String DEFAULT_REMEMBER = "记住我";

    /** 默认登录按钮 */
    public static final String DEFAULT_BUTTON = "登录";

    /** 默认能力列表（中文） */
    private static final String DEFAULT_CAPABILITIES = "用户与权限管理：账号、角色、菜单、部门与数据权限的统一管控\n"
            + "通知公告：公告发布与已读状态跟踪\n"
            + "日志与监控：登录、操作日志与服务状态全程可追溯\n"
            + "数据权限：五级数据范围隔离，按部门与角色精细授权\n"
            + "开箱即用：虚拟线程、Druid 连接池与安全加固预置";

    /** 默认能力列表（英文） */
    private static final String DEFAULT_CAPABILITIES_EN = "Users & Permissions: accounts, roles, menus, departments and data scopes\n"
            + "Notices: announcements with read-status tracking\n"
            + "Audit & Monitoring: traceable login logs, operation logs and service metrics\n"
            + "Data Scope: five-level row-level access control by department and role\n"
            + "Ready to Use: virtual threads, Druid pooling and security hardening built in";

    /** 支持配置的字段定义：键后缀、中文默认值、英文默认值、说明 */
    public static final class Field
    {
        public final String key;
        public final String zh;
        public final String en;
        public final String label;

        public Field(String key, String zh, String en, String label)
        {
            this.key = key;
            this.zh = zh;
            this.en = en;
            this.label = label;
        }
    }

    /** 全部可配置项（配置页面循环渲染） */
    public static final List<Field> FIELDS = new ArrayList<Field>();
    static
    {
        FIELDS.add(new Field("title", DEFAULT_TITLE, "Sign In", "页面标题"));
        FIELDS.add(new Field("brand", DEFAULT_BRAND, "Foundry Boot", "品牌名称"));
        FIELDS.add(new Field("welcome", DEFAULT_WELCOME, "Welcome to", "欢迎语"));
        FIELDS.add(new Field("slogan", DEFAULT_SLOGAN, "Man is born free, yet everywhere he is in chains", "心灵标语"));
        FIELDS.add(new Field("formTitle", DEFAULT_FORM_TITLE, "Sign In:", "表单标题"));
        FIELDS.add(new Field("username", DEFAULT_USERNAME, "Username", "用户名占位符"));
        FIELDS.add(new Field("password", DEFAULT_PASSWORD, "Password", "密码占位符"));
        FIELDS.add(new Field("captcha", DEFAULT_CAPTCHA, "Captcha", "验证码占位符"));
        FIELDS.add(new Field("remember", DEFAULT_REMEMBER, "Remember Me", "记住我"));
        FIELDS.add(new Field("button", DEFAULT_BUTTON, "Sign In", "登录按钮"));
        FIELDS.add(new Field("capabilities", DEFAULT_CAPABILITIES, DEFAULT_CAPABILITIES_EN, "能力列表（每行一条）"));
    }

    @Autowired
    private ISysConfigService configService;

    /** 品牌名 */
    public String brand(String lang) { return text("brand", lang); }

    /** 页面标题 */
    public String title(String lang) { return text("title", lang); }

    /** 欢迎语 */
    public String welcome(String lang) { return text("welcome", lang); }

    /** 标语 */
    public String slogan(String lang) { return text("slogan", lang); }

    /** 表单标题 */
    public String formTitle(String lang) { return text("formTitle", lang); }

    /** 用户名占位符 */
    public String username(String lang) { return text("username", lang); }

    /** 密码占位符 */
    public String password(String lang) { return text("password", lang); }

    /** 验证码占位符 */
    public String captcha(String lang) { return text("captcha", lang); }

    /** 记住我 */
    public String remember(String lang) { return text("remember", lang); }

    /** 登录按钮 */
    public String button(String lang) { return text("button", lang); }

    /** 能力列表（按换行拆分，过滤空行） */
    public List<String> capabilities(String lang)
    {
        String value = localized("capabilities", lang);
        if (StringUtils.isEmpty(value))
        {
            value = "en".equalsIgnoreCase(lang) ? DEFAULT_CAPABILITIES_EN : DEFAULT_CAPABILITIES;
        }
        List<String> items = new ArrayList<>();
        for (String line : value.split("\\r?\\n"))
        {
            String item = line.trim();
            if (StringUtils.isNotEmpty(item))
            {
                items.add(item);
            }
        }
        return items.isEmpty() ? Collections.singletonList(DEFAULT_SLOGAN) : items;
    }

    /** 读取单个文案：带语言后缀优先，回退无后缀，再回退默认值 */
    private String text(String suffix, String lang)
    {
        String value = localized("login." + suffix, lang);
        if (StringUtils.isNotEmpty(value))
        {
            return value;
        }
        for (Field f : FIELDS)
        {
            if (f.key.equals(suffix))
            {
                return "en".equalsIgnoreCase(lang) ? f.en : f.zh;
            }
        }
        return "";
    }

    /** 按语言取配置：先取带语言后缀的键，再回退到无后缀键 */
    private String localized(String key, String lang)
    {
        if (StringUtils.isNotEmpty(lang))
        {
            String value = configService.selectConfigByKey(key + "." + lang.toLowerCase());
            if (StringUtils.isNotEmpty(value))
            {
                return value;
            }
        }
        return configService.selectConfigByKey(key);
    }

    /** 读取某字段当前配置值（用于配置页面回显） */
    public String currentValue(String suffix, String lang)
    {
        String value = configService.selectConfigByKey("login." + suffix + "." + lang);
        return value == null ? "" : value;
    }

    /** 保存某字段某语言的配置值（不存在则新增，存在则更新） */
    public void saveValue(String suffix, String lang, String value, String operator)
    {
        String key = "login." + suffix + "." + lang;
        SysConfig existing = findByKey(key);
        if (existing == null)
        {
            SysConfig config = new SysConfig();
            config.setConfigName("登录页-" + suffix + "(" + lang + ")");
            config.setConfigKey(key);
            config.setConfigValue(value == null ? "" : value);
            config.setConfigType("N");
            config.setCreateBy(operator);
            configService.insertConfig(config);
        }
        else
        {
            existing.setConfigValue(value == null ? "" : value);
            existing.setUpdateBy(operator);
            configService.updateConfig(existing);
        }
    }

    /** 按配置键查询完整对象 */
    private SysConfig findByKey(String key)
    {
        for (SysConfig c : configService.selectConfigList(new SysConfig()))
        {
            if (key.equals(c.getConfigKey()))
            {
                return c;
            }
        }
        return null;
    }
}
