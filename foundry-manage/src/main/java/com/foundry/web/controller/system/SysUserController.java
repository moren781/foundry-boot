package com.foundry.web.controller.system;

import org.springframework.security.access.prepost.PreAuthorize;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.stream.Collectors;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import com.foundry.common.annotation.Log;
import com.foundry.common.core.controller.BaseController;
import com.foundry.common.core.domain.AjaxResult;
import com.foundry.common.core.domain.Ztree;
import com.foundry.common.core.domain.entity.SysDept;
import com.foundry.common.core.domain.entity.SysRole;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.common.core.page.TableDataInfo;
import com.foundry.common.core.text.Convert;
import com.foundry.common.enums.BusinessType;
import com.foundry.common.utils.DateUtils;
import com.foundry.common.utils.AuthUtils;
import com.foundry.common.utils.StringUtils;
import com.foundry.common.utils.poi.ExcelUtil;
import com.foundry.framework.security.service.SysPasswordService;
import com.foundry.framework.security.FoundryAuthorizationCache;
import com.foundry.system.service.ISysDeptService;
import com.foundry.system.service.ISysRoleService;
import com.foundry.system.service.ISysUserService;

/**
 * 用户信息
 * 
 * @author itorac
 */
@Slf4j
@Controller
@RequestMapping("/manage/system/user")
public class SysUserController extends BaseController
{
    @Autowired
    private FoundryAuthorizationCache authorizationCache;

    private String prefix = "system/user";

    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysRoleService roleService;
    
    @Autowired
    private ISysDeptService deptService;


    @Autowired
    private SysPasswordService passwordService;

    /**
     * user
     *
     * <p>请求方式：HTTP</p>
     * <p>权限标识：system:user:view</p>
     * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:user:view')")
    @GetMapping()
    public String user()
    {
        return prefix + "/user";
    }

    /**
     * 查询列表
     *
     * <p>请求方式：HTTP　路径：/list</p>
     * <p>权限标识：system:user:list</p>
     * @param user 请求参数
     * @return TableDataInfo
     */
    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(SysUser user)
    {
        startPage();
        List<SysUser> list = userService.selectUserList(user);
        return getDataTable(list);
    }

    /**
     * 导出（用户管理）
     *
     * <p>请求方式：HTTP　路径：/export</p>
     * <p>权限标识：system:user:export</p>
     * @param user 请求参数
     * @return AjaxResult
     */
    @Log(title = "用户管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:user:export')")
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(SysUser user)
    {
        List<SysUser> list = userService.selectUserList(user);
        ExcelUtil<SysUser> util = new ExcelUtil<SysUser>(SysUser.class);
        return util.exportExcel(list, "用户数据");
    }

