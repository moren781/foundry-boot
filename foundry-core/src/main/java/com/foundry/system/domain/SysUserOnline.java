package com.foundry.system.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.Size;
import java.util.Date;
import com.foundry.common.core.domain.BaseEntity;
import com.foundry.common.enums.OnlineStatus;

/**
 * 当前在线会话信息（由 Spring Security SessionRegistry 构建）
 *
 * @author itorac
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysUserOnline extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 用户会话id */
    private String sessionId;

    /** 部门名称 */
    @Size(max = 50, message = "部门名称不能超过50个字符")
    private String deptName;

    /** 登录名称 */
    @Size(max = 50, message = "登录名称不能超过50个字符")
    private String loginName;

    /** 登录IP地址 */
    @Size(max = 128, message = "IP地址不能超过128个字符")
    private String ipaddr;

    /** 登录地址 */
    @Size(max = 255, message = "登录地点不能超过255个字符")
    private String loginLocation;

    /** 浏览器类型 */
    @Size(max = 50, message = "浏览器不能超过50个字符")
    private String browser;

    /** 操作系统 */
    @Size(max = 50, message = "操作系统不能超过50个字符")
    private String os;

    /** session创建时间 */
    private Date startTimestamp;

    /** session最后访问时间 */
    private Date lastAccessTime;

    /** 超时时间，单位为毫秒 */
    private Long expireTime;

    /** 在线状态 */
    private OnlineStatus status = OnlineStatus.on_line;
}
