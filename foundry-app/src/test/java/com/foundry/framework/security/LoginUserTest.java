package com.foundry.framework.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import com.foundry.common.core.domain.entity.SysUser;

class LoginUserTest
{
    private LoginUser build(boolean admin, String... permissions)
    {
        SysUser user = new SysUser();
        user.setUserId(admin ? 1L : 2L);
        user.setLoginName(admin ? "admin" : "tester");
        Set<String> perms = new HashSet<>();
        for (String permission : permissions)
        {
            perms.add(permission);
        }
        return new LoginUser(user, perms, new HashSet<>(), admin);
    }

    @Test
    void adminHasAllPermissions()
    {
        assertTrue(build(true).hasPermission("system:user:remove"));
        assertTrue(build(true).hasPermission("*:*:*"));
    }

    @Test
    void normalUserExactAndWildcardMatch()
    {
        LoginUser user = build(false, "system:user:list", "system:role:*");
        assertTrue(user.hasPermission("system:user:list"));
        assertTrue(user.hasPermission("system:role:edit"));
        assertFalse(user.hasPermission("system:user:remove"));
        assertFalse(user.hasPermission("system:config:list"));
    }
}
