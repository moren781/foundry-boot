package com.foundry.common.utils;

import java.security.SecureRandom;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.framework.security.LoginUser;

/**
 * 当前登录用户与认证上下文工具类（Spring Security）
 *
 * @author itorac
 */
public class AuthUtils
{
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public static Authentication getAuthentication()
    {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    public static LoginUser getLoginUser()
    {
        Authentication authentication = getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser)
        {
            return (LoginUser) authentication.getPrincipal();
        }
        return null;
    }

    public static SysUser getSysUser()
    {
        LoginUser loginUser = getLoginUser();
        return loginUser == null ? null : loginUser.getUser();
    }

    /**
     * 更新当前会话中的用户信息（如个人资料、密码修改后）
     */
    public static void setSysUser(SysUser user)
    {
        LoginUser loginUser = getLoginUser();
        if (loginUser != null && user != null)
        {
            loginUser.setUser(user);
            if (user.getDept() != null)
            {
                loginUser.setDeptName(user.getDept().getDeptName());
            }
        }
    }

    public static Long getUserId()
    {
        SysUser user = getSysUser();
        return user == null ? null : user.getUserId();
    }

    public static String getLoginName()
    {
        SysUser user = getSysUser();
        return user == null ? null : user.getLoginName();
    }

    public static String getIp()
    {
        HttpServletRequest request = currentRequest();
        return request == null ? "unknown" : IpUtils.getIpAddr(request);
    }

    public static String getSessionId()
    {
        HttpServletRequest request = currentRequest();
        if (request == null)
        {
            return null;
        }
        HttpSession session = request.getSession(false);
        return session == null ? null : session.getId();
    }

    public static void logout()
    {
        SecurityContextHolder.clearContext();
        HttpServletRequest request = currentRequest();
        if (request != null)
        {
            HttpSession session = request.getSession(false);
            if (session != null)
            {
                session.invalidate();
            }
        }
    }

    /**
     * 是否为管理员
     */
    public static boolean isAdmin()
    {
        return isAdmin(getUserId());
    }

    /**
     * 是否为管理员
     */
    public static boolean isAdmin(Long userId)
    {
        return userId != null && 1L == userId;
    }

    /**
     * 生成随机盐（3 字节十六进制，共 6 位）
     */
    public static String randomSalt()
    {
        byte[] bytes = new byte[3];
        SECURE_RANDOM.nextBytes(bytes);
        StringBuilder sb = new StringBuilder(6);
        for (byte b : bytes)
        {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static HttpServletRequest currentRequest()
    {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof org.springframework.web.context.request.ServletRequestAttributes)
        {
            return ((org.springframework.web.context.request.ServletRequestAttributes) attributes).getRequest();
        }
        return null;
    }
}
