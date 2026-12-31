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
import com.foundry.common.annotation.Log;
import com.foundry.common.core.controller.BaseController;
import com.foundry.common.core.domain.AjaxResult;
import com.foundry.common.core.domain.Ztree;
import com.foundry.common.core.domain.entity.SysMenu;
import com.foundry.common.core.domain.entity.SysRole;
import com.foundry.common.enums.BusinessType;
import com.foundry.common.utils.AuthUtils;
import com.foundry.framework.security.FoundryAuthorizationCache;
import com.foundry.system.service.ISysMenuService;

/**
 * 菜单信息
 * 
 * @author itorac
 */
@Slf4j
@Controller
@RequestMapping("/manage/system/menu")
public class SysMenuController extends BaseController
{
    @Autowired
    private FoundryAuthorizationCache authorizationCache;

    private String prefix = "system/menu";

    @Autowired
    private ISysMenuService menuService;

    /**
     * menu
     *
     * <p>请求方式：HTTP</p>
     * <p>权限标识：system:menu:view</p>
     * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:menu:view')")
    @GetMapping()
    public String menu()
    {
        return prefix + "/menu";
    }

    /**
     * 查询列表
     *
     * <p>请求方式：HTTP　路径：/list</p>
     * <p>权限标识：system:menu:list</p>
     * @param menu 请求参数
     * @return List<SysMenu>
     */
    @PreAuthorize("@ss.hasPermi('system:menu:list')")
    @PostMapping("/list")
    @ResponseBody
    public List<SysMenu> list(SysMenu menu)
    {
        Long userId = AuthUtils.getUserId();
        List<SysMenu> menuList = menuService.selectMenuList(menu, userId);
        return menuList;
    }

