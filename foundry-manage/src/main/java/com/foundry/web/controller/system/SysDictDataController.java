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
import com.foundry.common.core.domain.entity.SysDictData;
import com.foundry.common.core.page.TableDataInfo;
import com.foundry.common.enums.BusinessType;
import com.foundry.common.utils.poi.ExcelUtil;
import com.foundry.system.service.ISysDictDataService;

/**
 * 数据字典信息
 * 
 * @author itorac
 */
@Slf4j
@Controller
@RequestMapping("/manage/system/dict/data")
public class SysDictDataController extends BaseController
{
    private String prefix = "system/dict/data";

    @Autowired
    private ISysDictDataService dictDataService;

    /**
     * dictData
     *
     * <p>请求方式：HTTP</p>
     * <p>权限标识：system:dict:view</p>
     * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:dict:view')")
    @GetMapping()
    public String dictData()
    {
        return prefix + "/data";
    }

    /**
     * 查询列表
     *
     * <p>请求方式：HTTP　路径：/list</p>
     * <p>权限标识：system:dict:list</p>
     * @param dictData 请求参数
     * @return TableDataInfo
     */
    @PostMapping("/list")
    @PreAuthorize("@ss.hasPermi('system:dict:list')")
    @ResponseBody
    public TableDataInfo list(SysDictData dictData)
    {
        startPage();
        List<SysDictData> list = dictDataService.selectDictDataList(dictData);
        return getDataTable(list);
    }

    /**
     * 导出（字典数据）
     *
     * <p>请求方式：HTTP　路径：/export</p>
     * <p>权限标识：system:dict:export</p>
     * @param dictData 请求参数
     * @return AjaxResult
     */
    @Log(title = "字典数据", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:dict:export')")
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(SysDictData dictData)
    {
        List<SysDictData> list = dictDataService.selectDictDataList(dictData);
        ExcelUtil<SysDictData> util = new ExcelUtil<SysDictData>(SysDictData.class);
        return util.exportExcel(list, "字典数据");
    }

    /**
     * 新增字典类型
      *
      * <p>请求方式：HTTP　路径：/add/{dictType}</p>
      * <p>权限标识：system:dict:add</p>
      * @param @PathVariable("dictType" 请求参数
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:dict:add')")
    @GetMapping("/add/{dictType}")
    public String add(@PathVariable("dictType") String dictType, ModelMap mmap)
    {
        mmap.put("dictType", dictType);
        return prefix + "/add";
    }

    /**
     * 新增保存字典类型
      *
      * <p>请求方式：HTTP　路径：/add</p>
      * <p>权限标识：system:dict:add</p>
      * @param dict 请求参数
      * @return AjaxResult
     */
    @Log(title = "字典数据", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:dict:add')")
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(@Validated SysDictData dict)
    {
        if (!dictDataService.checkDictDataUnique(dict))
        {
            return error("新增字典数据'" + dict.getDictValue() + "'失败，字典值在该字典类型内已存在");
        }
        dict.setCreateBy(getLoginName());
        return toAjax(dictDataService.insertDictData(dict));
    }

    /**
     * 修改字典类型
      *
      * <p>请求方式：HTTP　路径：/edit/{dictCode}</p>
      * <p>权限标识：system:dict:edit</p>
      * @param @PathVariable("dictCode" 请求参数
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:dict:edit')")
    @GetMapping("/edit/{dictCode}")
    public String edit(@PathVariable("dictCode") Long dictCode, ModelMap mmap)
    {
        mmap.put("dict", dictDataService.selectDictDataById(dictCode));
        return prefix + "/edit";
    }

    /**
     * 修改保存字典类型
      *
      * <p>请求方式：HTTP　路径：/edit</p>
      * <p>权限标识：system:dict:edit</p>
      * @param dict 请求参数
      * @return AjaxResult
     */
    @Log(title = "字典数据", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:dict:edit')")
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(@Validated SysDictData dict)
    {
        if (!dictDataService.checkDictDataUnique(dict))
        {
            return error("修改字典数据'" + dict.getDictValue() + "'失败，字典值在该字典类型内已存在");
        }
        dict.setUpdateBy(getLoginName());
        return toAjax(dictDataService.updateDictData(dict));
    }

    /**
     * 删除（字典数据）
     *
     * <p>请求方式：HTTP　路径：/remove</p>
     * <p>权限标识：system:dict:remove</p>
     * @param ids 请求参数
     * @return AjaxResult
     */
    @Log(title = "字典数据", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('system:dict:remove')")
    @PostMapping("/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        ids = validateIds(ids);
        dictDataService.deleteDictDataByIds(ids);
        return success();
    }
}
