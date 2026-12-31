package com.foundry.framework.security;

import java.io.IOException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import com.foundry.common.utils.ServletUtils;

/**
 * 未登录处理：Ajax 返回 JSON，页面请求重定向到登录页
 *
 * @author itorac
 */
@Component
public class FoundryAuthenticationEntryPoint implements AuthenticationEntryPoint
{
    @Value("${foundry.security.login-url:/manage/login}")
    private String loginUrl;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException)
            throws IOException
    {
        if (ServletUtils.isAjaxRequest(request))
        {
            ServletUtils.renderString(response, "{\"code\":\"1\",\"msg\":\"未登录或登录超时。请重新登录\"}");
        }
        else
        {
            response.sendRedirect(request.getContextPath() + loginUrl);
        }
    }
}
