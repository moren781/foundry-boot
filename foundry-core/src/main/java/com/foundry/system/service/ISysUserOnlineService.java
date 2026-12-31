package com.foundry.system.service;

import java.util.List;
import com.foundry.system.domain.SysUserOnline;

/**
 * 在线用户 服务层
 *
 * @author itorac
 */
public interface ISysUserOnlineService
{
    /**
     * 通过会话序号查询信息
     */
    public SysUserOnline selectOnlineById(String sessionId);

    /**
     * 查询在线用户集合（支持按 IP、登录名过滤）
     */
    public List<SysUserOnline> selectUserOnlineList(SysUserOnline userOnline);

    /**
     * 强退用户（标记会话过期，下次请求时由 Spring Security 清理）
     */
    public void forceLogout(String sessionId);
}
