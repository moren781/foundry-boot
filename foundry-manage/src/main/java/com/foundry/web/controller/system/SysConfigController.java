package com.foundry.web.controller.system;

import org.springframework.security.access.prepost.PreAuthorize;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.validation.annotation.Validated;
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
import com.foundry.system.domain.SysConfig;
import com.foundry.system.service.ISysConfigService;

/**
 * 参数配置 信息操作处理
 * 
 * @author itorac
 */
@Slf4j
@Controller
@RequestMapping("/manage/system/config")
public class SysConfigController extends BaseController
{
    private String prefix = "system/config";

    @Autowired
    private ISysConfigService configService;

    /**
     * config
     *
     * <p>请求方式：HTTP</p>
     * <p>权限标识：system:config:view</p>
     * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:config:view')")
    @GetMapping()
    public String config()
    {
        return prefix + "/config";
    }

    /**
     * 查询参数配置列表
      *
      * <p>请求方式：HTTP　路径：/list</p>
      * <p>权限标识：system:config:list</p>
      * @param config 请求参数
      * @return TableDataInfo
     */
    @PreAuthorize("@ss.hasPermi('system:config:list')")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(SysConfig config)
    {
        startPage();
        List<SysConfig> list = configService.selectConfigList(config);
        return getDataTable(list);
    }

    /**
     * 导出（参数管理）
     *
     * <p>请求方式：HTTP　路径：/export</p>
     * <p>权限标识：system:config:export</p>
     * @param config 请求参数
     * @return AjaxResult
     */
    @Log(title = "参数管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:config:export')")
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(SysConfig config)
    {
        List<SysConfig> list = configService.selectConfigList(config);
        ExcelUtil<SysConfig> util = new ExcelUtil<SysConfig>(SysConfig.class);
        return util.exportExcel(list, "参数数据");
    }

    /**
     * 新增参数配置
      *
      * <p>请求方式：HTTP　路径：/add</p>
      * <p>权限标识：system:config:add</p>
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:config:add')")
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存参数配置
      *
      * <p>请求方式：HTTP　路径：/add</p>
      * <p>权限标识：system:config:add</p>
      * @param config 请求参数
      * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:config:add')")
    @Log(title = "参数管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(@Validated SysConfig config)
    {
        if (!configService.checkConfigKeyUnique(config))
        {
            return error("新增参数'" + config.getConfigName() + "'失败，参数键名已存在");
        }
        config.setCreateBy(getLoginName());
        return toAjax(configService.insertConfig(config));
    }

    /**
     * 修改参数配置
      *
      * <p>请求方式：HTTP　路径：/edit/{configId}</p>
      * <p>权限标识：system:config:edit</p>
      * @param @PathVariable("configId" 请求参数
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:config:edit')")
    @GetMapping("/edit/{configId}")
    public String edit(@PathVariable("configId") Long configId, ModelMap mmap)
    {
        mmap.put("config", configService.selectConfigById(configId));
        return prefix + "/edit";
    }

    /**
     * 修改保存参数配置
      *
      * <p>请求方式：HTTP　路径：/edit</p>
      * <p>权限标识：system:config:edit</p>
      * @param config 请求参数
      * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:config:edit')")
    @Log(title = "参数管理", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(@Validated SysConfig config)
    {
        if (!configService.checkConfigKeyUnique(config))
        {
            return error("修改参数'" + config.getConfigName() + "'失败，参数键名已存在");
        }
        config.setUpdateBy(getLoginName());
        return toAjax(configService.updateConfig(config));
    }

    /**
     * 删除参数配置
      *
      * <p>请求方式：HTTP　路径：/remove</p>
      * <p>权限标识：system:config:remove</p>
      * @param ids 请求参数
      * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:config:remove')")
    @Log(title = "参数管理", businessType = BusinessType.DELETE)
    @PostMapping("/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        ids = validateIds(ids);
        configService.deleteConfigByIds(ids);
        return success();
    }

    /**
     * 刷新参数缓存
      *
      * <p>请求方式：HTTP　路径：/refreshCache</p>
      * <p>权限标识：system:config:remove</p>
      * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:config:remove')")
    @Log(title = "参数管理", businessType = BusinessType.CLEAN)
    @GetMapping("/refreshCache")
    @ResponseBody
    public AjaxResult refreshCache()
    {
        configService.resetConfigCache();
        return success();
    }

    /**
     * 校验参数键名
      *
      * <p>请求方式：HTTP　路径：/checkConfigKeyUnique</p>
      * @param config 请求参数
      * @return boolean
     */
    @PostMapping("/checkConfigKeyUnique")
    @ResponseBody
    public boolean checkConfigKeyUnique(SysConfig config)
    {
        return configService.checkConfigKeyUnique(config);
    }
}
