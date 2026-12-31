package com.foundry.common.core.domain.model;

import lombok.Data;
/**
 * 用户登录对象
 * 
 * @author itorac
 */
@Data
public class LoginBody
{
    /**
     * 登录名
     */
    private String username;

    /**
     * 用户密码
     */
    private String password;

    /**
     * 记住我
     */
    private Boolean rememberMe = false;

    /**
     * 验证码
     */
    private String validateCode;

}
