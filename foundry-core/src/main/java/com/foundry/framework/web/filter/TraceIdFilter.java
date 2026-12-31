package com.foundry.framework.web.filter;

import java.io.IOException;
import java.util.UUID;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import com.foundry.common.utils.StringUtils;

/**
 * 请求链路 ID 过滤器（写入 MDC 与响应头 X-Request-Id，便于日志追踪）
 *
 * @author itorac
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter extends OncePerRequestFilter
{
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException
    {
        String traceId = request.getHeader("X-Request-Id");
        if (StringUtils.isEmpty(traceId))
        {
            traceId = UUID.randomUUID().toString().replace("-", "");
        }
        MDC.put("traceId", traceId);
        response.setHeader("X-Request-Id", traceId);
        try
        {
            filterChain.doFilter(request, response);
        }
        finally
        {
            MDC.remove("traceId");
        }
    }
}
