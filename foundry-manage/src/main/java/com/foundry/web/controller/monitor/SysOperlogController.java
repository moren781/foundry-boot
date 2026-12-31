package com.foundry.web.controller.monitor;

import org.springframework.security.access.prepost.PreAuthorize;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.foundry.common.annotation.Log;
import com.foundry.common.core.controller.BaseController;
import com.foundry.common.core.domain.AjaxResult;
import com.foundry.common.core.page.TableDataInfo;
import com.foundry.common.enums.BusinessType;
import com.foundry.common.utils.poi.ExcelUtil;
import com.foundry.system.domain.SysOperLog;
import com.foundry.system.service.ISysOperLogService;

/**
 * 操作日志记录
 * 
 * @author itorac
 */
@Slf4j
@Controller
@RequestMapping("/manage/monitor/operlog")
public class SysOperlogController extends BaseController
{
    private String prefix = "monitor/operlog";

    @Autowired
    private ISysOperLogService operLogService;

    /**
     * operlog
     *
     * <p>请求方式：HTTP</p>
     * <p>权限标识：monitor:operlog:view</p>
     * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('monitor:operlog:view')")
    @GetMapping()
    public String operlog()
    {
        return prefix + "/operlog";
    }

    /**
     * 查询列表
     *
     * <p>请求方式：HTTP　路径：/list</p>
     * <p>权限标识：monitor:operlog:list</p>
     * @param operLog 请求参数
     * @return TableDataInfo
     */
    @PreAuthorize("@ss.hasPermi('monitor:operlog:list')")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(SysOperLog operLog)
    {
        startPage();
        List<SysOperLog> list = operLogService.selectOperLogList(operLog);
        return getDataTable(list);
    }

    /**
     * 导出（操作日志）
     *
     * <p>请求方式：HTTP　路径：/export</p>
     * <p>权限标识：monitor:operlog:export</p>
     * @param operLog 请求参数
     * @return AjaxResult
     */
    @Log(title = "操作日志", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('monitor:operlog:export')")
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(SysOperLog operLog)
    {
        List<SysOperLog> list = operLogService.selectOperLogList(operLog);
        ExcelUtil<SysOperLog> util = new ExcelUtil<SysOperLog>(SysOperLog.class);
        return util.exportExcel(list, "操作日志");
    }

    /**
     * 删除（操作日志）
     *
     * <p>请求方式：HTTP　路径：/remove</p>
     * <p>权限标识：monitor:operlog:remove</p>
     * @param ids 请求参数
     * @return AjaxResult
     */
    @Log(title = "操作日志", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('monitor:operlog:remove')")
    @PostMapping("/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        ids = validateIds(ids);
        return toAjax(operLogService.deleteOperLogByIds(ids));
    }

    @PreAuthorize("@ss.hasPermi('monitor:operlog:detail')")
    @GetMapping("/detail/{operId}")
    public String detail(@PathVariable("operId") Long operId, ModelMap mmap)
    {
        mmap.put("operLog", operLogService.selectOperLogById(operId));
        return prefix + "/detail";
    }
    
    /**
     * 清理数据（操作日志）
     *
     * <p>请求方式：HTTP　路径：/clean</p>
     * <p>权限标识：monitor:operlog:remove</p>
     * @return AjaxResult
     */
    @Log(title = "操作日志", businessType = BusinessType.CLEAN)
    @PreAuthorize("@ss.hasPermi('monitor:operlog:remove')")
    @PostMapping("/clean")
    @ResponseBody
    public AjaxResult clean()
    {
        operLogService.cleanOperLog();
        return success();
    }
}
