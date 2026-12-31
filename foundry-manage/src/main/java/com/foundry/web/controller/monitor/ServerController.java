package com.foundry.web.controller.monitor;

import org.springframework.security.access.prepost.PreAuthorize;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.foundry.common.core.controller.BaseController;
import com.foundry.framework.web.domain.Server;

/**
 * 服务器监控
 * 
 * @author itorac
 */
@Slf4j
@Controller
@RequestMapping("/manage/monitor/server")
public class ServerController extends BaseController
{
    private String prefix = "monitor/server";

    @PreAuthorize("@ss.hasPermi('monitor:server:view')")
    @GetMapping()
    public String server(ModelMap mmap) throws Exception
    {
        Server server = new Server();
        server.copyTo();
        mmap.put("server", server);
        return prefix + "/server";
    }
}
