package com.foundry.framework.security;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.common.enums.UserStatus;

/**
 * Spring Security 登录用户主体（包装 SysUser 与权限集合）
 *
 * @author itorac
 */
public class LoginUser implements UserDetails, Serializable
{
    private static final long serialVersionUID = 1L;

    private SysUser user;

    private Set<String> permissions;

    private Set<String> roles;

    private boolean admin;

    /** 登录元信息（用于在线用户展示） */
    private String loginIp;

    private String browser;

    private String os;

    private String deptName;

    private Date loginTime;

    @JsonIgnore
    private transient List<GrantedAuthority> authorityList;

    public LoginUser()
    {
    }

    public LoginUser(SysUser user, Set<String> permissions, Set<String> roles, boolean admin)
    {
        this.user = user;
        this.permissions = permissions;
        this.roles = roles;
        this.admin = admin;
        if (user != null && user.getDept() != null)
        {
            this.deptName = user.getDept().getDeptName();
        }
    }

    public SysUser getUser()
    {
        return user;
    }

    public void setUser(SysUser user)
    {
        this.user = user;
    }

    public Set<String> getPermissions()
    {
        return permissions;
    }

    public void setPermissions(Set<String> permissions)
    {
        this.permissions = permissions;
    }

    public Set<String> getRoles()
    {
        return roles;
    }

    public void setRoles(Set<String> roles)
    {
        this.roles = roles;
    }

    public boolean isAdmin()
    {
        return admin;
    }

    public void setAdmin(boolean admin)
    {
        this.admin = admin;
    }

    public String getLoginIp()
    {
        return loginIp;
    }

    public void setLoginIp(String loginIp)
    {
        this.loginIp = loginIp;
    }

    public String getBrowser()
    {
        return browser;
    }

    public void setBrowser(String browser)
    {
        this.browser = browser;
    }

    public String getOs()
    {
        return os;
    }

    public void setOs(String os)
    {
        this.os = os;
    }

    public String getDeptName()
    {
        return deptName;
    }

    public void setDeptName(String deptName)
    {
        this.deptName = deptName;
    }

    public Date getLoginTime()
    {
        return loginTime;
    }

    public void setLoginTime(Date loginTime)
    {
        this.loginTime = loginTime;
    }

    /**
     * 判断是否拥有指定权限（管理员拥有全部权限，支持 * 通配段）
     */
    public boolean hasPermission(String permission)
    {
        if (admin || permissions == null || permission == null)
        {
            return admin;
        }
        if (permissions.contains(permission) || permissions.contains("*:*:*"))
        {
            return true;
        }
        for (String granted : permissions)
        {
            if (matchPermission(granted, permission))
            {
                return true;
            }
        }
        return false;
    }

    public boolean hasRole(String role)
    {
        return admin || (roles != null && roles.contains(role));
    }

    private static boolean matchPermission(String granted, String required)
    {
        if (granted == null || required == null)
        {
            return false;
        }
        if (granted.equals(required))
        {
            return true;
        }
        String[] g = granted.split(":");
        String[] r = required.split(":");
        if (g.length != r.length)
        {
            return false;
        }
        for (int i = 0; i < g.length; i++)
        {
            if (!"*".equals(g[i]) && !g[i].equals(r[i]))
            {
                return false;
            }
        }
        return true;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities()
    {
        if (authorityList == null)
        {
            List<GrantedAuthority> list = new ArrayList<>();
            if (permissions != null)
            {
                for (String permission : permissions)
                {
                    list.add(new SimpleGrantedAuthority(permission));
                }
            }
            if (roles != null)
            {
                for (String role : roles)
                {
                    list.add(new SimpleGrantedAuthority("ROLE_" + role));
                }
            }
            authorityList = list;
        }
        return authorityList;
    }

    @Override
    public String getPassword()
    {
        return user == null ? "" : user.getPassword();
    }

    @Override
    public String getUsername()
    {
        return user == null ? "" : user.getLoginName();
    }

    @Override
    public boolean isAccountNonExpired()
    {
        return true;
    }

    @Override
    public boolean isAccountNonLocked()
    {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired()
    {
        return true;
    }

    @Override
    public boolean isEnabled()
    {
        if (user == null)
        {
            return false;
        }
        return UserStatus.OK.getCode().equals(user.getStatus())
                && !UserStatus.DELETED.getCode().equals(user.getDelFlag());
    }

    @Override
    public boolean equals(Object o)
    {
        if (this == o)
        {
            return true;
        }
        if (!(o instanceof LoginUser))
        {
            return false;
        }
        LoginUser that = (LoginUser) o;
        Long thisId = user == null ? null : user.getUserId();
        Long thatId = that.user == null ? null : that.user.getUserId();
        return Objects.equals(thisId, thatId);
    }

    @Override
    public int hashCode()
    {
        Long userId = user == null ? null : user.getUserId();
        return Objects.hash(userId);
    }

    @Override
    public String toString()
    {
        return "LoginUser{loginName='" + getUsername() + "', admin=" + admin + "}";
    }
}
