package com.foundry.system.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.Size;
import java.util.Date;
import com.foundry.common.annotation.Excel;
import com.foundry.common.annotation.Excel.ColumnType;
import com.foundry.common.core.domain.BaseEntity;

/**
 * 操作日志记录表 oper_log
 * 
 * @author itorac
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysOperLog extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 日志主键 */
    @Excel(name = "操作序号", cellType = ColumnType.NUMERIC)
    private Long operId;

    /** 操作模块 */
    @Excel(name = "操作模块")
    @Size(max = 50, message = "标题不能超过50个字符")
    private String title;

    /** 业务类型（0其它 1新增 2修改 3删除） */
    @Excel(name = "业务类型", readConverterExp = "0=其它,1=新增,2=修改,3=删除,4=授权,5=导出,6=导入,7=强退,8=生成代码,9=清空数据")
    private Integer businessType;

    /** 业务类型数组 */
    private Integer[] businessTypes;

    /** 请求方法 */
    @Excel(name = "请求方法")
    @Size(max = 200, message = "方法不能超过200个字符")
    private String method;

    /** 请求方式 */
    @Excel(name = "请求方式")
    @Size(max = 10, message = "请求方式不能超过10个字符")
    private String requestMethod;

    /** 操作类别（0其它 1后台用户 2手机端用户） */
    @Excel(name = "操作类别", readConverterExp = "0=其它,1=后台用户,2=手机端用户")
    private Integer operatorType;

    /** 操作人员 */
    @Excel(name = "操作人员")
    @Size(max = 50, message = "操作人不能超过50个字符")
    private String operName;

    /** 部门名称 */
    @Excel(name = "部门名称")
    @Size(max = 50, message = "部门名称不能超过50个字符")
    private String deptName;

    /** 请求url */
    @Excel(name = "请求地址")
    @Size(max = 255, message = "操作地址不能超过255个字符")
    private String operUrl;

    /** 操作地址 */
    @Excel(name = "操作地址")
    @Size(max = 128, message = "操作IP不能超过128个字符")
    private String operIp;

    /** 操作地点 */
    @Excel(name = "操作地点")
    @Size(max = 255, message = "操作地点不能超过255个字符")
    private String operLocation;

    /** 请求参数 */
    @Excel(name = "请求参数")
    @Size(max = 2000, message = "操作参数不能超过2000个字符")
    private String operParam;

    /** 返回参数 */
    @Excel(name = "返回参数")
    @Size(max = 2000, message = "返回结果不能超过2000个字符")
    private String jsonResult;

    /** 操作状态（0正常 1异常） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=异常")
    private Integer status;

    /** 错误消息 */
    @Excel(name = "错误消息")
    @Size(max = 2000, message = "ErrorMsg不能超过2000个字符")
    private String errorMsg;

    /** 操作时间 */
    @Excel(name = "操作时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date operTime;

    /** 消耗时间 */
    @Excel(name = "消耗时间", suffix = "毫秒")
    private Long costTime;

}
