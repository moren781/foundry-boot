package com.foundry.framework.security;

import java.util.Date;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.common.exception.user.UserBlockedException;
import com.foundry.common.exception.user.UserDeleteException;
import com.foundry.common.exception.user.UserPasswordRetryLimitExceedException;
import com.foundry.common.utils.IpUtils;
import com.foundry.common.utils.ServletUtils;
import com.foundry.common.utils.http.UserAgentUtils;
import com.foundry.framework.security.service.SysLoginService;
import com.foundry.framework.security.service.SysPasswordService;

/**
 * 自定义认证提供者：复用 SysLoginService 的验证码、重试锁定、状态校验与登录日志逻辑
 *
 * @author itorac
 */
@Component
public class FoundryAuthenticationProvider implements AuthenticationProvider
{
    @Autowired
    private SysLoginService loginService;

    @Autowired
    private FoundryAuthorizationCache authorizationCache;

    @Autowired
    private SysPasswordService passwordService;

    @Autowired
    private LoginRateLimiter loginRateLimiter;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException
    {
        String username = authentication.getName();
        String password = authentication.getCredentials() == null ? "" : authentication.getCredentials().toString();

        String ip = IpUtils.getIpAddr(ServletUtils.getRequest());
        SysUser user;
        try
        {
            loginRateLimiter.check(ip);
            user = loginService.login(username, password);
            loginRateLimiter.clear(ip);
            // 旧版 MD5 密码在登录成功后自动升级为 BCrypt
            passwordService.upgradePasswordIfNeeded(user, password);
        }
        catch (AuthenticationException e)
        {
            loginRateLimiter.recordFailure(ip);
            throw e;
        }
        catch (com.foundry.common.exception.ServiceException e)
        {
            throw new org.springframework.security.authentication.BadCredentialsException(e.getMessage(), e);
        }
        catch (UserBlockedException | UserDeleteException e)
        {
            loginRateLimiter.recordFailure(ip);
            throw new DisabledException(e.getMessage(), e);
        }
        catch (UserPasswordRetryLimitExceedException e)
        {
            loginRateLimiter.recordFailure(ip);
            throw new LockedException(e.getMessage(), e);
        }
        catch (Exception e)
        {
            loginRateLimiter.recordFailure(ip);
            throw new BadCredentialsException(e.getMessage(), e);
        }

        FoundryAuthorizationCache.CachedAuthorities cached = authorizationCache.getAuthorities(user);
        LoginUser loginUser = new LoginUser(user, cached.getPermissions(), cached.getRoles(), user.isAdmin());
        loginUser.setLoginTime(new Date());
        HttpServletRequest request = ServletUtils.getRequest();
        if (request != null)
        {
            loginUser.setLoginIp(IpUtils.getIpAddr(request));
            String userAgent = request.getHeader("User-Agent");
            loginUser.setBrowser(UserAgentUtils.getBrowser(userAgent));
            loginUser.setOs(UserAgentUtils.getOperatingSystem(userAgent));
        }
        if (user.getDept() != null)
        {
            loginUser.setDeptName(user.getDept().getDeptName());
        }
        return new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());
    }

    @Override
    public boolean supports(Class<?> authentication)
    {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
