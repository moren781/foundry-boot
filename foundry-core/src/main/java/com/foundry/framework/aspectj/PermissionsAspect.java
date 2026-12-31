package com.foundry.framework.aspectj;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import com.foundry.common.core.context.PermissionContextHolder;

/**
 * 权限上下文切面：将 @PreAuthorize 中的权限字符串放入当前请求，供 @DataScope 数据权限匹配使用
 *
 * @author itorac
 */
@Aspect
@Component
public class PermissionsAspect
{
    private static final Pattern PERMISSION_PATTERN = Pattern.compile("'([^']+)'");

    @Before("@annotation(preAuthorize)")
    public void doBefore(JoinPoint point, PreAuthorize preAuthorize)
    {
        if (preAuthorize == null || preAuthorize.value() == null)
        {
            return;
        }
        List<String> permissions = new ArrayList<>();
        Matcher matcher = PERMISSION_PATTERN.matcher(preAuthorize.value());
        while (matcher.find())
        {
            permissions.add(matcher.group(1));
        }
        if (!permissions.isEmpty())
        {
            PermissionContextHolder.setContext(String.join(",", permissions));
        }
    }
}
