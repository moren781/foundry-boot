package com.foundry.framework.security;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.framework.cache.FoundryCacheStore;

/**
 * 用户权限/角色缓存（Caffeine，菜单或角色变更时主动清理）
 *
 * @author itorac
 */
@Component
public class FoundryAuthorizationCache
{
    private static final String NAMESPACE = "authz";
    private static final long TTL_SECONDS = 600;

    @Autowired
    private FoundryCacheStore cacheStore;

    @Autowired
    private com.foundry.system.service.ISysMenuService menuService;

    @Autowired
    private com.foundry.system.service.ISysRoleService roleService;

    public static class CachedAuthorities implements Serializable
    {
        private static final long serialVersionUID = 1L;

        private final Set<String> permissions;
        private final Set<String> roles;

        public CachedAuthorities(Set<String> permissions, Set<String> roles)
        {
            this.permissions = permissions;
            this.roles = roles;
        }

        public Set<String> getPermissions()
        {
            return permissions;
        }

        public Set<String> getRoles()
        {
            return roles;
        }
    }

    /**
     * 获取用户权限与角色集合（管理员返回通配权限与 admin 角色）
     */
    public CachedAuthorities getAuthorities(SysUser user)
    {
        if (user == null)
        {
            return new CachedAuthorities(new HashSet<>(), new HashSet<>());
        }
        if (user.isAdmin())
        {
            Set<String> permissions = new HashSet<>();
            permissions.add("*:*:*");
            Set<String> roles = new HashSet<>();
            roles.add("admin");
            return new CachedAuthorities(permissions, roles);
        }
        Long userId = user.getUserId();
        Object cached = cacheStore.get(NAMESPACE, String.valueOf(userId));
        if (cached instanceof CachedAuthorities)
        {
            return (CachedAuthorities) cached;
        }
        Set<String> perms = menuService.selectPermsByUserId(userId);
        Set<String> roleKeys = roleService.selectRoleKeys(userId);
        CachedAuthorities authorities = new CachedAuthorities(perms == null ? new HashSet<>() : perms,
                roleKeys == null ? new HashSet<>() : roleKeys);
        cacheStore.put(NAMESPACE, String.valueOf(userId), authorities, TTL_SECONDS);
        return authorities;
    }

    /**
     * 清理全部用户权限缓存
     */
    public void clearAll()
    {
        cacheStore.clear(NAMESPACE);
    }
}
