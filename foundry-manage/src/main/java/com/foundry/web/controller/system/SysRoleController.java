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
import com.foundry.common.constant.Constants;
import com.foundry.common.core.controller.BaseController;
import com.foundry.common.core.domain.AjaxResult;
import com.foundry.common.core.domain.Ztree;
import com.foundry.common.core.domain.entity.SysRole;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.common.core.page.TableDataInfo;
import com.foundry.common.enums.BusinessType;
import com.foundry.common.utils.poi.ExcelUtil;
import com.foundry.framework.security.FoundryAuthorizationCache;
import com.foundry.system.domain.SysUserRole;
import com.foundry.system.service.ISysDeptService;
import com.foundry.system.service.ISysMenuService;
import com.foundry.system.service.ISysRoleService;
import com.foundry.system.service.ISysUserService;

/**
 * 角色信息
 * 
 * @author itorac
 */
@Slf4j
@Controller
@RequestMapping("/manage/system/role")
public class SysRoleController extends BaseController
{
    @Autowired
    private FoundryAuthorizationCache authorizationCache;

    private String prefix = "system/role";

    @Autowired
    private ISysRoleService roleService;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysDeptService deptService;

    @Autowired
    private ISysMenuService menuService;

    /**
     * role
     *
     * <p>请求方式：HTTP</p>
     * <p>权限标识：system:role:view</p>
     * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:role:view')")
    @GetMapping()
    public String role()
    {
        return prefix + "/role";
    }

    /**
     * 查询列表
     *
     * <p>请求方式：HTTP　路径：/list</p>
     * <p>权限标识：system:role:list</p>
     * @param role 请求参数
     * @return TableDataInfo
     */
    @PreAuthorize("@ss.hasPermi('system:role:list')")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(SysRole role)
    {
        startPage();
        List<SysRole> list = roleService.selectRoleList(role);
        return getDataTable(list);
    }

    /**
     * 导出（角色管理）
     *
     * <p>请求方式：HTTP　路径：/export</p>
     * <p>权限标识：system:role:export</p>
     * @param role 请求参数
     * @return AjaxResult
     */
    @Log(title = "角色管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:role:export')")
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(SysRole role)
    {
        List<SysRole> list = roleService.selectRoleList(role);
        ExcelUtil<SysRole> util = new ExcelUtil<SysRole>(SysRole.class);
        return util.exportExcel(list, "角色数据");
    }

    /**
     * 新增角色
      *
      * <p>请求方式：HTTP　路径：/add</p>
      * <p>权限标识：system:role:add</p>
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:role:add')")
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存角色
      *
      * <p>请求方式：HTTP　路径：/add</p>
      * <p>权限标识：system:role:add</p>
      * @param role 请求参数
      * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:role:add')")
    @Log(title = "角色管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(@Validated SysRole role)
    {
        if (!roleService.checkRoleNameUnique(role))
        {
            return error("新增角色'" + role.getRoleName() + "'失败，角色名称已存在");
        }
        else if (!roleService.checkRoleKeyUnique(role))
        {
            return error("新增角色'" + role.getRoleName() + "'失败，角色权限已存在");
        }
        role.setCreateBy(getLoginName());
        authorizationCache.clearAll();
        return toAjax(roleService.insertRole(role));

    }

    /**
     * 修改角色
      *
      * <p>请求方式：HTTP　路径：/edit/{roleId}</p>
      * <p>权限标识：system:role:edit</p>
      * @param @PathVariable("roleId" 请求参数
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @GetMapping("/edit/{roleId}")
    public String edit(@PathVariable("roleId") Long roleId, ModelMap mmap)
    {
        roleService.checkRoleDataScope(roleId);
        SysRole role = roleService.selectRoleById(roleId);
        if (role == null)
        {
            return "error/404";
        }
        mmap.put("role", role);
        return prefix + "/edit";
    }

    /**
     * 修改保存角色
      *
      * <p>请求方式：HTTP　路径：/edit</p>
      * <p>权限标识：system:role:edit</p>
      * @param role 请求参数
      * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(@Validated SysRole role)
    {
        roleService.checkRoleAllowed(role);
        roleService.checkRoleDataScope(role.getRoleId());
        if (!roleService.checkRoleNameUnique(role))
        {
            return error("修改角色'" + role.getRoleName() + "'失败，角色名称已存在");
        }
        else if (!roleService.checkRoleKeyUnique(role))
        {
            return error("修改角色'" + role.getRoleName() + "'失败，角色权限已存在");
        }
        role.setUpdateBy(getLoginName());
        authorizationCache.clearAll();
        return toAjax(roleService.updateRole(role));
    }

    /**
     * 角色分配数据权限
      *
      * <p>请求方式：HTTP　路径：/authDataScope/{roleId}</p>
      * @param @PathVariable("roleId" 请求参数
      * @return 视图名称
     */
    @GetMapping("/authDataScope/{roleId}")
    public String authDataScope(@PathVariable("roleId") Long roleId, ModelMap mmap)
    {
        roleService.checkRoleDataScope(roleId);
        mmap.put("role", roleService.selectRoleById(roleId));
        return prefix + "/dataScope";
    }

