package com.foundry.framework.security.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.foundry.common.constant.Constants;
import com.foundry.common.constant.SecurityConstants;
import com.foundry.common.constant.UserConstants;
import com.foundry.common.core.domain.entity.SysRole;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.common.enums.UserStatus;
import com.foundry.common.exception.user.BlackListException;
import com.foundry.common.exception.user.CaptchaException;
import com.foundry.common.exception.user.UserBlockedException;
import com.foundry.common.exception.user.UserDeleteException;
import com.foundry.common.exception.user.UserNotExistsException;
import com.foundry.common.exception.user.UserPasswordNotMatchException;
import com.foundry.common.utils.DateUtils;
import com.foundry.common.utils.IpUtils;
import com.foundry.common.utils.MessageUtils;
import com.foundry.common.utils.ServletUtils;
import com.foundry.common.utils.StringUtils;
import com.foundry.framework.manager.AsyncManager;
import com.foundry.framework.manager.factory.AsyncFactory;
import com.foundry.system.service.ISysConfigService;
import com.foundry.system.service.ISysMenuService;
import com.foundry.system.service.ISysUserService;

/**
 * 登录校验方法
 *
 * @author itorac
 */
@Component
public class SysLoginService
{
    @Autowired
    private SysPasswordService passwordService;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysMenuService menuService;

    @Autowired
    private ISysConfigService configService;

    /**
     * 登录
     */
    public SysUser login(String username, String password)
    {
        // 验证码校验（由登录/注册接口写入请求属性）
        if (SecurityConstants.CAPTCHA_ERROR.equals(ServletUtils.getRequest().getAttribute(SecurityConstants.CURRENT_CAPTCHA)))
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.error")));
            throw new CaptchaException();
        }
        // 用户名或密码为空 错误
        if (StringUtils.isEmpty(username) || StringUtils.isEmpty(password))
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("not.null")));
            throw new UserNotExistsException();
        }
        // 密码如果不在指定范围内 错误
        if (password.length() < UserConstants.PASSWORD_MIN_LENGTH
                || password.length() > UserConstants.PASSWORD_MAX_LENGTH)
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
            throw new UserPasswordNotMatchException();
        }

        // 用户名不在指定范围内 错误
        if (username.length() < UserConstants.USERNAME_MIN_LENGTH
                || username.length() > UserConstants.USERNAME_MAX_LENGTH)
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
            throw new UserPasswordNotMatchException();
        }

        // IP黑名单校验
        String blackStr = configService.selectConfigByKey("sys.login.blackIPList");
        if (IpUtils.isMatchedIp(blackStr, IpUtils.getIpAddr(ServletUtils.getRequest())))
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("login.blocked")));
            throw new BlackListException();
        }

        // 查询用户信息
        SysUser user = userService.selectUserByLoginName(username);

        if (user == null)
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.not.exists")));
            throw new UserNotExistsException();
        }

        if (UserStatus.DELETED.getCode().equals(user.getDelFlag()))
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.delete")));
            throw new UserDeleteException();
        }

        if (UserStatus.DISABLE.getCode().equals(user.getStatus()))
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.blocked")));
            throw new UserBlockedException();
        }

        passwordService.validate(user, password);

        AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_SUCCESS, MessageUtils.message("user.login.success")));
        setRolePermission(user);
        recordLoginInfo(user.getUserId());
        return user;
    }

    /**
     * 设置角色权限
     *
     * @param user 用户信息
     */
    public void setRolePermission(SysUser user)
    {
        List<SysRole> roles = user.getRoles();
        if (roles == null || roles.isEmpty())
        {
            return;
        }
        List<Long> roleIds = new java.util.ArrayList<>();
        for (SysRole role : roles)
        {
            if (StringUtils.equals(role.getStatus(), UserConstants.ROLE_NORMAL) && !role.isAdmin())
            {
                roleIds.add(role.getRoleId());
            }
        }
        // 批量查询角色权限，避免逐角色 N+1 查询
        Map<Long, Set<String>> permMap = menuService.selectPermsByRoleIds(roleIds);
        for (SysRole role : roles)
        {
            if (roleIds.contains(role.getRoleId()))
            {
                role.setPermissions(permMap.getOrDefault(role.getRoleId(), new HashSet<>()));
            }
        }
    }

    /**
     * 记录登录信息
     *
     * @param userId 用户ID
     */
    public void recordLoginInfo(Long userId)
    {
        userService.updateLoginInfo(userId, IpUtils.getIpAddr(ServletUtils.getRequest()), DateUtils.getNowDate());
    }
}
