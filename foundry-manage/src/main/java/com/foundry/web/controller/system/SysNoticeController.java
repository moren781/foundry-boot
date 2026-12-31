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
import com.foundry.common.core.text.Convert;
import com.foundry.common.enums.BusinessType;
import com.foundry.common.utils.AuthUtils;
import com.foundry.system.domain.SysNotice;
import com.foundry.system.service.ISysNoticeReadService;
import com.foundry.system.service.ISysNoticeService;

/**
 * 公告 信息操作处理
 * 
 * @author itorac
 */
@Slf4j
@Controller
@RequestMapping("/manage/system/notice")
public class SysNoticeController extends BaseController
{
    private String prefix = "system/notice";

    @Autowired
    private ISysNoticeService noticeService;

    @Autowired
    private ISysNoticeReadService noticeReadService;

    /**
     * notice
     *
     * <p>请求方式：HTTP</p>
     * <p>权限标识：system:notice:view</p>
     * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:notice:view')")
    @GetMapping()
    public String notice()
    {
        return prefix + "/notice";
    }

    /**
     * 查询公告列表
      *
      * <p>请求方式：HTTP　路径：/list</p>
      * <p>权限标识：system:notice:list</p>
      * @param notice 请求参数
      * @return TableDataInfo
     */
    @PreAuthorize("@ss.hasPermi('system:notice:list')")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(SysNotice notice)
    {
        startPage();
        List<SysNotice> list = noticeService.selectNoticeList(notice);
        return getDataTable(list);
    }

    /**
     * 新增公告
      *
      * <p>请求方式：HTTP　路径：/add</p>
      * <p>权限标识：system:notice:add</p>
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:notice:add')")
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存公告
      *
      * <p>请求方式：HTTP　路径：/add</p>
      * <p>权限标识：system:notice:add</p>
      * @param notice 请求参数
      * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:notice:add')")
    @Log(title = "通知公告", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(@Validated SysNotice notice)
    {
        notice.setCreateBy(getLoginName());
        return toAjax(noticeService.insertNotice(notice));
    }

    /**
     * 修改公告
      *
      * <p>请求方式：HTTP　路径：/edit/{noticeId}</p>
      * <p>权限标识：system:notice:edit</p>
      * @param @PathVariable("noticeId" 请求参数
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:notice:edit')")
    @GetMapping("/edit/{noticeId}")
    public String edit(@PathVariable("noticeId") Long noticeId, ModelMap mmap)
    {
        mmap.put("notice", noticeService.selectNoticeById(noticeId));
        return prefix + "/edit";
    }

    /**
     * 修改保存公告
      *
      * <p>请求方式：HTTP　路径：/edit</p>
      * <p>权限标识：system:notice:edit</p>
      * @param notice 请求参数
      * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:notice:edit')")
    @Log(title = "通知公告", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(@Validated SysNotice notice)
    {
        notice.setUpdateBy(getLoginName());
        return toAjax(noticeService.updateNotice(notice));
    }

    /**
     * 查询公告详细
      *
      * <p>请求方式：HTTP　路径：/view/{noticeId}</p>
      * @param @PathVariable("noticeId" 请求参数
      * @return 视图名称
     */
    @GetMapping("/view/{noticeId}")
    public String view(@PathVariable("noticeId") Long noticeId, ModelMap mmap)
    {
        mmap.put("notice", noticeService.selectNoticeById(noticeId));
        return prefix + "/view";
    }

    /**
     * 首页顶部公告列表（返回全部正常公告，带当前用户已读标记，最多5条）
      *
      * <p>请求方式：HTTP　路径：/listTop</p>
      * @return AjaxResult
     */
    @GetMapping("/listTop")
    @ResponseBody
    public AjaxResult listTop()
    {
        Long userId = AuthUtils.getSysUser().getUserId();
        List<SysNotice> list = noticeReadService.selectNoticeListWithReadStatus(userId, 5);
        long unreadCount = list.stream().filter(n -> !n.getIsRead()).count();
        AjaxResult result = AjaxResult.success(list);
        result.put("unreadCount", unreadCount);
        return result;
    }

    /**
     * 标记公告已读
      *
      * <p>请求方式：HTTP　路径：/markRead</p>
      * @param noticeId 请求参数
      * @return AjaxResult
     */
    @PostMapping("/markRead")
    @ResponseBody
    public AjaxResult markRead(Long noticeId)
    {
        Long userId = AuthUtils.getSysUser().getUserId();
        noticeReadService.markRead(noticeId, userId);
        return success();
    }

    /**
     * 批量标记已读
      *
      * <p>请求方式：HTTP　路径：/markReadAll</p>
      * @param ids 请求参数
      * @return AjaxResult
     */
    @PostMapping("/markReadAll")
    @ResponseBody
    public AjaxResult markReadAll(String ids)
    {
        Long userId = AuthUtils.getSysUser().getUserId();
        Long[] noticeIds = Convert.toLongArray(ids);
        noticeReadService.markReadBatch(userId, noticeIds);
        return success();
    }

    /**
     * 已读用户页面
      *
      * <p>请求方式：HTTP　路径：/readUsers/{noticeId}</p>
      * <p>权限标识：system:notice:list</p>
      * @param @PathVariable("noticeId" 请求参数
      * @return 视图名称
     */
    @PreAuthorize("@ss.hasPermi('system:notice:list')")
    @GetMapping("/readUsers/{noticeId}")
    public String readUsers(@PathVariable("noticeId") Long noticeId, ModelMap mmap)
    {
        mmap.put("notice", noticeService.selectNoticeById(noticeId));
        return prefix + "/readUsers";
    }

    /**
     * 已读用户列表数据
      *
      * <p>请求方式：HTTP　路径：/readUsers/list</p>
      * <p>权限标识：system:notice:list</p>
      * @param noticeId 请求参数
      * @param searchValue 请求参数
      * @return TableDataInfo
     */
    @PreAuthorize("@ss.hasPermi('system:notice:list')")
    @PostMapping("/readUsers/list")
    @ResponseBody
    public TableDataInfo readUsersList(Long noticeId, String searchValue)
    {
        startPage();
        List<?> list = noticeReadService.selectReadUsersByNoticeId(noticeId, searchValue);
        return getDataTable(list);
    }

    /**
     * 删除公告
      *
      * <p>请求方式：HTTP　路径：/remove</p>
      * <p>权限标识：system:notice:remove</p>
      * @param ids 请求参数
      * @return AjaxResult
     */
    @PreAuthorize("@ss.hasPermi('system:notice:remove')")
    @Log(title = "通知公告", businessType = BusinessType.DELETE)
    @PostMapping("/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        ids = validateIds(ids);
        noticeReadService.deleteByNoticeIds(ids);
        return toAjax(noticeService.deleteNoticeByIds(ids));
    }
}
