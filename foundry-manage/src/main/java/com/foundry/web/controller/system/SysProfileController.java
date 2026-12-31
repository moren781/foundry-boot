package com.foundry.web.controller.system;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import com.foundry.common.annotation.Log;
import com.foundry.common.config.FoundryConfig;
import com.foundry.common.core.controller.BaseController;
import com.foundry.common.core.domain.AjaxResult;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.common.enums.BusinessType;
import com.foundry.common.utils.AuthUtils;
import com.foundry.common.utils.StringUtils;
import com.foundry.common.utils.file.FileUploadUtils;
import com.foundry.common.utils.file.FileUtils;
import com.foundry.common.utils.file.MimeTypeUtils;
import com.foundry.framework.security.service.SysPasswordService;
import com.foundry.system.service.ISysUserService;

/**
 * 个人信息 业务处理
 * 
 * @author itorac
 */
@Controller
@RequestMapping("/manage/system/user/profile")
@Slf4j
public class SysProfileController extends BaseController
{

    private String prefix = "system/user/profile";

    @Autowired
    private ISysUserService userService;
    
    @Autowired
    private SysPasswordService passwordService;

    /**
     * 个人信息
      *
      * <p>请求方式：HTTP</p>
      * @param mmap 请求参数
      * @return 视图名称
     */
    @GetMapping()
    public String profile(ModelMap mmap)
    {
        SysUser user = getSysUser();
        mmap.put("user", user);
        mmap.put("roleGroup", userService.selectUserRoleGroup(user.getUserId()));
        return prefix + "/profile";
    }

    /**
     * checkPassword
     *
     * <p>请求方式：HTTP　路径：/checkPassword</p>
     * @param password 请求参数
     * @return boolean
     */
    @GetMapping("/checkPassword")
    @ResponseBody
    public boolean checkPassword(String password)
    {
        SysUser user = getSysUser();
        return passwordService.matches(user, password);
    }

    /**
     * 重置密码
     *
     * <p>请求方式：HTTP　路径：/resetPwd</p>
     * @param mmap 请求参数
     * @return 视图名称
     */
    @GetMapping("/resetPwd")
    public String resetPwd(ModelMap mmap)
    {
        SysUser user = getSysUser();
        mmap.put("user", userService.selectUserById(user.getUserId()));
        return prefix + "/resetPwd";
    }

    /**
     * 重置密码（重置密码）
     *
     * <p>请求方式：HTTP　路径：/resetPwd</p>
     * @param oldPassword 请求参数
     * @param newPassword 请求参数
     * @return AjaxResult
     */
    @Log(title = "重置密码", businessType = BusinessType.UPDATE)
    @PostMapping("/resetPwd")
    @ResponseBody
    public AjaxResult resetPwd(String oldPassword, String newPassword)
    {
        SysUser user = getSysUser();
        if (!passwordService.matches(user, oldPassword))
        {
            return error("修改密码失败，旧密码错误");
        }
        if (passwordService.matches(user, newPassword))
        {
            return error("新密码不能与旧密码相同");
        }
        user.setSalt(AuthUtils.randomSalt());
        user.setPassword(passwordService.encryptPassword(user.getLoginName(), newPassword, user.getSalt()));
        if (userService.resetUserPwd(user) > 0)
        {
            setSysUser(userService.selectUserById(user.getUserId()));
            return success();
        }
        return error("修改密码异常，请联系管理员");
    }

    /**
     * 修改头像
      *
      * <p>请求方式：HTTP　路径：/avatar</p>
      * @param mmap 请求参数
      * @return 视图名称
     */
    @GetMapping("/avatar")
    public String avatar(ModelMap mmap)
    {
        SysUser user = getSysUser();
        mmap.put("user", userService.selectUserById(user.getUserId()));
        return prefix + "/avatar";
    }

    /**
     * 修改用户
      *
      * <p>请求方式：HTTP　路径：/update</p>
      * @param user 请求参数
      * @return AjaxResult
     */
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PostMapping("/update")
    @ResponseBody
    public AjaxResult update(SysUser user)
    {
        SysUser currentUser = getSysUser();
        currentUser.setUserName(user.getUserName());
        currentUser.setEmail(user.getEmail());
        currentUser.setPhonenumber(user.getPhonenumber());
        currentUser.setSex(user.getSex());
        if (StringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(currentUser))
        {
            return error("修改用户'" + currentUser.getLoginName() + "'失败，手机号码已存在");
        }
        else if (StringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(currentUser))
        {
            return error("修改用户'" + currentUser.getLoginName() + "'失败，邮箱账号已存在");
        }
        if (userService.updateUserInfo(currentUser) > 0)
        {
            setSysUser(userService.selectUserById(currentUser.getUserId()));
            return success();
        }
        return error();
    }

    /**
     * 保存头像
      *
      * <p>请求方式：HTTP　路径：/updateAvatar</p>
      * @param @RequestParam("avatarfile" 请求参数
      * @return AjaxResult
     */
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PostMapping("/updateAvatar")
    @ResponseBody
    public AjaxResult updateAvatar(@RequestParam("avatarfile") MultipartFile file)
    {
        try
        {
            if (!file.isEmpty())
            {
                SysUser currentUser = getSysUser();
                String avatar = FileUploadUtils.upload(FoundryConfig.getAvatarPath(), file, MimeTypeUtils.IMAGE_EXTENSION, true);
                if (userService.updateUserAvatar(currentUser.getUserId(), avatar))
                {
                    String oldAvatar = currentUser.getAvatar();
                    if (StringUtils.isNotEmpty(oldAvatar) && FileUtils.checkAllowDownload(oldAvatar))
                    {
                        FileUtils.deleteFile(FoundryConfig.getProfile() + FileUtils.stripPrefix(oldAvatar));
                    }
                    currentUser.setAvatar(avatar);
                    setSysUser(currentUser);
                    return success();
                }
            }
            return error();
        }
        catch (Exception e)
        {
            log.error("修改头像失败！", e);
            return error(e.getMessage());
        }
    }
}
