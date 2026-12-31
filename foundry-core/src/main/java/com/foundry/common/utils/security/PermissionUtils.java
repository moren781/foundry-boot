package com.foundry.common.utils.security;

import lombok.extern.slf4j.Slf4j;
import java.beans.BeanInfo;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import org.apache.commons.lang3.StringUtils;
import com.foundry.common.constant.PermissionConstants;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.common.utils.AuthUtils;
import com.foundry.common.utils.MessageUtils;

/**
 * permission 工具类
 *
 * @author itorac
 */
@Slf4j
public class PermissionUtils
{
    public static final String VIEW_PERMISSION = "no.view.permission";

    public static final String CREATE_PERMISSION = "no.create.permission";

    public static final String UPDATE_PERMISSION = "no.update.permission";

    public static final String DELETE_PERMISSION = "no.delete.permission";

    public static final String EXPORT_PERMISSION = "no.export.permission";

    public static final String PERMISSION = "no.permission";

    /**
     * 权限错误消息提醒
     */
    public static String getMsg(String permissionsStr)
    {
        String permission = StringUtils.substringBetween(permissionsStr, "[", "]");
        String msg = MessageUtils.message(PERMISSION, permission);
        if (StringUtils.endsWithIgnoreCase(permission, PermissionConstants.ADD_PERMISSION))
        {
            msg = MessageUtils.message(CREATE_PERMISSION, permission);
        }
        else if (StringUtils.endsWithIgnoreCase(permission, PermissionConstants.EDIT_PERMISSION))
        {
            msg = MessageUtils.message(UPDATE_PERMISSION, permission);
        }
        else if (StringUtils.endsWithIgnoreCase(permission, PermissionConstants.REMOVE_PERMISSION))
        {
            msg = MessageUtils.message(DELETE_PERMISSION, permission);
        }
        else if (StringUtils.endsWithIgnoreCase(permission, PermissionConstants.EXPORT_PERMISSION))
        {
            msg = MessageUtils.message(EXPORT_PERMISSION, permission);
        }
        else if (StringUtils.endsWithAny(permission,
                new String[] { PermissionConstants.VIEW_PERMISSION, PermissionConstants.LIST_PERMISSION }))
        {
            msg = MessageUtils.message(VIEW_PERMISSION, permission);
        }
        return msg;
    }

    /**
     * 返回当前登录用户属性值
     */
    public static Object getPrincipalProperty(String property)
    {
        SysUser user = AuthUtils.getSysUser();
        if (user != null)
        {
            try
            {
                BeanInfo bi = Introspector.getBeanInfo(user.getClass());
                for (PropertyDescriptor pd : bi.getPropertyDescriptors())
                {
                    if (pd.getName().equals(property))
                    {
                        return pd.getReadMethod().invoke(user, (Object[]) null);
                    }
                }
            }
            catch (Exception e)
            {
                log.error("Error reading property [{}] from principal of type [{}]", property,
                        user.getClass().getName());
            }
        }
        return null;
    }
}
