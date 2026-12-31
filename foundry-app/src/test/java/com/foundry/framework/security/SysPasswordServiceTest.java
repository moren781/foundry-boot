package com.foundry.framework.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.common.utils.security.Md5Utils;
import com.foundry.framework.security.service.SysPasswordService;
import com.foundry.system.service.ISysUserService;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class SysPasswordServiceTest
{
    private SysPasswordService newService(ISysUserService userService)
    {
        SysPasswordService service = new SysPasswordService();
        ReflectionTestUtils.setField(service, "passwordEncoder", new BCryptPasswordEncoder());
        ReflectionTestUtils.setField(service, "userService", userService);
        ReflectionTestUtils.setField(service, "maxRetryCount", "5");
        return service;
    }

    @Test
    void legacyMd5MatchesAndUpgradesToBCrypt()
    {
        ISysUserService userService = mock(ISysUserService.class);
        SysPasswordService service = newService(userService);
        SysUser user = new SysUser();
        user.setUserId(1L);
        user.setLoginName("admin");
        user.setSalt("85dc35");
        user.setPassword(Md5Utils.hash("admin" + "123456" + "85dc35"));

        assertFalse(SysPasswordService.isBCrypt(user.getPassword()));
        assertTrue(service.matches(user, "123456"));
        assertFalse(service.matches(user, "wrongpass"));

        service.upgradePasswordIfNeeded(user, "123456");
        assertTrue(SysPasswordService.isBCrypt(user.getPassword()));
        assertTrue(service.matches(user, "123456"));
        verify(userService).resetUserPwd(user);
    }

    @Test
    void newPasswordUsesBCrypt()
    {
        SysPasswordService service = newService(mock(ISysUserService.class));
        String hash = service.encryptPassword("admin", "123456", "ignored");
        assertNotNull(hash);
        assertTrue(SysPasswordService.isBCrypt(hash));
    }
}
