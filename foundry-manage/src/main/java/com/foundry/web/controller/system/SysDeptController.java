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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import com.foundry.common.annotation.Log;
import com.foundry.common.constant.UserConstants;
import com.foundry.common.core.controller.BaseController;
import com.foundry.common.core.domain.AjaxResult;
import com.foundry.common.core.domain.Ztree;
import com.foundry.common.core.domain.entity.SysDept;
import com.foundry.common.enums.BusinessType;
import com.foundry.common.utils.StringUtils;
import com.foundry.common.utils.poi.ExcelUtil;
import com.foundry.system.service.ISysDeptService;

/**
 * 部门信息
 * 
 * @author itorac
 */
@Slf4j
@Controller
@RequestMapping("/manage/system/dept")
public class SysDeptController extends BaseController
{
    private String prefix = "system/dept";

    @Autowired
    private ISysDeptService deptService;

    /**
     * dept
     *
     * <p>请求方式：HTTP</p>
     * <p>权限标识：system:dept:view</p>
     * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:dept:view')")
    @GetMapping()
    public String dept()
    {
        return prefix + "/dept";
    }

    /**
     * 查询列表
     *
     * <p>请求方式：HTTP　路径：/list</p>
     * <p>权限标识：system:dept:list</p>
     * @param dept 请求参数
     * @return List<SysDept>
     */
    @PreAuthorize("@ss.hasPermi('system:dept:list')")
    @PostMapping("/list")
    @ResponseBody
    public List<SysDept> list(SysDept dept)
    {
        List<SysDept> deptList = deptService.selectDeptList(dept);
        return deptList;
    }

    /**
     * 导出部门列表
     */
    @Log(title = "部门管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:dept:export')")
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(SysDept dept)
    {
        List<SysDept> list = deptService.selectDeptList(dept);
        ExcelUtil<SysDept> util = new ExcelUtil<SysDept>(SysDept.class);
        return util.exportExcel(list, "部门数据");
    }

    /**
     * 下载部门导入模板
     */
    @PreAuthorize("@ss.hasPermi('system:dept:view')")
    @GetMapping("/importTemplate")
    @ResponseBody
    public AjaxResult importTemplate()
    {
        ExcelUtil<SysDept> util = new ExcelUtil<SysDept>(SysDept.class);
        return util.importTemplateExcel("部门数据");
    }

