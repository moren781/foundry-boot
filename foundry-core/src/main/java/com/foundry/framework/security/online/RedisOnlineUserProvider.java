package com.foundry.framework.security.online;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.stereotype.Component;
import com.foundry.common.enums.OnlineStatus;
import com.foundry.common.utils.AddressUtils;
import com.foundry.common.utils.StringUtils;
import com.foundry.framework.cache.FoundryCacheStore;
import com.foundry.framework.security.LoginUser;
import com.foundry.system.domain.SysUserOnline;

/**
 * 多实例模式在线用户实现（扫描 Redis 共享会话，支持跨节点列表与强制下线）
 *
 * @author itorac
 */
@Component
@ConditionalOnProperty(name = "foundry.cluster.mode", havingValue = "cluster")
public class RedisOnlineUserProvider implements OnlineUserProvider
{
    @Value("${spring.session.data.redis.namespace:foundry:session}")
    private String namespace;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private FindByIndexNameSessionRepository<? extends Session> sessionRepository;

    @Autowired
    private SessionRegistry sessionRegistry;

    @Autowired
    private FoundryCacheStore cacheStore;

    @Override
    public List<SysUserOnline> list(SysUserOnline filter)
    {
        List<SysUserOnline> list = new ArrayList<>();
        String prefix = namespace + ":sessions:";
        Set<String> keys = new java.util.HashSet<>();
        try (Cursor<String> cursor = redisTemplate.scan(
                ScanOptions.scanOptions().match(prefix + "*").count(200).build()))
        {
            while (cursor.hasNext())
            {
                String key = cursor.next();
                String sessionId = key.substring(prefix.length());
                if (!sessionId.startsWith("expires:"))
                {
                    keys.add(sessionId);
                }
            }
        }
        for (String sessionId : keys)
        {
            SysUserOnline online = get(sessionId);
            if (online != null && matches(online, filter))
            {
                list.add(online);
            }
        }
        list.sort(Comparator.comparing(SysUserOnline::getLastAccessTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return list;
    }

    @Override
    public SysUserOnline get(String sessionId)
    {
        if (StringUtils.isEmpty(sessionId))
        {
            return null;
        }
        Session session = sessionRepository.findById(sessionId);
        if (session == null)
        {
            return null;
        }
        Object contextObj = session.getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY);
        if (!(contextObj instanceof SecurityContext))
        {
            return null;
        }
        Object principal = ((SecurityContext) contextObj).getAuthentication() == null
                ? null : ((SecurityContext) contextObj).getAuthentication().getPrincipal();
        if (!(principal instanceof LoginUser))
        {
            return null;
        }
        return toOnline((LoginUser) principal, sessionId, Date.from(session.getLastAccessedTime()));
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

    private SysUserOnline toOnline(LoginUser loginUser, String sessionId, Date lastAccessTime)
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
        online.setStatus(OnlineStatus.on_line);
        return online;
    }
}
