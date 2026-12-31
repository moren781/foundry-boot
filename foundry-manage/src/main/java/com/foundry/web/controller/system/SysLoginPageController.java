package com.foundry.web.controller.system;

import org.springframework.security.access.prepost.PreAuthorize;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.foundry.common.core.controller.BaseController;
import com.foundry.common.core.domain.AjaxResult;
import com.foundry.common.utils.AuthUtils;
import com.foundry.framework.web.service.LoginPageService;

/**
 * 登录页配置
 *
 * @author itorac
 */
@Slf4j
@Controller
@RequestMapping("/manage/system/loginPage")
public class SysLoginPageController extends BaseController
{
    private static final String PREFIX = "system/loginPage";

    @Autowired
    private LoginPageService loginPageService;

    /** 配置页面 */
    @GetMapping
    @PreAuthorize("@ss.hasPermi('system:loginPage:view')")
    public String page(ModelMap mmap)
    {
        List<Row> rows = new ArrayList<Row>();
        for (LoginPageService.Field f : LoginPageService.FIELDS)
        {
            rows.add(new Row(f.key, f.label, loginPageService.currentValue(f.key, "zh"),
                    loginPageService.currentValue(f.key, "en"), f.zh, f.en));
        }
        mmap.put("rows", rows);
        return PREFIX + "/loginPage";
    }

    /** 保存配置 */
    @PostMapping("/save")
    @ResponseBody
    @PreAuthorize("@ss.hasPermi('system:loginPage:edit')")
    public AjaxResult save(String keys, String zhValues, String enValues)
    {
        String[] keyArr = keys == null ? new String[0] : keys.split("\\|\\|");
        String[] zhArr = zhValues == null ? new String[0] : zhValues.split("\\|\\|");
        String[] enArr = enValues == null ? new String[0] : enValues.split("\\|\\|");
        String operator = AuthUtils.getSysUser() == null ? "admin" : AuthUtils.getSysUser().getLoginName();
        int count = 0;
        for (int i = 0; i < keyArr.length && i < zhArr.length; i++)
        {
            String key = keyArr[i].trim();
            if (key.isEmpty())
            {
                continue;
            }
            String en = i < enArr.length ? enArr[i] : "";
            loginPageService.saveValue(key, "zh", zhArr[i], operator);
            loginPageService.saveValue(key, "en", en, operator);
            count++;
        }
        return success("已保存 " + count + " 项配置");
    }

    /** 配置行 */
    public static class Row
    {
        public String key;
        public String label;
        public String zh;
        public String en;
        public String zhDefault;
        public String enDefault;

        public Row(String key, String label, String zh, String en, String zhDefault, String enDefault)
        {
            this.key = key;
            this.label = label;
            this.zh = zh;
            this.en = en;
            this.zhDefault = zhDefault;
            this.enDefault = enDefault;
        }
    }
}
