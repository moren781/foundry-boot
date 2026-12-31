package com.foundry.web.controller.system;

import lombok.extern.slf4j.Slf4j;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.foundry.common.core.controller.BaseController;
import com.foundry.common.core.domain.AjaxResult;
import com.foundry.common.core.domain.model.RegisterBody;
import com.foundry.common.utils.StringUtils;
import com.foundry.framework.security.CaptchaService;
import com.foundry.framework.security.service.SysRegisterService;
import com.foundry.framework.web.service.I18nHelper;
import com.foundry.framework.web.service.LoginPageService;
import com.foundry.system.service.ISysConfigService;

/**
 * 注册验证
 *
 * @author itorac
 */
@Slf4j
@Controller
@RequestMapping("/manage")
public class SysRegisterController extends BaseController
{
    @Value("${foundry.security.captcha-enabled:true}")
    private boolean captchaEnabled;

    @Value("${foundry.security.captcha-type:math}")
    private String captchaType;

    @Autowired
    private SysRegisterService registerService;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private LoginPageService loginPageService;

    @Autowired
    private I18nHelper i18nHelper;

    @Autowired
    private CaptchaService captchaService;

    @GetMapping("/register")
    public String register(ModelMap mmap)
    {
        mmap.put("captchaEnabled", captchaEnabled);
        mmap.put("captchaType", captchaType);
        if (captchaEnabled)
        {
            mmap.put("captchaUrl", "/manage/captcha/captchaImage?type=" + captchaType + "&t=" + System.currentTimeMillis());
        }
        String lang = i18nHelper.lang();
        mmap.put("loginTitle", loginPageService.title(lang));
        mmap.put("loginBrand", loginPageService.brand(lang));
        mmap.put("loginWelcome", loginPageService.welcome(lang));
        mmap.put("loginSlogan", loginPageService.slogan(lang));
        mmap.put("loginCapabilities", loginPageService.capabilities(lang));
        return "register";
    }

    @PostMapping("/register")
    @ResponseBody
    public AjaxResult ajaxRegister(RegisterBody registerBody, HttpServletRequest request)
    {
        if (!("true".equals(configService.selectConfigByKey("sys.account.registerUser"))))
        {
            return error("当前系统没有开启注册功能！");
        }
        captchaService.validate(request, registerBody.getValidateCode());
        String msg = registerService.register(registerBody);
        return StringUtils.isEmpty(msg) ? success() : error(msg);
    }
}
