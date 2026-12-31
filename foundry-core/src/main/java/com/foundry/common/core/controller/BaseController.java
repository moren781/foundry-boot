package com.foundry.common.core.controller;

import lombok.extern.slf4j.Slf4j;
import java.beans.PropertyEditorSupport;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.foundry.common.constant.SecurityConstants;
import com.foundry.common.core.domain.AjaxResult;
import com.foundry.common.core.domain.AjaxResult.Type;
import com.foundry.common.exception.ServiceException;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.common.core.page.PageDomain;
import com.foundry.common.core.page.TableDataInfo;
import com.foundry.common.core.page.TableSupport;
import com.foundry.common.utils.DateUtils;
import com.foundry.common.utils.PageUtils;
import com.foundry.common.utils.ServletUtils;
import com.foundry.common.utils.AuthUtils;
import com.foundry.common.utils.StringUtils;
import com.foundry.common.utils.sql.SqlUtil;
import com.foundry.framework.security.LoginUser;
import com.foundry.framework.web.service.I18nHelper;

/**
 * web层通用数据处理
 * 
 * @author itorac
 */
@Slf4j
public class BaseController
{
    @Autowired(required = false)
    private I18nHelper i18nHelper;

    /**
     * 为 Vue 3 页面统一注入服务端上下文（权限码、角色、语言、CSRF Token）
     */
    @ModelAttribute
    public void injectVueContext(ModelMap mmap)
    {
        LoginUser loginUser = AuthUtils.getLoginUser();
        mmap.put("vuePermissions", loginUser == null ? Collections.emptySet() : loginUser.getPermissions());
        mmap.put("vueRoles", loginUser == null ? Collections.emptySet() : loginUser.getRoles());
        mmap.put("vueLoginName", loginUser == null ? "" : loginUser.getUsername());
        mmap.put("vueIsAdmin", loginUser != null && loginUser.isAdmin());
        mmap.put("vueLang", i18nHelper == null ? "zh" : i18nHelper.lang());
        HttpSession session = getSession();
        Object token = session.getAttribute(SecurityConstants.CSRF_TOKEN);
        if (token == null)
        {
            token = ServletUtils.generateToken();
            session.setAttribute(SecurityConstants.CSRF_TOKEN, token);
        }
        mmap.put("csrfToken", token);
    }

    /**
     * 校验删除/批量操作的ID参数
     * <p>要求：非空、逗号分隔、每项均为正整数，且数量不超过500，避免空集合导致非法SQL或误删。</p>
     *
     * @param ids 逗号分隔的ID字符串
     * @return 规范化后的ID字符串（去除空格）
     * @throws ServiceException 参数为空或格式非法时抛出，由全局异常处理器返回友好提示
     */
    protected String validateIds(String ids)
    {
        if (StringUtils.isEmpty(ids))
        {
            throw new ServiceException("请选择要操作的数据");
        }
        String[] arr = ids.split(",");
        if (arr.length > 500)
        {
            throw new ServiceException("一次最多操作500条数据");
        }
        StringBuilder sb = new StringBuilder();
        for (String id : arr)
        {
            String v = id.trim();
            if (v.isEmpty() || !v.matches("\\d{1,19}"))
            {
                throw new ServiceException("ID格式不正确：" + id);
            }
            if (sb.length() > 0)
            {
                sb.append(",");
            }
            sb.append(v);
        }
        return sb.toString();
    }

    /**
     * 将前台传递过来的日期格式的字符串，自动转化为Date类型
     */
    @InitBinder
    public void initBinder(WebDataBinder binder)
    {
        // Date 类型转换
        binder.registerCustomEditor(Date.class, new PropertyEditorSupport()
        {
            @Override
            public void setAsText(String text)
            {
                setValue(DateUtils.parseDate(text));
            }
        });
    }

    /**
     * 设置请求分页数据
     */
    protected void startPage()
    {
        PageUtils.startPage();
    }

    /**
     * 设置请求排序数据
     */
    protected void startOrderBy()
    {
        PageDomain pageDomain = TableSupport.buildPageRequest();
        if (StringUtils.isNotEmpty(pageDomain.getOrderBy()))
        {
            String orderBy = SqlUtil.escapeOrderBySql(pageDomain.getOrderBy());
            PageHelper.orderBy(orderBy);
        }
    }

    /**
     * 清理分页的线程变量
     */
    protected void clearPage()
    {
        PageUtils.clearPage();
    }

    /**
     * 获取request
     */
    public HttpServletRequest getRequest()
    {
        return ServletUtils.getRequest();
    }

    /**
     * 获取response
     */
    public HttpServletResponse getResponse()
    {
        return ServletUtils.getResponse();
    }

    /**
     * 获取session
     */
    public HttpSession getSession()
    {
        return getRequest().getSession();
    }

    /**
     * 响应请求分页数据
     */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    protected TableDataInfo getDataTable(List<?> list)
    {
        TableDataInfo rspData = new TableDataInfo();
        rspData.setCode(0);
        rspData.setRows(list);
        rspData.setTotal(new PageInfo(list).getTotal());
        return rspData;
    }

    /**
     * 响应返回结果
     * 
     * @param rows 影响行数
     * @return 操作结果
     */
    protected AjaxResult toAjax(int rows)
    {
        return rows > 0 ? success() : error();
    }

    /**
     * 响应返回结果
     * 
     * @param result 结果
     * @return 操作结果
     */
    protected AjaxResult toAjax(boolean result)
    {
        return result ? success() : error();
    }

    /**
     * 返回成功
     */
    public AjaxResult success()
    {
        return AjaxResult.success();
    }

    /**
     * 返回失败消息
     */
    public AjaxResult error()
    {
        return AjaxResult.error();
    }

    /**
     * 返回成功消息
     */
    public AjaxResult success(String message)
    {
        return AjaxResult.success(message);
    }

    /**
     * 返回成功数据
     */
    public static AjaxResult success(Object data)
    {
        return AjaxResult.success("操作成功", data);
    }

    /**
     * 返回失败消息
     */
    public AjaxResult error(String message)
    {
        return AjaxResult.error(message);
    }

    /**
     * 返回错误码消息
     */
    public AjaxResult error(Type type, String message)
    {
        return new AjaxResult(type, message);
    }

    /**
     * 页面跳转
     */
    public String redirect(String url)
    {
        return StringUtils.format("redirect:{}", url);
    }

    /**
     * 获取用户缓存信息
     */
    public SysUser getSysUser()
    {
        return AuthUtils.getSysUser();
    }

    /**
     * 设置用户缓存信息
     */
    public void setSysUser(SysUser user)
    {
        AuthUtils.setSysUser(user);
    }

    /**
     * 获取登录用户id
     */
    public Long getUserId()
    {
        return getSysUser().getUserId();
    }

    /**
     * 获取登录用户名
     */
    public String getLoginName()
    {
        return getSysUser().getLoginName();
    }
}
