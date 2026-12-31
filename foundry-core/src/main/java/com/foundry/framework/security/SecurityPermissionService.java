package com.foundry.framework.security;

import org.springframework.stereotype.Component;
import com.foundry.common.core.context.PermissionContextHolder;
import com.foundry.common.utils.AuthUtils;

/**
 * 方法级权限校验 Bean（@PreAuthorize("@ss.hasPermi('system:user:list')")）
 *
 * @author itorac
 */
@Component("ss")
public class SecurityPermissionService
{
    public boolean hasPermi(String permission)
    {
        PermissionContextHolder.setContext(permission);
        LoginUser loginUser = AuthUtils.getLoginUser();
        return loginUser != null && loginUser.hasPermission(permission);
    }

    public boolean hasAnyPermi(String... permissions)
    {
        if (permissions == null || permissions.length == 0)
        {
            return false;
        }
        PermissionContextHolder.setContext(String.join(",", permissions));
        LoginUser loginUser = AuthUtils.getLoginUser();
        if (loginUser == null)
        {
            return false;
        }
        for (String permission : permissions)
        {
            if (loginUser.hasPermission(permission))
            {
                return true;
            }
        }
        return false;
    }

    public boolean hasAnyPermi(String permission1, String permission2)
    {
        PermissionContextHolder.setContext(permission1 + "," + permission2);
        LoginUser loginUser = AuthUtils.getLoginUser();
        return loginUser != null && (loginUser.hasPermission(permission1) || loginUser.hasPermission(permission2));
    }

    public boolean hasRole(String role)
    {
        LoginUser loginUser = AuthUtils.getLoginUser();
        return loginUser != null && loginUser.hasRole(role);
    }

    public boolean isAdmin()
    {
        return AuthUtils.isAdmin();
    }
}
