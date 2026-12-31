package com.foundry.framework.web.service;

import lombok.extern.slf4j.Slf4j;
import java.beans.BeanInfo;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import org.springframework.stereotype.Service;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.common.utils.AuthUtils;
import com.foundry.common.utils.StringUtils;
import com.foundry.framework.security.LoginUser;

/**
 * 模板按钮权限可见性服务（permission.hasPermi / permission.isPermitted 等）
 *
 * @author itorac
 */
@Service("permission")
@Slf4j
public class PermissionService
{
    /** 没有权限，hidden用于前端隐藏按钮 */
    public static final String NOACCESS = "hidden";

    private static final String ROLE_DELIMETER = ",";

    private static final String PERMISSION_DELIMETER = ",";

    public String hasPermi(String permission)
    {
        return isPermitted(permission) ? StringUtils.EMPTY : NOACCESS;
    }

    public String lacksPermi(String permission)
    {
        return isLacksPermitted(permission) ? StringUtils.EMPTY : NOACCESS;
    }

    public String hasAnyPermi(String permissions)
    {
        return hasAnyPermissions(permissions, PERMISSION_DELIMETER) ? StringUtils.EMPTY : NOACCESS;
    }

    public String hasRole(String role)
    {
        return isRole(role) ? StringUtils.EMPTY : NOACCESS;
    }

    public String lacksRole(String role)
    {
        return isLacksRole(role) ? StringUtils.EMPTY : NOACCESS;
    }

    public String hasAnyRoles(String roles)
    {
        return isAnyRoles(roles, ROLE_DELIMETER) ? StringUtils.EMPTY : NOACCESS;
    }

    public boolean isUser()
    {
        return AuthUtils.getLoginUser() != null;
    }

    public boolean isPermitted(String permission)
    {
        LoginUser loginUser = AuthUtils.getLoginUser();
        return loginUser != null && loginUser.hasPermission(permission);
    }

    public boolean isLacksPermitted(String permission)
    {
        return !isPermitted(permission);
    }

    public boolean hasAnyPermissions(String permissions)
    {
        return hasAnyPermissions(permissions, PERMISSION_DELIMETER);
    }

    public boolean hasAnyPermissions(String permissions, String delimeter)
    {
        if (permissions == null)
        {
            return false;
        }
        if (delimeter == null || delimeter.length() == 0)
        {
            delimeter = PERMISSION_DELIMETER;
        }
        for (String permission : permissions.split(delimeter))
        {
            if (permission != null && isPermitted(permission.trim()))
            {
                return true;
            }
        }
        return false;
    }

    public boolean isRole(String role)
    {
        LoginUser loginUser = AuthUtils.getLoginUser();
        return loginUser != null && loginUser.hasRole(role);
    }

    public boolean isLacksRole(String role)
    {
        return !isRole(role);
    }

    public boolean isAnyRoles(String roles)
    {
        return isAnyRoles(roles, ROLE_DELIMETER);
    }

    public boolean isAnyRoles(String roles, String delimeter)
    {
        if (roles == null)
        {
            return false;
        }
        if (delimeter == null || delimeter.length() == 0)
        {
            delimeter = ROLE_DELIMETER;
        }
        for (String role : roles.split(delimeter))
        {
            if (isRole(role.trim()))
            {
                return true;
            }
        }
        return false;
    }

    public Object getPrincipalProperty(String property)
    {
        SysUser user = AuthUtils.getSysUser();
        if (user != null)
        {
            try
            {
                BeanInfo bi = Introspector.getBeanInfo(user.getClass());
                for (PropertyDescriptor pd : bi.getPropertyDescriptors())
                {
                    if (pd.getName().equals(property))
                    {
                        return pd.getReadMethod().invoke(user, (Object[]) null);
                    }
                }
            }
            catch (Exception e)
            {
                log.error("Error reading property [{}] from principal of type [{}]", property, user.getClass().getName());
            }
        }
        return null;
    }
}
