package com.foundry.common.exception.user;

import com.foundry.common.exception.base.BaseException;

/**
 * 用户信息异常类
 * 
 * @author itorac
 */
public class UserException extends BaseException
{
    private static final long serialVersionUID = 1L;

    public UserException(String code, Object[] args)
    {
        super("user", code, args, null);
    }
}
