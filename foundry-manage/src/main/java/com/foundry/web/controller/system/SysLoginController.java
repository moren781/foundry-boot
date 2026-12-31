package com.foundry.web.controller.system;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.RememberMeServices;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.foundry.common.core.controller.BaseController;
import com.foundry.common.core.domain.AjaxResult;
import com.foundry.common.core.domain.model.LoginBody;
import com.foundry.common.constant.SecurityConstants;
import com.foundry.common.core.text.Convert;
import com.foundry.common.utils.ServletUtils;
import com.foundry.common.utils.StringUtils;
import com.foundry.framework.security.CaptchaService;
import com.foundry.framework.web.service.ConfigService;
import com.foundry.framework.web.service.I18nHelper;
import com.foundry.framework.web.service.LoginPageService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 登录验证（Spring Security Session 认证）
 *
 * @author itorac
 */
@Slf4j
@Controller
@RequestMapping("/manage")
public class SysLoginController extends BaseController
{
    @Value("${foundry.security.remember-me-enabled:true}")
    private boolean rememberMe;

    @Value("${foundry.security.captcha-enabled:true}")
    private boolean captchaEnabled;

    @Value("${foundry.security.captcha-type:math}")
    private String captchaType;

    @Autowired
    private ConfigService configService;

    @Autowired
    private LoginPageService loginPageService;

    @Autowired
    private I18nHelper i18nHelper;

    @Autowired
    private CaptchaService captchaService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private SessionAuthenticationStrategy sessionAuthenticationStrategy;

    @Autowired
    private SecurityContextRepository securityContextRepository;

    @Autowired
    private RememberMeServices rememberMeServices;

    @GetMapping("/login")
    public String login(HttpServletRequest request, HttpServletResponse response, ModelMap mmap)
    {
        // 如果是Ajax请求，返回Json字符串。
        if (ServletUtils.isAjaxRequest(request))
        {
            return ServletUtils.renderString(response, "{\"code\":\"1\",\"msg\":\"未登录或登录超时。请重新登录\"}");
        }
        // 是否开启记住我
        mmap.put("isRemembered", rememberMe);
        // 是否开启用户注册
        mmap.put("isAllowRegister", Convert.toBool(configService.getKey("sys.account.registerUser"), false));
        // 验证码配置
        mmap.put("captchaEnabled", captchaEnabled);
        mmap.put("captchaType", captchaType);
        if (captchaEnabled)
        {
            // 服务端生成首张验证码地址，让浏览器与 JS/CSS 并行加载，避免等 Vue 挂载后才请求
            mmap.put("captchaUrl", "/manage/captcha/captchaImage?type=" + captchaType + "&t=" + System.currentTimeMillis());
        }
        // 登录页文案（后台「登录页配置」维护）
        String lang = i18nHelper.lang();
        mmap.put("loginTitle", loginPageService.title(lang));
        mmap.put("loginBrand", loginPageService.brand(lang));
        mmap.put("loginWelcome", loginPageService.welcome(lang));
        mmap.put("loginSlogan", loginPageService.slogan(lang));
        mmap.put("loginFormTitle", loginPageService.formTitle(lang));
        mmap.put("loginUsername", loginPageService.username(lang));
        mmap.put("loginPassword", loginPageService.password(lang));
        mmap.put("loginCaptcha", loginPageService.captcha(lang));
        mmap.put("loginRemember", loginPageService.remember(lang));
        mmap.put("loginButton", loginPageService.button(lang));
        mmap.put("loginCapabilities", loginPageService.capabilities(lang));
        return "login";
    }

    @PostMapping("/login")
    @ResponseBody
    public AjaxResult ajaxLogin(LoginBody loginBody, HttpServletRequest request, HttpServletResponse response)
    {
        // 验证码校验（失败信息写入请求属性，由 SysLoginService 统一抛出并记录登录日志）
        captchaService.validate(request, loginBody.getValidateCode());
        try
        {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginBody.getUsername(), loginBody.getPassword()));
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            // 会话固定防护、并发会话控制（单设备踢人）与 SessionRegistry 注册
            sessionAuthenticationStrategy.onAuthentication(authentication, request, response);
            securityContextRepository.saveContext(context, request, response);
            // 记住我
            if (Boolean.TRUE.equals(loginBody.getRememberMe()) && rememberMe && rememberMeServices != null)
            {
                rememberMeServices.loginSuccess(request, response, authentication);
            }
            // 预置 CSRF 令牌，开启 CSRF 校验时页面可直接携带
            request.getSession().setAttribute(SecurityConstants.CSRF_TOKEN, ServletUtils.generateToken());
            return success();
        }
        catch (AuthenticationException e)
        {
            SecurityContextHolder.clearContext();
            String msg = "用户或密码错误";
            if (StringUtils.isNotEmpty(e.getMessage()))
            {
                msg = e.getMessage();
            }
            return error(msg);
        }
    }

    @GetMapping("/unauth")
    public String unauth()
    {
        return "error/unauth";
    }
}
