package com.foundry.web.controller.monitor;

import lombok.extern.slf4j.Slf4j;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.foundry.common.annotation.Log;
import com.foundry.common.core.controller.BaseController;
import com.foundry.common.core.domain.AjaxResult;
import com.foundry.common.core.page.PageDomain;
import com.foundry.common.core.page.TableDataInfo;
import com.foundry.common.core.page.TableSupport;
import com.foundry.common.core.text.Convert;
import com.foundry.common.enums.BusinessType;
import com.foundry.system.domain.SysUserOnline;
import com.foundry.system.service.ISysUserOnlineService;

/**
 * 在线用户监控
 *
 * @author itorac
 */
@Slf4j
@Controller
@RequestMapping("/manage/monitor/online")
public class SysUserOnlineController extends BaseController
{
    private String prefix = "monitor/online";

    @Autowired
    private ISysUserOnlineService userOnlineService;

    @PreAuthorize("@ss.hasPermi('monitor:online:view')")
    @GetMapping()
    public String online()
    {
        return prefix + "/online";
    }

    @PreAuthorize("@ss.hasPermi('monitor:online:list')")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(SysUserOnline userOnline)
    {
        PageDomain pageDomain = TableSupport.buildPageRequest();
        int pageNum = pageDomain.getPageNum() == null || pageDomain.getPageNum() < 1 ? 1 : pageDomain.getPageNum();
        int pageSize = pageDomain.getPageSize() == null || pageDomain.getPageSize() < 1 ? 10 : pageDomain.getPageSize();
        List<SysUserOnline> all = userOnlineService.selectUserOnlineList(userOnline);
        int from = Math.min((pageNum - 1) * pageSize, all.size());
        int to = Math.min(from + pageSize, all.size());
        TableDataInfo rspData = new TableDataInfo(all.subList(from, to), all.size());
        rspData.setCode(0);
        return rspData;
    }

    @PreAuthorize("@ss.hasAnyPermi('monitor:online:batchForceLogout','monitor:online:forceLogout')")
    @Log(title = "在线用户", businessType = BusinessType.FORCE)
    @PostMapping("/batchForceLogout")
    @ResponseBody
    public AjaxResult batchForceLogout(String ids, HttpServletRequest request)
    {
        String currentSessionId = request.getSession().getId();
        for (String sessionId : Convert.toStrArray(ids))
        {
            SysUserOnline online = userOnlineService.selectOnlineById(sessionId);
            if (online == null)
            {
                return error("用户已下线");
            }
            if (sessionId.equals(currentSessionId))
            {
                return error("当前登录用户无法强退");
            }
            userOnlineService.forceLogout(sessionId);
        }
        return success();
    }
}
