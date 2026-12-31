package com.foundry.web.controller.monitor;

import org.springframework.security.access.prepost.PreAuthorize;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import com.foundry.framework.security.service.SysPasswordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.foundry.common.annotation.Log;
import com.foundry.common.core.controller.BaseController;
import com.foundry.common.core.domain.AjaxResult;
import com.foundry.common.core.page.TableDataInfo;
import com.foundry.common.enums.BusinessType;
import com.foundry.common.utils.poi.ExcelUtil;
import com.foundry.system.domain.SysLogininfor;
import com.foundry.system.service.ISysLogininforService;

/**
 * 系统访问记录
 * 
 * @author itorac
 */
@Slf4j
@Controller
@RequestMapping("/manage/monitor/logininfor")
public class SysLogininforController extends BaseController
{
    private String prefix = "monitor/logininfor";

    @Autowired
    private ISysLogininforService logininforService;

    @Autowired
    private SysPasswordService passwordService;

    /**
     * logininfor
     *
     * <p>请求方式：HTTP</p>
     * <p>权限标识：monitor:logininfor:view</p>
     * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:view')")
    @GetMapping()
    public String logininfor()
    {
        return prefix + "/logininfor";
    }

    /**
     * 查询列表
     *
     * <p>请求方式：HTTP　路径：/list</p>
     * <p>权限标识：monitor:logininfor:list</p>
     * @param logininfor 请求参数
     * @return TableDataInfo
     */
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:list')")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(SysLogininfor logininfor)
    {
        startPage();
        List<SysLogininfor> list = logininforService.selectLogininforList(logininfor);
        return getDataTable(list);
    }

    /**
     * 导出（登录日志）
     *
     * <p>请求方式：HTTP　路径：/export</p>
     * <p>权限标识：monitor:logininfor:export</p>
     * @param logininfor 请求参数
     * @return AjaxResult
     */
    @Log(title = "登录日志", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:export')")
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(SysLogininfor logininfor)
    {
        List<SysLogininfor> list = logininforService.selectLogininforList(logininfor);
        ExcelUtil<SysLogininfor> util = new ExcelUtil<SysLogininfor>(SysLogininfor.class);
        return util.exportExcel(list, "登录日志");
    }

    /**
     * 删除（登录日志）
     *
     * <p>请求方式：HTTP　路径：/remove</p>
     * <p>权限标识：monitor:logininfor:remove</p>
     * @param ids 请求参数
     * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:remove')")
    @Log(title = "登录日志", businessType = BusinessType.DELETE)
    @PostMapping("/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        ids = validateIds(ids);
        return toAjax(logininforService.deleteLogininforByIds(ids));
    }
    
    /**
     * 清理数据（登录日志）
     *
     * <p>请求方式：HTTP　路径：/clean</p>
     * <p>权限标识：monitor:logininfor:remove</p>
     * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:remove')")
    @Log(title = "登录日志", businessType = BusinessType.CLEAN)
    @PostMapping("/clean")
    @ResponseBody
    public AjaxResult clean()
    {
        logininforService.cleanLogininfor();
        return success();
    }

    /**
     * unlock（账户解锁）
     *
     * <p>请求方式：HTTP　路径：/unlock</p>
     * <p>权限标识：monitor:logininfor:unlock</p>
     * @param loginName 请求参数
     * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:unlock')")
    @Log(title = "账户解锁", businessType = BusinessType.OTHER)
    @PostMapping("/unlock")
    @ResponseBody
    public AjaxResult unlock(String loginName)
    {
        passwordService.clearLoginRecordCache(loginName);
        return success();
    }
}
