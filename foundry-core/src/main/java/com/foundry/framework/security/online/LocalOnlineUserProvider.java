package com.foundry.framework.security.online;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.stereotype.Component;
import com.foundry.common.utils.StringUtils;
import com.foundry.framework.cache.FoundryCacheStore;
import com.foundry.framework.security.LoginUser;
import com.foundry.system.domain.SysUserOnline;
import com.foundry.common.utils.AddressUtils;

/**
 * 单机模式在线用户实现（基于内存 SessionRegistry）
 *
 * @author itorac
 */
@Component
@ConditionalOnProperty(name = "foundry.cluster.mode", havingValue = "single", matchIfMissing = true)
public class LocalOnlineUserProvider implements OnlineUserProvider
{
    @Autowired
    private SessionRegistry sessionRegistry;

    @Autowired
    private FoundryCacheStore cacheStore;

    @Override
    public List<SysUserOnline> list(SysUserOnline filter)
    {
        List<SysUserOnline> list = new ArrayList<>();
        for (Object principal : sessionRegistry.getAllPrincipals())
        {
            if (!(principal instanceof LoginUser))
            {
                continue;
            }
            LoginUser loginUser = (LoginUser) principal;
            for (SessionInformation info : sessionRegistry.getAllSessions(principal, false))
            {
                if (info.isExpired())
                {
                    continue;
                }
                SysUserOnline online = toOnline(loginUser, info.getSessionId(), info.getLastRequest());
                if (matches(online, filter))
                {
                    list.add(online);
                }
            }
        }
        list.sort(Comparator.comparing(SysUserOnline::getLastAccessTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return list;
    }

    @Override
    public SysUserOnline get(String sessionId)
    {
        SessionInformation info = sessionRegistry.getSessionInformation(sessionId);
        if (info == null || info.isExpired() || !(info.getPrincipal() instanceof LoginUser))
        {
            return null;
        }
        return toOnline((LoginUser) info.getPrincipal(), sessionId, info.getLastRequest());
    }

    @Override
    public void forceLogout(String sessionId)
    {
        SessionInformation info = sessionRegistry.getSessionInformation(sessionId);
        if (info != null)
        {
            info.expireNow();
        }
    }

    private boolean matches(SysUserOnline online, SysUserOnline filter)
    {
        if (filter == null)
        {
            return true;
        }
        if (StringUtils.isNotEmpty(filter.getIpaddr())
                && (online.getIpaddr() == null || !online.getIpaddr().contains(filter.getIpaddr())))
        {
            return false;
        }
        return StringUtils.isEmpty(filter.getLoginName())
                || (online.getLoginName() != null && online.getLoginName().contains(filter.getLoginName()));
    }

    private SysUserOnline toOnline(LoginUser loginUser, String sessionId, java.util.Date lastAccessTime)
    {
        SysUserOnline online = new SysUserOnline();
        online.setSessionId(sessionId);
        online.setLoginName(loginUser.getUsername());
        online.setDeptName(loginUser.getDeptName());
        online.setIpaddr(loginUser.getLoginIp());
        String ip = loginUser.getLoginIp();
        if (StringUtils.isEmpty(ip))
        {
            online.setLoginLocation("");
        }
        else
        {
            Object location = cacheStore.get("ip:location", ip);
            if (location == null)
            {
                location = AddressUtils.getRealAddressByIP(ip);
                cacheStore.put("ip:location", ip, location, 3600);
            }
            online.setLoginLocation(String.valueOf(location));
        }
        online.setBrowser(loginUser.getBrowser());
        online.setOs(loginUser.getOs());
        online.setStartTimestamp(loginUser.getLoginTime());
        online.setLastAccessTime(lastAccessTime);
        online.setStatus(com.foundry.common.enums.OnlineStatus.on_line);
        return online;
    }
}
