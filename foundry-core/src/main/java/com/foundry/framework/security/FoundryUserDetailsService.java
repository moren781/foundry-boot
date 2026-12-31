package com.foundry.framework.security;

import java.util.Date;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.common.enums.UserStatus;
import com.foundry.common.utils.IpUtils;
import com.foundry.common.utils.ServletUtils;
import com.foundry.common.utils.http.UserAgentUtils;
import com.foundry.system.service.ISysUserService;

/**
 * RememberMe 自动登录时加载用户信息
 *
 * @author itorac
 */
@Service
public class FoundryUserDetailsService implements UserDetailsService
{
    @Autowired
    private ISysUserService userService;

    @Autowired
    private FoundryAuthorizationCache authorizationCache;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
    {
        SysUser user = userService.selectUserByLoginName(username);
        if (user == null)
        {
            throw new UsernameNotFoundException("用户不存在");
        }
        if (UserStatus.DELETED.getCode().equals(user.getDelFlag())
                || UserStatus.DISABLE.getCode().equals(user.getStatus()))
        {
            throw new UsernameNotFoundException("用户已停用或删除");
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
        return loginUser;
    }
}
