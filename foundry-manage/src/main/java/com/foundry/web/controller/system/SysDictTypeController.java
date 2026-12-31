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
import com.foundry.common.core.domain.Ztree;
import com.foundry.common.core.domain.entity.SysDictType;
import com.foundry.common.core.page.TableDataInfo;
import com.foundry.common.enums.BusinessType;
import com.foundry.common.utils.poi.ExcelUtil;
import com.foundry.system.service.ISysDictTypeService;

/**
 * 数据字典信息
 * 
 * @author itorac
 */
@Slf4j
@Controller
@RequestMapping("/manage/system/dict")
public class SysDictTypeController extends BaseController
{
    private String prefix = "system/dict/type";

    @Autowired
    private ISysDictTypeService dictTypeService;

    /**
     * dictType
     *
     * <p>请求方式：HTTP</p>
     * <p>权限标识：system:dict:view</p>
     * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:dict:view')")
    @GetMapping()
    public String dictType()
    {
        return prefix + "/type";
    }

    /**
     * 查询列表
     *
     * <p>请求方式：HTTP　路径：/list</p>
     * <p>权限标识：system:dict:list</p>
     * @param dictType 请求参数
     * @return TableDataInfo
     */
    @PostMapping("/list")
    @PreAuthorize("@ss.hasPermi('system:dict:list')")
    @ResponseBody
    public TableDataInfo list(SysDictType dictType)
    {
        startPage();
        List<SysDictType> list = dictTypeService.selectDictTypeList(dictType);
        return getDataTable(list);
    }

    /**
     * 导出（字典类型）
     *
     * <p>请求方式：HTTP　路径：/export</p>
     * <p>权限标识：system:dict:export</p>
     * @param dictType 请求参数
     * @return AjaxResult
     */
    @Log(title = "字典类型", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:dict:export')")
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(SysDictType dictType)
    {

        List<SysDictType> list = dictTypeService.selectDictTypeList(dictType);
        ExcelUtil<SysDictType> util = new ExcelUtil<SysDictType>(SysDictType.class);
        return util.exportExcel(list, "字典类型");
    }

    /**
     * 新增字典类型
      *
      * <p>请求方式：HTTP　路径：/add</p>
      * <p>权限标识：system:dict:add</p>
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:dict:add')")
    @GetMapping("/add")
    public String add()
    {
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
    @Log(title = "字典类型", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:dict:add')")
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(@Validated SysDictType dict)
    {
        if (!dictTypeService.checkDictTypeUnique(dict))
        {
            return error("新增字典'" + dict.getDictName() + "'失败，字典类型已存在");
        }
        dict.setCreateBy(getLoginName());
        return toAjax(dictTypeService.insertDictType(dict));
    }

    /**
     * 修改字典类型
      *
      * <p>请求方式：HTTP　路径：/edit/{dictId}</p>
      * <p>权限标识：system:dict:edit</p>
      * @param @PathVariable("dictId" 请求参数
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:dict:edit')")
    @GetMapping("/edit/{dictId}")
    public String edit(@PathVariable("dictId") Long dictId, ModelMap mmap)
    {
        mmap.put("dict", dictTypeService.selectDictTypeById(dictId));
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
    @Log(title = "字典类型", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:dict:edit')")
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(@Validated SysDictType dict)
    {
        if (!dictTypeService.checkDictTypeUnique(dict))
        {
            return error("修改字典'" + dict.getDictName() + "'失败，字典类型已存在");
        }
        dict.setUpdateBy(getLoginName());
        return toAjax(dictTypeService.updateDictType(dict));
    }

    /**
     * 删除（字典类型）
     *
     * <p>请求方式：HTTP　路径：/remove</p>
     * <p>权限标识：system:dict:remove</p>
     * @param ids 请求参数
     * @return AjaxResult
     */
    @Log(title = "字典类型", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('system:dict:remove')")
    @PostMapping("/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        ids = validateIds(ids);
        dictTypeService.deleteDictTypeByIds(ids);
        return success();
    }

    /**
     * 刷新字典缓存
      *
      * <p>请求方式：HTTP　路径：/refreshCache</p>
      * <p>权限标识：system:dict:remove</p>
      * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:dict:remove')")
    @Log(title = "字典类型", businessType = BusinessType.CLEAN)
    @GetMapping("/refreshCache")
    @ResponseBody
    public AjaxResult refreshCache()
    {
        dictTypeService.resetDictCache();
        return success();
    }

    /**
     * 查询字典详细
      *
      * <p>请求方式：HTTP　路径：/detail/{dictId}</p>
      * <p>权限标识：system:dict:list</p>
      * @param @PathVariable("dictId" 请求参数
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:dict:list')")
    @GetMapping("/detail/{dictId}")
    public String detail(@PathVariable("dictId") Long dictId, ModelMap mmap)
    {
        mmap.put("dict", dictTypeService.selectDictTypeById(dictId));
        mmap.put("dictList", dictTypeService.selectDictTypeAll());
        return "system/dict/data/data";
    }

    /**
     * 校验字典类型
      *
      * <p>请求方式：HTTP　路径：/checkDictTypeUnique</p>
      * @param dictType 请求参数
      * @return boolean
     */
    @PostMapping("/checkDictTypeUnique")
    @ResponseBody
    public boolean checkDictTypeUnique(SysDictType dictType)
    {
        return dictTypeService.checkDictTypeUnique(dictType);
    }

    /**
     * 选择字典树
      *
      * <p>请求方式：HTTP　路径：/selectDictTree/{columnId}/{dictType}</p>
      * @param @PathVariable("columnId" 请求参数
      * @return 视图名称
     */
    @GetMapping("/selectDictTree/{columnId}/{dictType}")
    public String selectDictTree(@PathVariable("columnId") Long columnId, @PathVariable("dictType") String dictType, ModelMap mmap)
    {
        mmap.put("columnId", columnId);
        mmap.put("dict", dictTypeService.selectDictTypeByType(dictType));
        return prefix + "/tree";
    }

    /**
     * 加载字典列表树
      *
      * <p>请求方式：HTTP　路径：/treeData</p>
      * @return List<Ztree>
     */
    @GetMapping("/treeData")
    @ResponseBody
    public List<Ztree> treeData()
    {
        List<Ztree> ztrees = dictTypeService.selectDictTree(new SysDictType());
        return ztrees;
    }
}
