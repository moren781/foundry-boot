package com.foundry.framework.security.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import com.foundry.common.constant.Constants;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.common.exception.user.UserPasswordNotMatchException;
import com.foundry.common.exception.user.UserPasswordRetryLimitExceedException;
import com.foundry.common.utils.MessageUtils;
import com.foundry.common.utils.security.Md5Utils;
import com.foundry.framework.cache.FoundryCacheStore;
import com.foundry.framework.manager.AsyncManager;
import com.foundry.framework.manager.factory.AsyncFactory;
import com.foundry.system.service.ISysUserService;

/**
 * 登录密码校验与重试锁定。
 * <p>兼容旧版 MD5(loginName+password+salt) 密码，新密码与登录成功后的自动升级统一使用 BCrypt。</p>
 *
 * @author itorac
 */
@Slf4j
@Component
public class SysPasswordService
{
    @Value(value = "${user.password.maxRetryCount}")
    private String maxRetryCount;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private FoundryCacheStore cacheStore;

    public void validate(SysUser user, String password)
    {
        String loginName = user.getLoginName();

        long retryCount = cacheStore.increment("login:retry", loginName, 600);
        if (retryCount > Integer.parseInt(maxRetryCount))
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(loginName, Constants.LOGIN_FAIL, MessageUtils.message("user.password.retry.limit.exceed", maxRetryCount)));
            throw new UserPasswordRetryLimitExceedException(Integer.parseInt(maxRetryCount));
        }

        if (!matches(user, password))
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(loginName, Constants.LOGIN_FAIL, MessageUtils.message("user.password.retry.limit.count", retryCount)));
            throw new UserPasswordNotMatchException();
        }
        else
        {
            clearLoginRecordCache(loginName);
        }
    }

    /**
     * 校验密码：自动识别 BCrypt 与历史 MD5 算法
     */
    public boolean matches(SysUser user, String rawPassword)
    {
        if (user == null || user.getPassword() == null || rawPassword == null)
        {
            return false;
        }
        String stored = user.getPassword();
        if (isBCrypt(stored))
        {
            return passwordEncoder.matches(rawPassword, stored);
        }
        return stored.equals(encryptLegacyPassword(user.getLoginName(), rawPassword, user.getSalt()));
    }

    /**
     * 生成新密码哈希（BCrypt）
     */
    public String encryptPassword(String loginName, String password, String salt)
    {
        return passwordEncoder.encode(password);
    }

    /**
     * 登录成功后，若账号仍使用旧版 MD5 哈希，自动升级为 BCrypt 并写回数据库
     */
    public void upgradePasswordIfNeeded(SysUser user, String rawPassword)
    {
        if (user == null || rawPassword == null || isBCrypt(user.getPassword()))
        {
            return;
        }
        String encoded = passwordEncoder.encode(rawPassword);
        user.setSalt("");
        user.setPassword(encoded);
        userService.resetUserPwd(user);
        log.info("用户[{}]密码已由 MD5 自动升级为 BCrypt", user.getLoginName());
    }

    public void clearLoginRecordCache(String loginName)
    {
        cacheStore.remove("login:retry", loginName);
    }

    public static boolean isBCrypt(String hash)
    {
        return hash != null && (hash.startsWith("$2a$") || hash.startsWith("$2b$") || hash.startsWith("$2y$"));
    }

    private static String encryptLegacyPassword(String loginName, String password, String salt)
    {
        return Md5Utils.hash(loginName + password + salt);
    }
}
