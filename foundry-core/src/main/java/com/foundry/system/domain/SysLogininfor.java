package com.foundry.system.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.Size;
import java.util.Date;
import com.foundry.common.annotation.Excel;
import com.foundry.common.annotation.Excel.ColumnType;
import com.foundry.common.core.domain.BaseEntity;

/**
 * 系统访问记录表 sys_logininfor
 * 
 * @author itorac
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysLogininfor extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** ID */
    @Excel(name = "序号", cellType = ColumnType.NUMERIC)
    private Long infoId;

    /** 用户账号 */
    @Excel(name = "用户账号")
    @Size(max = 50, message = "登录名称不能超过50个字符")
    private String loginName;

    /** 登录状态 0成功 1失败 */
    @Excel(name = "登录状态", readConverterExp = "0=成功,1=失败")
    private String status;

    /** 登录IP地址 */
    @Excel(name = "登录地址")
    @Size(max = 128, message = "IP地址不能超过128个字符")
    private String ipaddr;

    /** 登录地点 */
    @Excel(name = "登录地点")
    @Size(max = 255, message = "登录地点不能超过255个字符")
    private String loginLocation;

    /** 浏览器类型 */
    @Excel(name = "浏览器")
    @Size(max = 50, message = "浏览器不能超过50个字符")
    private String browser;

    /** 操作系统 */
    @Excel(name = "操作系统")
    @Size(max = 50, message = "操作系统不能超过50个字符")
    private String os;

    /** 提示消息 */
    @Excel(name = "提示消息")
    @Size(max = 255, message = "消息不能超过255个字符")
    private String msg;

    /** 访问时间 */
    @Excel(name = "访问时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date loginTime;

}