    /**
     * 保存角色分配数据权限
      *
      * <p>请求方式：HTTP　路径：/authDataScope</p>
      * <p>权限标识：system:role:edit</p>
      * @param role 请求参数
      * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @PostMapping("/authDataScope")
    @ResponseBody
    public AjaxResult authDataScopeSave(SysRole role)
    {
        roleService.checkRoleAllowed(role);
        roleService.checkRoleDataScope(role.getRoleId());
        role.setUpdateBy(getLoginName());
        if (roleService.authDataScope(role) > 0)
        {
            setSysUser(userService.selectUserById(getUserId()));
            return success();
        }
        return error();
    }

    /**
     * 删除（角色管理）
     *
     * <p>请求方式：HTTP　路径：/remove</p>
     * <p>权限标识：system:role:remove</p>
     * @param ids 请求参数
     * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:role:remove')")
    @Log(title = "角色管理", businessType = BusinessType.DELETE)
    @PostMapping("/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        ids = validateIds(ids);
        return toAjax(roleService.deleteRoleByIds(ids));
    }

    /**
     * 校验角色名称
      *
      * <p>请求方式：HTTP　路径：/checkRoleNameUnique</p>
      * @param role 请求参数
      * @return boolean
     */
    @PostMapping("/checkRoleNameUnique")
    @ResponseBody
    public boolean checkRoleNameUnique(SysRole role)
    {
        return roleService.checkRoleNameUnique(role);
    }

    /**
     * 校验角色权限
      *
      * <p>请求方式：HTTP　路径：/checkRoleKeyUnique</p>
      * @param role 请求参数
      * @return boolean
     */
    @PostMapping("/checkRoleKeyUnique")
    @ResponseBody
    public boolean checkRoleKeyUnique(SysRole role)
    {
        return roleService.checkRoleKeyUnique(role);
    }

    /**
     * 选择菜单树
      *
      * <p>请求方式：HTTP　路径：/selectMenuTree</p>
      * @return 视图名称
     */
    @GetMapping("/selectMenuTree")
    @ResponseBody
    public List<Ztree> selectMenuTree()
    {
        return menuService.menuTreeData(getUserId());
    }

    /**
     * 角色状态修改
      *
      * <p>请求方式：HTTP　路径：/changeStatus</p>
      * <p>权限标识：system:role:edit</p>
      * @param role 请求参数
      * @return AjaxResult
     */
    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @PostMapping("/changeStatus")
    @ResponseBody
    public AjaxResult changeStatus(SysRole role)
    {
        roleService.checkRoleAllowed(role);
        roleService.checkRoleDataScope(role.getRoleId());
        return toAjax(roleService.changeStatus(role));
    }

    /**
     * 分配用户
      *
      * <p>请求方式：HTTP　路径：/authUser/{roleId}</p>
      * <p>权限标识：system:role:edit</p>
      * @param @PathVariable("roleId" 请求参数
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @GetMapping("/authUser/{roleId}")
    public String authUser(@PathVariable("roleId") Long roleId, ModelMap mmap)
    {
        roleService.checkRoleDataScope(roleId);
        mmap.put("role", roleService.selectRoleById(roleId));
        return prefix + "/authUser";
    }

    /**
     * 查询已分配用户角色列表
      *
      * <p>请求方式：HTTP　路径：/authUser/allocatedList</p>
      * <p>权限标识：system:role:list</p>
      * @param user 请求参数
      * @return TableDataInfo
     */
    @PreAuthorize("@ss.hasPermi('system:role:list')")
    @PostMapping("/authUser/allocatedList")
    @ResponseBody
    public TableDataInfo allocatedList(SysUser user)
    {
        startPage();
        List<SysUser> list = userService.selectAllocatedList(user);
        return getDataTable(list);
    }