    /**
     * 导入部门数据
     */
    @Log(title = "部门管理", businessType = BusinessType.IMPORT)
    @PreAuthorize("@ss.hasPermi('system:dept:import')")
    @PostMapping("/importData")
    @ResponseBody
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<SysDept> util = new ExcelUtil<SysDept>(SysDept.class);
        List<SysDept> deptList = util.importExcel(file.getInputStream());
        String message = deptService.importDept(deptList, updateSupport, getLoginName());
        return AjaxResult.success(message);
    }

    /**
     * 新增部门
      *
      * <p>请求方式：HTTP　路径：/add/{parentId}</p>
      * <p>权限标识：system:dept:add</p>
      * @param @PathVariable("parentId" 请求参数
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:dept:add')")
    @GetMapping("/add/{parentId}")
    public String add(@PathVariable("parentId") Long parentId, ModelMap mmap)
    {
        if (!getSysUser().isAdmin())
        {
            parentId = getSysUser().getDeptId();
        }
        mmap.put("dept", deptService.selectDeptById(parentId));
        return prefix + "/add";
    }

    /**
     * 新增保存部门
      *
      * <p>请求方式：HTTP　路径：/add</p>
      * <p>权限标识：system:dept:add</p>
      * @param dept 请求参数
      * @return AjaxResult
     */
    @Log(title = "部门管理", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:dept:add')")
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(@Validated SysDept dept)
    {
        if (!deptService.checkDeptNameUnique(dept))
        {
            return error("新增部门'" + dept.getDeptName() + "'失败，部门名称已存在");
        }
        dept.setCreateBy(getLoginName());
        deptService.checkDeptDataScope(dept.getParentId());
        return toAjax(deptService.insertDept(dept));
    }

    /**
     * 修改部门
      *
      * <p>请求方式：HTTP　路径：/edit/{deptId}</p>
      * <p>权限标识：system:dept:edit</p>
      * @param @PathVariable("deptId" 请求参数
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:dept:edit')")
    @GetMapping("/edit/{deptId}")
    public String edit(@PathVariable("deptId") Long deptId, ModelMap mmap)
    {
        deptService.checkDeptDataScope(deptId);
        SysDept dept = deptService.selectDeptById(deptId);
        if (dept == null)
        {
            return "error/404";
        }
        if (StringUtils.isNotNull(dept) && 100L == deptId)
        {
            dept.setParentName("无");
        }
        mmap.put("dept", dept);
        return prefix + "/edit";
    }

    /**
     * 修改保存部门
      *
      * <p>请求方式：HTTP　路径：/edit</p>
      * <p>权限标识：system:dept:edit</p>
      * @param dept 请求参数
      * @return AjaxResult
     */
    @Log(title = "部门管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:dept:edit')")
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(@Validated SysDept dept)
    {
        Long deptId = dept.getDeptId();
        deptService.checkDeptDataScope(deptId);
        deptService.checkDeptDataScope(dept.getParentId());
        if (!deptService.checkDeptNameUnique(dept))
        {
            return error("修改部门'" + dept.getDeptName() + "'失败，部门名称已存在");
        }
        else if (dept.getParentId().equals(deptId))
        {
            return error("修改部门'" + dept.getDeptName() + "'失败，上级部门不能是自己");
        }
        else if (StringUtils.equals(UserConstants.DEPT_DISABLE, dept.getStatus()) && deptService.selectNormalChildrenDeptById(deptId) > 0)
        {
            return AjaxResult.error("该部门包含未停用的子部门！");
        }
        dept.setUpdateBy(getLoginName());
        return toAjax(deptService.updateDept(dept));
    }

    /**
     * 保存部门排序
      *
      * <p>请求方式：HTTP　路径：/updateSort</p>
      * <p>权限标识：system:dept:edit</p>
      * @param deptIds 请求参数
      * @param orderNums 请求参数
      * @return AjaxResult
     */
    @Log(title = "保存部门排序", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:dept:edit')")
    @PostMapping("/updateSort")
    @ResponseBody
    public AjaxResult updateSort(@RequestParam String[] deptIds, @RequestParam String[] orderNums)
    {
        deptService.updateDeptSort(deptIds, orderNums);
        return success();
    }

    /**
     * 删除
      *
      * <p>请求方式：HTTP　路径：/remove/{deptId}</p>
      * <p>权限标识：system:dept:remove</p>
      * @param @PathVariable("deptId" 请求参数
      * @return AjaxResult
     */
    @Log(title = "部门管理", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('system:dept:remove')")
    @PostMapping("/remove/{deptId}")
    @ResponseBody
    public AjaxResult remove(@PathVariable("deptId") Long deptId)
    {
        if (deptService.selectDeptCount(deptId) > 0)
        {
            return AjaxResult.warn("存在下级部门,不允许删除");
        }
        if (deptService.checkDeptExistUser(deptId))
        {
            return AjaxResult.warn("部门存在用户,不允许删除");
        }
        deptService.checkDeptDataScope(deptId);
        return toAjax(deptService.deleteDeptById(deptId));
    }

    /**
     * 校验部门名称
      *
      * <p>请求方式：HTTP　路径：/checkDeptNameUnique</p>
      * @param dept 请求参数
      * @return boolean
     */
    @PostMapping("/checkDeptNameUnique")
    @ResponseBody
    public boolean checkDeptNameUnique(SysDept dept)
    {
        return deptService.checkDeptNameUnique(dept);
    }

    /**
     * 选择部门树
     * 
     * @param deptId 部门ID
     * @param excludeId 排除ID
     */
    @PreAuthorize("@ss.hasPermi('system:dept:list')")
    @GetMapping(value = { "/selectDeptTree/{deptId}", "/selectDeptTree/{deptId}/{excludeId}" })
    public String selectDeptTree(@PathVariable("deptId") Long deptId, @PathVariable(value = "excludeId", required = false) Long excludeId, ModelMap mmap)
    {
        deptService.checkDeptDataScope(deptId);
        mmap.put("dept", deptService.selectDeptById(deptId));
        mmap.put("excludeId", excludeId);
        return prefix + "/tree";
    }

    /**
     * 加载部门列表树（排除下级）
      *
      * <p>请求方式：HTTP　路径：/treeData/{excludeId}</p>
      * <p>权限标识：system:dept:list</p>
      * @param "excludeId" 请求参数
      * @param false 请求参数
      * @return List<Ztree>
     */
    @PreAuthorize("@ss.hasPermi('system:dept:list')")
    @GetMapping("/treeData/{excludeId}")
    @ResponseBody
    public List<Ztree> treeDataExcludeChild(@PathVariable(value = "excludeId", required = false) Long excludeId)
    {
        SysDept dept = new SysDept();
        dept.setExcludeId(excludeId);
        List<Ztree> ztrees = deptService.selectDeptTreeExcludeChild(dept);
        return ztrees;
    }
}
