package com.foundry.framework.security.filter;

import java.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 将 RememberMe 自动登录产生的会话注册到 SessionRegistry，便于在线用户展示与强退
 *
 * @author itorac
 */
public class RememberMeSessionFilter extends OncePerRequestFilter
{
    private final SessionRegistry sessionRegistry;

    public RememberMeSessionFilter(SessionRegistry sessionRegistry)
    {
        this.sessionRegistry = sessionRegistry;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken))
        {
            HttpSession session = request.getSession(false);
            if (session != null && sessionRegistry.getSessionInformation(session.getId()) == null)
            {
                sessionRegistry.registerNewSession(session.getId(), authentication.getPrincipal());
            }
        }
        filterChain.doFilter(request, response);
    }
}
