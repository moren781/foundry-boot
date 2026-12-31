package com.foundry.framework.security.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.foundry.common.constant.Constants;
import com.foundry.common.constant.SecurityConstants;
import com.foundry.common.constant.UserConstants;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.common.core.domain.model.RegisterBody;
import com.foundry.common.utils.AuthUtils;
import com.foundry.common.utils.DateUtils;
import com.foundry.common.utils.MessageUtils;
import com.foundry.common.utils.ServletUtils;
import com.foundry.common.utils.StringUtils;
import com.foundry.framework.manager.AsyncManager;
import com.foundry.framework.manager.factory.AsyncFactory;
import com.foundry.system.service.ISysUserService;

/**
 * 注册校验方法
 *
 * @author itorac
 */
@Component
public class SysRegisterService
{
    @Autowired
    private ISysUserService userService;

    @Autowired
    private SysPasswordService passwordService;

    /**
     * 注册
     */
    public String register(RegisterBody registerBody)
    {
        String msg = "", loginName = registerBody.getUsername(), password = registerBody.getPassword();
        SysUser user = new SysUser();
        user.setLoginName(loginName);

        if (SecurityConstants.CAPTCHA_ERROR.equals(ServletUtils.getRequest().getAttribute(SecurityConstants.CURRENT_CAPTCHA)))
        {
            msg = "验证码错误";
        }
        else if (StringUtils.isEmpty(loginName))
        {
            msg = "用户名不能为空";
        }
        else if (StringUtils.isEmpty(password))
        {
            msg = "用户密码不能为空";
        }
        else if (password.length() < UserConstants.PASSWORD_MIN_LENGTH
                || password.length() > UserConstants.PASSWORD_MAX_LENGTH)
        {
            msg = "密码长度必须在5到20个字符之间";
        }
        else if (loginName.length() < UserConstants.USERNAME_MIN_LENGTH
                || loginName.length() > UserConstants.USERNAME_MAX_LENGTH)
        {
            msg = "账户长度必须在2到20个字符之间";
        }
        else if (!userService.checkLoginNameUnique(user))
        {
            msg = "保存用户'" + loginName + "'失败，注册账号已存在";
        }
        else
        {
            user.setPwdUpdateDate(DateUtils.getNowDate());
            user.setUserName(loginName);
            user.setSalt(AuthUtils.randomSalt());
            user.setPassword(passwordService.encryptPassword(loginName, password, user.getSalt()));
            boolean regFlag = userService.registerUser(user);
            if (!regFlag)
            {
                msg = "注册失败,请联系系统管理人员";
            }
            else
            {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(loginName, Constants.REGISTER, MessageUtils.message("user.register.success")));
            }
        }
        return msg;
    }
}
