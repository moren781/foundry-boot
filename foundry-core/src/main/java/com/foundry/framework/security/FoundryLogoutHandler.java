package com.foundry.framework.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Component;
import com.foundry.common.constant.Constants;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.common.utils.AuthUtils;
import com.foundry.common.utils.MessageUtils;
import com.foundry.framework.manager.AsyncManager;
import com.foundry.framework.manager.factory.AsyncFactory;

/**
 * 退出登录处理器：记录退出日志（在 Spring Security 清理上下文前执行）
 *
 * @author itorac
 */
@Component
public class FoundryLogoutHandler implements LogoutHandler
{
    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
    {
        SysUser user = AuthUtils.getSysUser();
        if (user != null)
        {
            String loginName = user.getLoginName();
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(loginName, Constants.LOGOUT, MessageUtils.message("user.logout.success")));
        }
    }
}