    /**
     * 删除菜单
      *
      * <p>请求方式：HTTP　路径：/remove/{menuId}</p>
      * <p>权限标识：system:menu:remove</p>
      * @param @PathVariable("menuId" 请求参数
      * @return AjaxResult
     */
    @Log(title = "菜单管理", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('system:menu:remove')")
    @PostMapping("/remove/{menuId}")
    @ResponseBody
    public AjaxResult remove(@PathVariable("menuId") Long menuId)
    {
        if (menuService.selectCountMenuByParentId(menuId) > 0)
        {
            return AjaxResult.warn("存在子菜单,不允许删除");
        }
        if (menuService.selectCountRoleMenuByMenuId(menuId) > 0)
        {
            return AjaxResult.warn("菜单已分配,不允许删除");
        }
        authorizationCache.clearAll();
        return toAjax(menuService.deleteMenuById(menuId));
    }

    /**
     * 新增
      *
      * <p>请求方式：HTTP　路径：/add/{parentId}</p>
      * <p>权限标识：system:menu:add</p>
      * @param @PathVariable("parentId" 请求参数
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:menu:add')")
    @GetMapping("/add/{parentId}")
    public String add(@PathVariable("parentId") Long parentId, ModelMap mmap)
    {
        SysMenu menu = null;
        if (0L != parentId)
        {
            menu = menuService.selectMenuById(parentId);
        }
        else
        {
            menu = new SysMenu();
            menu.setMenuId(0L);
            menu.setMenuName("主目录");
        }
        mmap.put("menu", menu);
        return prefix + "/add";
    }

    /**
     * 新增保存菜单
      *
      * <p>请求方式：HTTP　路径：/add</p>
      * <p>权限标识：system:menu:add</p>
      * @param menu 请求参数
      * @return AjaxResult
     */
    @Log(title = "菜单管理", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:menu:add')")
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(@Validated SysMenu menu)
    {
        if (!menuService.checkMenuNameUnique(menu))
        {
            return error("新增菜单'" + menu.getMenuName() + "'失败，菜单名称已存在");
        }
        menu.setCreateBy(getLoginName());
        authorizationCache.clearAll();
        return toAjax(menuService.insertMenu(menu));
    }

    /**
     * 修改菜单
      *
      * <p>请求方式：HTTP　路径：/edit/{menuId}</p>
      * <p>权限标识：system:menu:edit</p>
      * @param @PathVariable("menuId" 请求参数
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:menu:edit')")
    @GetMapping("/edit/{menuId}")
    public String edit(@PathVariable("menuId") Long menuId, ModelMap mmap)
    {
        mmap.put("menu", menuService.selectMenuById(menuId));
        return prefix + "/edit";
    }

    /**
     * 修改保存菜单
      *
      * <p>请求方式：HTTP　路径：/edit</p>
      * <p>权限标识：system:menu:edit</p>
      * @param menu 请求参数
      * @return AjaxResult
     */
    @Log(title = "菜单管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:menu:edit')")
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(@Validated SysMenu menu)
    {
        if (!menuService.checkMenuNameUnique(menu))
        {
            return error("修改菜单'" + menu.getMenuName() + "'失败，菜单名称已存在");
        }
        else if (menuService.checkParentCycle(menu))
        {
            return error("修改菜单'" + menu.getMenuName() + "'失败，上级菜单不能选择自己或自己的子菜单");
        }
        menu.setUpdateBy(getLoginName());
        authorizationCache.clearAll();
        return toAjax(menuService.updateMenu(menu));
    }

    /**
     * 保存菜单排序
      *
      * <p>请求方式：HTTP　路径：/updateSort</p>
      * <p>权限标识：system:menu:edit</p>
      * @param menuIds 请求参数
      * @param orderNums 请求参数
      * @return AjaxResult
     */
    @Log(title = "保存菜单排序", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:menu:edit')")
    @PostMapping("/updateSort")
    @ResponseBody
    public AjaxResult updateSort(@RequestParam String[] menuIds, @RequestParam String[] orderNums)
    {
        menuService.updateMenuSort(menuIds, orderNums);
        return success();
    }

    /**
     * 选择菜单图标
      *
      * <p>请求方式：HTTP　路径：/icon</p>
      * @return 视图名称
     */
    @GetMapping("/icon")
    public String icon()
    {
        return prefix + "/icon";
    }

    /**
     * 校验菜单名称
      *
      * <p>请求方式：HTTP　路径：/checkMenuNameUnique</p>
      * @param menu 请求参数
      * @return boolean
     */
    @PostMapping("/checkMenuNameUnique")
    @ResponseBody
    public boolean checkMenuNameUnique(SysMenu menu)
    {
        return menuService.checkMenuNameUnique(menu);
    }

    /**
     * 加载角色菜单列表树
      *
      * <p>请求方式：HTTP　路径：/roleMenuTreeData</p>
      * @param role 请求参数
      * @return List<Ztree>
     */
    @GetMapping("/roleMenuTreeData")
    @ResponseBody
    public List<Ztree> roleMenuTreeData(SysRole role)
    {
        Long userId = AuthUtils.getUserId();
        List<Ztree> ztrees = menuService.roleMenuTreeData(role, userId);
        return ztrees;
    }

    /**
     * 加载所有菜单列表树
      *
      * <p>请求方式：HTTP　路径：/menuTreeData</p>
      * @return List<Ztree>
     */
    @GetMapping("/menuTreeData")
    @ResponseBody
    public List<Ztree> menuTreeData()
    {
        Long userId = AuthUtils.getUserId();
        List<Ztree> ztrees = menuService.menuTreeData(userId);
        return ztrees;
    }

    /**
     * 选择菜单树
      *
      * <p>请求方式：HTTP　路径：/selectMenuTree/{menuId}</p>
      * @param @PathVariable("menuId" 请求参数
      * @return 视图名称
     */
    @GetMapping("/selectMenuTree/{menuId}")
    public String selectMenuTree(@PathVariable("menuId") Long menuId, ModelMap mmap)
    {
        mmap.put("menu", menuService.selectMenuById(menuId));
        return prefix + "/tree";
    }
}