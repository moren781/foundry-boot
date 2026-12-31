package com.foundry.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.foundry.framework.security.online.OnlineUserProvider;
import com.foundry.system.domain.SysUserOnline;
import com.foundry.system.service.ISysUserOnlineService;

/**
 * 在线用户 服务层处理（委托给单机/集群在线用户提供者）
 *
 * @author itorac
 */
@Service
public class SysUserOnlineServiceImpl implements ISysUserOnlineService
{
    @Autowired
    private OnlineUserProvider onlineUserProvider;

    @Override
    public SysUserOnline selectOnlineById(String sessionId)
    {
        return onlineUserProvider.get(sessionId);
    }

    @Override
    public List<SysUserOnline> selectUserOnlineList(SysUserOnline userOnline)
    {
        return onlineUserProvider.list(userOnline);
    }

    @Override
    public void forceLogout(String sessionId)
    {
        onlineUserProvider.forceLogout(sessionId);
    }
}
