package com.foundry.common.exception.user;

/**
 * 用户锁定异常类
 * 
 * @author itorac
 */
public class UserBlockedException extends UserException
{
    private static final long serialVersionUID = 1L;

    public UserBlockedException()
    {
        super("user.blocked", null);
    }
}