    /**
     * 取消授权
      *
      * <p>请求方式：HTTP　路径：/authUser/cancel</p>
      * <p>权限标识：system:role:edit</p>
      * @param userRole 请求参数
      * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @PostMapping("/authUser/cancel")
    @ResponseBody
    public AjaxResult cancelAuthUser(SysUserRole userRole)
    {
        authorizationCache.clearAll();
        return toAjax(roleService.deleteAuthUser(userRole));
    }

    /**
     * 批量取消授权
      *
      * <p>请求方式：HTTP　路径：/authUser/cancelAll</p>
      * <p>权限标识：system:role:edit</p>
      * @param roleId 请求参数
      * @param userIds 请求参数
      * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @PostMapping("/authUser/cancelAll")
    @ResponseBody
    public AjaxResult cancelAuthUserAll(Long roleId, String userIds)
    {
        authorizationCache.clearAll();
        return toAjax(roleService.deleteAuthUsers(roleId, userIds));
    }

    /**
     * 选择用户
      *
      * <p>请求方式：HTTP　路径：/authUser/selectUser/{roleId}</p>
      * <p>权限标识：system:role:list</p>
      * @param @PathVariable("roleId" 请求参数
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:role:list')")
    @GetMapping("/authUser/selectUser/{roleId}")
    public String selectUser(@PathVariable("roleId") Long roleId, ModelMap mmap)
    {
        mmap.put("role", roleService.selectRoleById(roleId));
        return prefix + "/selectUser";
    }

    /**
     * 查询未分配用户角色列表
      *
      * <p>请求方式：HTTP　路径：/authUser/unallocatedList</p>
      * <p>权限标识：system:role:list</p>
      * @param user 请求参数
      * @return TableDataInfo
     */
    @PreAuthorize("@ss.hasPermi('system:role:list')")
    @PostMapping("/authUser/unallocatedList")
    @ResponseBody
    public TableDataInfo unallocatedList(SysUser user)
    {
        startPage();
        List<SysUser> list = userService.selectUnallocatedList(user);
        return getDataTable(list);
    }

    /**
     * 批量选择用户授权
      *
      * <p>请求方式：HTTP　路径：/authUser/selectAll</p>
      * <p>权限标识：system:role:edit</p>
      * @param roleId 请求参数
      * @param userIds 请求参数
      * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @PostMapping("/authUser/selectAll")
    @ResponseBody
    public AjaxResult selectAuthUserAll(Long roleId, String userIds)
    {
        roleService.checkRoleDataScope(roleId);
        authorizationCache.clearAll();
        return toAjax(roleService.insertAuthUsers(roleId, userIds));
    }

    /**
     * 加载角色部门（数据权限）列表树
      *
      * <p>请求方式：HTTP　路径：/deptTreeData</p>
      * <p>权限标识：system:role:edit</p>
      * @param role 请求参数
      * @return List<Ztree>
     */
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @GetMapping("/deptTreeData")
    @ResponseBody
    public List<Ztree> deptTreeData(SysRole role)
    {
        List<Ztree> ztrees = deptService.roleDeptTreeData(role);
        return ztrees;
    }

    /**
     * 查看角色详情
      *
      * <p>请求方式：HTTP　路径：/view/{roleId}</p>
      * <p>权限标识：system:role:list</p>
      * @param @PathVariable("roleId" 请求参数
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:role:list')")
    @GetMapping("/view/{roleId}")
    public String view(@PathVariable("roleId") Long roleId, ModelMap mmap)
    {
        roleService.checkRoleDataScope(roleId);
        SysRole role = roleService.selectRoleById(roleId);
        mmap.put("role", role);
        // 菜单权限
        mmap.put("menuTree", menuService.roleMenuTreeData(role, getUserId()));
        // 数据权限部门：仅自定义数据权限时传已勾选部门节点
        if (Constants.Dept.DATA_SCOPE_CUSTOM.equals(role.getDataScope()))
        {
            List<Ztree> deptTree = deptService.roleDeptTreeData(role);
            mmap.put("deptTree", deptTree);
        }
        // 关联用户数量
        mmap.put("userCount", roleService.countUserRoleByRoleId(roleId));
        return prefix + "/view";
    }
}