    @Log(title = "用户管理", businessType = BusinessType.IMPORT)
    @PreAuthorize("@ss.hasPermi('system:user:import')")
    @PostMapping("/importData")
    @ResponseBody
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<SysUser> util = new ExcelUtil<SysUser>(SysUser.class);
        List<SysUser> userList = util.importExcel(file.getInputStream());
        String message = userService.importUser(userList, updateSupport, getLoginName());
        return AjaxResult.success(message);
    }

    /**
     * 下载导入模板
     *
     * <p>请求方式：HTTP　路径：/importTemplate</p>
     * <p>权限标识：system:user:view</p>
     * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:user:view')")
    @GetMapping("/importTemplate")
    @ResponseBody
    public AjaxResult importTemplate()
    {
        ExcelUtil<SysUser> util = new ExcelUtil<SysUser>(SysUser.class);
        return util.importTemplateExcel("用户数据");
    }

    /**
     * 新增用户
      *
      * <p>请求方式：HTTP　路径：/add</p>
      * <p>权限标识：system:user:add</p>
      * @param mmap 请求参数
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:user:add')")
    @GetMapping("/add")
    public String add(ModelMap mmap)
    {
        mmap.put("roles", roleService.selectRoleAll().stream().filter(r -> !r.isAdmin()).collect(Collectors.toList()));
        return prefix + "/add";
    }

    /**
     * 新增保存用户
      *
      * <p>请求方式：HTTP　路径：/add</p>
      * <p>权限标识：system:user:add</p>
      * @param user 请求参数
      * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:user:add')")
    @Log(title = "用户管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(@Validated SysUser user)
    {
        deptService.checkDeptDataScope(user.getDeptId());
        roleService.checkRoleDataScope(user.getRoleIds());
        if (!userService.checkLoginNameUnique(user))
        {
            return error("新增用户'" + user.getLoginName() + "'失败，登录账号已存在");
        }
        else if (StringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(user))
        {
            return error("新增用户'" + user.getLoginName() + "'失败，手机号码已存在");
        }
        else if (StringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(user))
        {
            return error("新增用户'" + user.getLoginName() + "'失败，邮箱账号已存在");
        }
        user.setSalt(AuthUtils.randomSalt());
        user.setPassword(passwordService.encryptPassword(user.getLoginName(), user.getPassword(), user.getSalt()));
        user.setPwdUpdateDate(DateUtils.getNowDate());
        user.setCreateBy(getLoginName());
        return toAjax(userService.insertUser(user));
    }

    /**
     * 修改用户
      *
      * <p>请求方式：HTTP　路径：/edit/{userId}</p>
      * <p>权限标识：system:user:edit</p>
      * @param @PathVariable("userId" 请求参数
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @GetMapping("/edit/{userId}")
    public String edit(@PathVariable("userId") Long userId, ModelMap mmap)
    {
        userService.checkUserDataScope(userId);
        List<SysRole> roles = roleService.selectRolesByUserId(userId);
        SysUser user = userService.selectUserById(userId);
        if (user == null)
        {
            return "error/404";
        }
        mmap.put("user", user);
        mmap.put("roles", AuthUtils.isAdmin(userId) ? roles : roles.stream().filter(r -> !r.isAdmin()).collect(Collectors.toList()));
        return prefix + "/edit";
    }

    /**
     * 查询用户详细
      *
      * <p>请求方式：HTTP　路径：/view/{userId}</p>
      * <p>权限标识：system:user:list</p>
      * @param @PathVariable("userId" 请求参数
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @GetMapping("/view/{userId}")
    public String view(@PathVariable("userId") Long userId, ModelMap mmap)
    {
        userService.checkUserDataScope(userId);
        mmap.put("user", userService.selectUserById(userId));
        mmap.put("roleGroup", userService.selectUserRoleGroup(userId));
        return prefix + "/view";
    }

    /**
     * 修改保存用户
      *
      * <p>请求方式：HTTP　路径：/edit</p>
      * <p>权限标识：system:user:edit</p>
      * @param user 请求参数
      * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(@Validated SysUser user)
    {
        userService.checkUserAllowed(user);
        userService.checkUserDataScope(user.getUserId());
        deptService.checkDeptDataScope(user.getDeptId());
        roleService.checkRoleDataScope(user.getRoleIds());
        if (!userService.checkLoginNameUnique(user))
        {
            return error("修改用户'" + user.getLoginName() + "'失败，登录账号已存在");
        }
        else if (StringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(user))
        {
            return error("修改用户'" + user.getLoginName() + "'失败，手机号码已存在");
        }
        else if (StringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(user))
        {
            return error("修改用户'" + user.getLoginName() + "'失败，邮箱账号已存在");
        }
        user.setUpdateBy(getLoginName());
        authorizationCache.clearAll();
        return toAjax(userService.updateUser(user));
    }

    @PreAuthorize("@ss.hasPermi('system:user:resetPwd')")
    @GetMapping("/resetPwd/{userId}")
    public String resetPwd(@PathVariable("userId") Long userId, ModelMap mmap)
    {
        userService.checkUserDataScope(userId);
        mmap.put("user", userService.selectUserById(userId));
        return prefix + "/resetPwd";
    }

    /**
     * resetPwdSave（重置密码）
     *
     * <p>请求方式：HTTP　路径：/resetPwd</p>
     * <p>权限标识：system:user:resetPwd</p>
     * @param user 请求参数
     * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:user:resetPwd')")
    @Log(title = "重置密码", businessType = BusinessType.UPDATE)
    @PostMapping("/resetPwd")
    @ResponseBody
    public AjaxResult resetPwdSave(SysUser user)
    {
        userService.checkUserAllowed(user);
        userService.checkUserDataScope(user.getUserId());
        user.setSalt(AuthUtils.randomSalt());
        user.setPassword(passwordService.encryptPassword(user.getLoginName(), user.getPassword(), user.getSalt()));
        if (userService.resetUserPwd(user) > 0)
        {
            if (AuthUtils.getUserId().longValue() == user.getUserId().longValue())
            {
                setSysUser(userService.selectUserById(user.getUserId()));
            }
            return success();
        }
        return error();
    }

    /**
     * 进入授权角色页
      *
      * <p>请求方式：HTTP　路径：/authRole/{userId}</p>
      * <p>权限标识：system:user:edit</p>
      * @param @PathVariable("userId" 请求参数
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @GetMapping("/authRole/{userId}")
    public String authRole(@PathVariable("userId") Long userId, ModelMap mmap)
    {
        userService.checkUserDataScope(userId);
        SysUser user = userService.selectUserById(userId);
        // 获取用户所属的角色列表
        List<SysRole> roles = roleService.selectRolesByUserId(userId);
        mmap.put("user", user);
        mmap.put("roles", AuthUtils.isAdmin(userId) ? roles : roles.stream().filter(r -> !r.isAdmin()).collect(Collectors.toList()));
        return prefix + "/authRole";
    }

    /**
     * 查询用户已分配角色（供前端授权弹窗与用户编辑表单回显）
     */
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @GetMapping("/roles/{userId}")
    @ResponseBody
    public List<SysRole> userRoles(@PathVariable("userId") Long userId)
    {
        return roleService.selectRolesByUserId(userId);
    }

    /**
     * 用户授权角色
      *
      * <p>请求方式：HTTP　路径：/authRole/insertAuthRole</p>
      * <p>权限标识：system:user:edit</p>
      * @param userId 请求参数
      * @param roleIds 请求参数
      * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @Log(title = "用户管理", businessType = BusinessType.GRANT)
    @PostMapping("/authRole/insertAuthRole")
    @ResponseBody
    public AjaxResult insertAuthRole(Long userId, Long[] roleIds)
    {
        userService.checkUserDataScope(userId);
        roleService.checkRoleDataScope(roleIds);
        userService.insertUserAuth(userId, roleIds);
        authorizationCache.clearAll();
        return success();
    }

    /**
     * 删除（用户管理）
     *
     * <p>请求方式：HTTP　路径：/remove</p>
     * <p>权限标识：system:user:remove</p>
     * @param ids 请求参数
     * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:user:remove')")
    @Log(title = "用户管理", businessType = BusinessType.DELETE)
    @PostMapping("/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        ids = validateIds(ids);
        if (ArrayUtils.contains(Convert.toLongArray(ids), getUserId()))
        {
            return error("当前用户不能删除");
        }
        return toAjax(userService.deleteUserByIds(ids));
    }

    /**
     * 校验用户名
      *
      * <p>请求方式：HTTP　路径：/checkLoginNameUnique</p>
      * @param user 请求参数
      * @return boolean
     */
    @PostMapping("/checkLoginNameUnique")
    @ResponseBody
    public boolean checkLoginNameUnique(SysUser user)
    {
        return userService.checkLoginNameUnique(user);
    }

    /**
     * 校验手机号码
      *
      * <p>请求方式：HTTP　路径：/checkPhoneUnique</p>
      * @param user 请求参数
      * @return boolean
     */
    @PostMapping("/checkPhoneUnique")
    @ResponseBody
    public boolean checkPhoneUnique(SysUser user)
    {
        return userService.checkPhoneUnique(user);
    }

    /**
     * 校验email邮箱
      *
      * <p>请求方式：HTTP　路径：/checkEmailUnique</p>
      * @param user 请求参数
      * @return boolean
     */
    @PostMapping("/checkEmailUnique")
    @ResponseBody
    public boolean checkEmailUnique(SysUser user)
    {
        return userService.checkEmailUnique(user);
    }

    /**
     * 用户状态修改
      *
      * <p>请求方式：HTTP　路径：/changeStatus</p>
      * <p>权限标识：system:user:edit</p>
      * @param user 请求参数
      * @return AjaxResult
     */
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @PostMapping("/changeStatus")
    @ResponseBody
    public AjaxResult changeStatus(SysUser user)
    {
        userService.checkUserAllowed(user);
        userService.checkUserDataScope(user.getUserId());
        return toAjax(userService.changeStatus(user));
    }

    /**
     * 加载部门列表树
      *
      * <p>请求方式：HTTP　路径：/deptTreeData</p>
      * <p>权限标识：system:user:list</p>
      * @return List<Ztree>
     */
    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @GetMapping("/deptTreeData")
    @ResponseBody
    public List<Ztree> deptTreeData()
    {
        List<Ztree> ztrees = deptService.selectDeptTree(new SysDept());
        return ztrees;
    }

    /**
     * 选择部门树
     * 
     * @param deptId 部门ID
     */
    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @GetMapping("/selectDeptTree/{deptId}")
    public String selectDeptTree(@PathVariable("deptId") Long deptId, ModelMap mmap)
    {
        deptService.checkDeptDataScope(deptId);
        mmap.put("dept", deptService.selectDeptById(deptId));
        return prefix + "/deptTree";
    }
}