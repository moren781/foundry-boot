package com.foundry.framework.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.google.code.kaptcha.Constants;
import com.foundry.common.constant.SecurityConstants;
import com.foundry.common.utils.StringUtils;

/**
 * 验证码校验（登录、注册接口调用）
 *
 * @author itorac
 */
@Component
public class CaptchaService
{
    @Value("${foundry.security.captcha-enabled:true}")
    private boolean captchaEnabled;

    public boolean isCaptchaEnabled()
    {
        return captchaEnabled;
    }

    /**
     * 校验验证码：失败时写入请求属性，由 SysLoginService / SysRegisterService 统一处理与记录日志
     */
    public boolean validate(HttpServletRequest request, String validateCode)
    {
        request.removeAttribute(SecurityConstants.CURRENT_CAPTCHA);
        if (!captchaEnabled)
        {
            return true;
        }
        Object obj = request.getSession().getAttribute(Constants.KAPTCHA_SESSION_KEY);
        String code = obj == null ? "" : obj.toString();
        // 验证码清除，防止多次使用
        request.getSession().removeAttribute(Constants.KAPTCHA_SESSION_KEY);
        if (StringUtils.isEmpty(validateCode) || !validateCode.equalsIgnoreCase(code))
        {
            request.setAttribute(SecurityConstants.CURRENT_CAPTCHA, SecurityConstants.CAPTCHA_ERROR);
            return false;
        }
        return true;
    }
}
