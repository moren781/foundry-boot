/**
 * 后台管理界面英文翻译层
 * 后台界面历史模板均为中文硬编码；当后台语言解析为 en 时，按词典把可见文案翻译为英文，
 * 并通过 MutationObserver 处理表格、弹窗等动态内容；未命中词条保留中文，后续可增量补充词典。
 */
(function () {
    if (window.__ADMIN_I18N_LOADED__) {
        return;
    }
    window.__ADMIN_I18N_LOADED__ = true;
    var lang = String(window.__ADMIN_LANG__ || (document.documentElement.lang || 'zh')).toLowerCase();
    if (lang.indexOf('en') !== 0) {
        return;
    }

    var DICT = {
        /* 菜单 */
        "系统管理": "System Management",
        "系统监控": "System Monitor",
        "用户管理": "User Management",
        "角色管理": "Role Management",
        "菜单管理": "Menu Management",
        "部门管理": "Department Management",
        "字典管理": "Dictionary Management",
        "参数设置": "System Parameters",
        "通知公告": "Notices",
        "日志管理": "Log Management",
        "在线用户": "Online Users",
        "数据监控": "Data Monitor",
        "服务监控": "Service Monitor",
        "缓存监控": "Cache Monitor",
        "操作日志": "Operation Logs",
        "登录日志": "Login Logs",
        "登录页配置": "Login Page Settings",

        /* 字典 / 状态 */
        "上架": "On Shelf", "下架": "Off Shelf", "发布": "Published", "草稿": "Draft",
        "显示": "Visible", "隐藏": "Hidden", "否": "No", "是": "Yes",
        "成功": "Success", "失败": "Failed", "正常": "Normal", "停用": "Disabled",
        "关闭": "Closed", "通知": "Notification", "公告": "Notice", "授权": "Authorize",
        "导出": "Export", "导入": "Import", "强退": "Force Logout", "生成代码": "Generate Code",
        "清空数据": "Clear Data", "其他": "Other", "男": "Male", "女": "Female", "未知": "Unknown",
        "上架状态": "On Shelf", "全部": "All", "所有": "All",

        /* 登录 / 注册 / 首页 */
        "系统登录": "Sign In", "系统注册": "Sign Up", "后台管理系统": "Admin Console",
        "欢迎使用": "Welcome to", "记住我": "Remember Me", "登录": "Sign In", "登录：": "Sign In:",
        "还没有账号？": "No account yet? ", "立即注册": "Register now", "注册": "Sign Up", "注册：": "Sign Up:",
        "已经注册过?": "Already have an account? ", "直接登录": "Sign in", "我已阅读并同意": "I have read and agree to ",
        "使用条款": "Terms of Use",
        "用户名": "Username", "密码": "Password", "验证码": "Captcha", "请输入您的用户名": "Enter your username",
        "请输入您的密码": "Enter your password", "请输入验证码": "Enter captcha", "正在验证登录，请稍候...": "Signing in, please wait...",
        "系统首页": "Dashboard", "管理平台": "Management Platform", "开始使用": "Get Started",
        "当前版本": "Version", "Foundry管理系统": "Foundry Admin",
        "Foundry Boot管理系统": "Foundry Boot", "Foundry Boot": "Foundry Boot",
        "角色权限": "Role Permissions", "部门组织": "Organization", "菜单配置": "Menu Settings", "数据字典": "Data Dictionary", "Foundry管理后台": "Foundry Admin",
        "核心模块": "Core Modules", "权限模型": "RBAC", "响应式": "Responsive",
        "多端适配": "Multi-device", "平台能力": "Platform Capabilities", "内置通用功能，开箱即用": "Built-in features, ready out of the box",
        "统一管理后台用户，支持状态控制、部门归属与个人信息维护。": "Manage admin users with status, department and profile support.",
        "基于角色的细粒度权限控制，支持菜单与按钮级授权和数据范围隔离。": "Role-based fine-grained permissions for menus, buttons and data scopes.",
        "树形组织架构管理，支持多层级部门与数据权限归属。": "Tree-structured organization with multi-level departments and data scopes.",
        "灵活配置菜单结构、路由地址与权限标识，后台可视化维护。": "Configure menu structure, routes and permission keys visually.",
        "集中维护系统枚举数据，统一管理各业务模块的下拉选项与状态值。": "Central dictionary for dropdown options and status values.",
        "系统运行参数统一配置，支持在线修改，无需重启即可生效。": "System parameters configurable online without restart.",
        "发布系统通知与公告信息，支持按范围推送与阅读状态记录。": "Publish notices with read-state tracking.",
        "完整记录登录日志与操作审计，便于安全追溯与问题排查。": "Full login and operation audit logs for traceability.",
        "技术选型": "Tech Stack", "成熟稳定的技术栈": "Mature and Stable Technology",
        "企业级后台管理平台": "Enterprise Admin Platform",
        "本系统是基于 Spring Boot 构建的企业级后台管理平台，提供完善的权限体系、用户与组织管理、日志审计、数据监控等核心能力。采用模块化架构设计，代码结构清晰，便于二次开发与功能扩展，可快速支撑各类业务系统的后台管理需求。": "An enterprise admin platform built on Spring Boot, providing RBAC, user and organization management, audit logs and monitoring. Modular architecture for easy customization and extension.",

        /* 顶部栏 / 通用操作 */
        "个人中心": "Profile", "在线": "Online", "注销": "Sign Out", "锁屏": "Lock Screen",
        "全屏": "Fullscreen", "全屏显示": "Fullscreen", "消息": "Messages", "全部已读": "Mark all read",
        "暂无公告": "No notices", "加载中...": "Loading...", "加载中": "Loading...", "加载失败": "Load failed",
        "切换主题": "Switch Theme", "修改密码": "Change Password", "退出登录": "Sign Out",
        "首页": "Home", "主页": "Home",
        "新增": "Add", "修改": "Edit", "编辑": "Edit", "删除": "Delete", "移除": "Remove",
        "保存": "Save", "保 存": "Save", "关 闭": "Close", "取消": "Cancel", "确定": "OK", "确认": "Confirm",
        "搜索": "Search", "重置": "Reset", "展开": "Expand", "折叠": "Collapse", "展开/折叠": "Expand/Collapse",
        "全选/全不选": "Select All / None", "更多操作": "More", "操作": "Actions", "刷新": "Refresh",
        "刷新缓存": "Refresh Cache", "清空": "Clear", "清除": "Clear", "复制": "Copy", "复制行": "Copy Row",
        "打印": "Print", "状态": "Status", "备注": "Remark", "创建时间": "Create Time", "更新时间": "Update Time",
        "创建者": "Created By", "更新者": "Updated By", "操作人员": "Operator", "操作人员：": "Operator:",
        "上级菜单：": "Parent Menu:", "上级部门：": "Parent Department:", "上级分类：": "Parent Category:",
        "上级类目：": "Parent Category:", "归属部门：": "Department:", "所属分类：": "Category:",
        "所属类目：": "Category:", "用户名称：": "User Name:", "用户昵称：": "Nickname:",
        "登录名称：": "Login Name:", "登录账号：": "Login Account:", "手机号码：": "Mobile:",
        "邮箱：": "Email:", "用户性别：": "Gender:", "用户状态：": "Status:", "角色：": "Role:",
        "角色名称：": "Role Name:", "角色状态：": "Role Status:", "权限字符：": "Permission Key:",
        "权限标识：": "Permission Key:", "菜单名称：": "Menu Name:", "菜单状态：": "Menu Status:",
        "显示排序：": "Display Order:", "显示顺序：": "Display Order:", "排序：": "Order:",
        "部门名称：": "Department Name:", "部门状态：": "Department Status:", "负责人：": "Leader:",
        "联系电话：": "Phone:", "字典名称：": "Dictionary Name:", "字典类型：": "Dictionary Type:",
        "字典状态：": "Dictionary Status:", "字典标签：": "Dictionary Label:", "字典键值：": "Dictionary Value:",
        "字典排序：": "Dictionary Sort:", "回显样式：": "Display Style:", "样式属性：": "CSS Class:",
        "系统内置：": "System Built-in:", "参数名称：": "Parameter Name:", "参数键名：": "Parameter Key:",
        "参数键值：": "Parameter Value:", "关键字：": "Keyword:", "公告标题：": "Notice Title:",
        "公告类型：": "Notice Type:", "公告状态：": "Notice Status:", "公告内容：": "Notice Content:",
        "正文内容：": "Content:", "摘要：": "Summary:", "发布时间：": "Publish Time:", "是否置顶：": "Pinned:",
        "作者：": "Author:", "来源：": "Source:", "信息": "Info", "提示": "Notice", "警告": "Warning",
        "危险": "Danger", "操作成功": "Operation successful", "保存成功": "Saved successfully",
        "删除成功": "Deleted successfully", "新增成功": "Added successfully", "修改成功": "Updated successfully",
        "提交成功": "Submitted successfully", "导入成功": "Imported successfully", "导出成功": "Exported successfully",
        "系统提示": "System Notice", "确认删除": "Confirm Delete", "数据为空": "No data",
        "共": "Total", "条": "items", "条记录": "records", "上一页": "Previous", "下一页": "Next", "跳转": "Go",
        "第": "Page", "页": "", "搜索：": "Search:", "展开菜单": "Expand Menu", "收起菜单": "Collapse Menu",
        "锁定屏幕": "Lock Screen", "退出": "Sign Out", "当前用户": "Current User", "关闭窗口": "Close",

        "基本资料": "Basic Info", "其他信息": "Other Info", "主要": "Primary", "属性": "Attribute",
        "值": "Value", "按钮": "Button", "目录": "Directory", "菜单": "Menu", "操作": "Actions",
        "分配角色": "Assign Roles", "数据权限": "Data Scope", "更多操作": "More",

        /* 表格列名 / 通用标签（补充） */
        "用户ID": "User ID", "产品ID": "Product ID", "角色编号": "Role ID", "日志编号": "Log ID",
        "参数主键": "Param ID", "字典主键": "Dict ID", "会话编号": "Session ID", "访问编号": "Access ID",
        "用户": "User", "部门": "Department", "手机": "Mobile", "邮箱": "Email",
        "用户状态": "Status", "用户性别": "Gender", "用户昵称": "Nickname", "登录名称": "Login Name",
        "用户名称": "Nickname", "所属部门": "Department", "部门名称": "Department Name",
        "角色名称": "Role Name", "角色状态": "Role Status", "权限字符": "Permission Key", "权限标识": "Permission Key",
        "菜单名称": "Menu Name", "菜单类型": "Menu Type", "菜单权限": "Menu Permissions", "菜单选择": "Select Menu",
        "显示顺序": "Display Order", "排序": "Sort", "序号": "No.", "图标": "Icon",
        "字典名称": "Dictionary Name", "字典类型": "Dictionary Type", "字典标签": "Dictionary Label",
        "字典键值": "Dictionary Value", "字典排序": "Dictionary Sort", "字典编码": "Dict Code", "字典数据": "Dictionary Data",
        "参数名称": "Parameter Name", "参数键名": "Parameter Key", "参数键值": "Parameter Value",
        "系统内置": "Built-in", "系统模块": "System Module", "系统默认": "System Default",
        "公告标题": "Notice Title", "公告类型": "Notice Type", "公告状态": "Notice Status", "公告正文": "Notice Content",
        "发布时间": "Publish Time", "发布人": "Publisher", "置顶": "Pinned", "推荐": "Recommended", "可见": "Visible",
        "产品名称": "Product Name", "参考价": "Price", "封面": "Cover", "类目名称": "Category Name",
        "分类名称": "Category Name", "所属分类": "Category", "所属类目": "Category", "顶级分类": "Top Category", "顶级类目": "Top Category",
        "导航名称": "Nav Name", "链接名称": "Link Name", "链接地址": "Link URL", "浏览": "Views", "浏览量": "Views", "阅读时间": "Read Time",
        "SEO 标题": "SEO Title", "SEO 关键词": "SEO Keywords", "SEO 描述": "SEO Description", "爬虫指令": "Robots",
        "创建者": "Created By", "操作人员": "Operator", "操作地址": "Operation IP", "操作地点": "Operation Location",
        "操作时间": "Operation Time", "操作系统": "OS", "浏览器": "Browser", "操作方法": "Method",
        "操作模块": "Module", "操作类型": "Operation Type", "操作状态": "Operation Status", "操作信息": "Operation Message",
        "业务类型": "Business Type", "请求地址": "Request URL", "消耗时间": "Duration",
        "登录地址": "Login IP", "登录地点": "Login Location", "登录时间": "Login Time", "登录状态": "Login Status",
        "最后访问时间": "Last Access Time", "最后登录IP": "Last Login IP", "最后登录时间": "Last Login Time",
        "会话状态": "Session Status", "执行状态": "Execution Status",
        "主机": "Host", "内存": "Memory", "总内存": "Total Memory", "已用内存": "Used Memory", "剩余内存": "Free Memory",
        "磁盘": "Disk", "文件系统": "File System", "盘符类型": "Disk Type", "盘符路径": "Disk Path",
        "总大小": "Total", "可用大小": "Available", "已用大小": "Used", "已用百分比": "Usage", "使用率": "Usage",
        "当前空闲率": "Free Rate", "服务器信息": "Server Info", "服务器名称": "Server Name", "服务器IP": "Server IP",
        "启动时间": "Start Time", "安装路径": "Install Path", "核心数": "Cores", "Java名称": "Java Name", "Java版本": "Java Version",
        "缓存名称": "Cache Name", "缓存键名": "Cache Key", "标题": "Title", "日期": "Date", "类型": "Type", "页面": "Page",
        "值": "Value", "属性": "Attribute", "备注": "Remark", "状态": "Status", "操作": "Actions",
        "基本信息": "Basic Info", "个人资料": "Profile", "主题选择": "Theme Selection", "修改头像": "Change Avatar",
        "上传图像": "Upload Image", "开始时间": "Start Time", "结束时间": "End Time", "默认": "Default",
        "显示搜索": "Show Search", "隐藏搜索": "Hide Search", "父子联动": "Parent-Child Link", "保存排序": "Save Order",
        "关闭全屏": "Exit Fullscreen", "刷新部门": "Refresh Departments", "添加用户": "Add User", "添加参数": "Add Parameter",
        "选择部门": "Select Department", "部门选择": "Department Selection", "选择图标": "Select Icon",
        "新密码": "New Password", "旧密码": "Old Password", "确认密码": "Confirm Password", "再次确认": "Confirm Password",
        "是否刷新": "Refresh", "数据范围": "Data Scope", "全部数据权限": "All Data", "本部门数据权限": "Department Data",
        "本部门及以下数据权限": "Department & Sub-departments", "仅本人数据权限": "Self Only", "自定义数据权限": "Custom Data Scope",
        "一级菜单": "Level 1 Menu", "二级菜单": "Level 2 Menu", "三级菜单": "Level 3 Menu", "四级菜单": "Level 4 Menu",
        "独立价格（可选）": "Custom Price (Optional)", "规格参数 JSON": "Specs JSON", "留空则自动取当前时间": "Leave empty for current time",
        "留空表示面议": "Leave empty for negotiable", "多个关键词用英文逗号分隔": "Comma-separated keywords",
        "请输入手机号码": "Enter mobile number", "请输入用户名称": "Enter user name", "请输入邮箱": "Enter email",
        "请选择分类": "Select category", "请选择类目": "Select category", "---请选择---": "--- Select ---",
        "点击更换验证码": "Click to refresh captcha", "批量取消授权": "Batch Unauthorize",
        "查看已分配用户": "View Assigned Users", "查看已分配菜单": "View Assigned Menus",
        "正在加载...": "Loading...", "加载更多": "Load More", "清理全部": "Clear All", "刷新缓存": "Refresh Cache",
        "异常信息": "Error Info", "操作异常！": "Operation failed!", "暂无内容": "No content",
        "收入": "Income", "总收入": "Total Revenue", "订单": "Orders", "新订单": "New Orders", "产品": "Products", "新闻": "News",
        "活跃用户": "Active Users", "新访客": "New Visitors", "最近一个月": "Last Month",
        "最近一个月订单": "Orders in Last Month", "最近一个月销售额": "Sales in Last Month",
        "内部服务器错误！": "Internal Server Error!", "找不到网页！": "Page Not Found!", "您没有访问权限！": "Access Denied!",
        "安全提示": "Security Notice",
        /* 表单字段与弹窗文本补充 */
        "性别：": "Gender:", "性别": "Gender", "手机号码": "Mobile", "邮箱": "Email",
        "左侧菜单": "Side Menu", "横向菜单": "Top Menu",
        "确认要切换成横向菜单吗？": "Switch to top navigation menu?",
        "确认要切换成左侧菜单吗？": "Switch to side navigation menu?",
        "确定要强制选中用户下线吗？": "Force the selected users offline?",
        "确认要停用用户吗？": "Deactivate this user?",
        "确认要启用用户吗？": "Activate this user?",
        "确认要停用角色吗？": "Deactivate this role?",
        "确认要启用角色吗？": "Activate this role?",
        "确认要取消该用户角色吗？": "Remove this role from the user?",
        "确认要强退选中的": "Force logout selected ",
        "确认要删除选中的": "Delete selected ",
        /* 全面扫描补充：系统UI文案 */
        "站点名称：": "Site Name:", "Logo主文字：": "Logo Main Text:",
        "Logo高亮文字：": "Logo Highlight Text:", "缓存内容：": "Cache Content:", "缓存内容": "Cache Content",
        "缓存列表": "Cache List", "组织机构": "Organization", "磁盘状态": "Disk Status",
        "用户使用率": "User Usage", "系统使用率": "System Usage", "运行参数": "Running Parameters",
        "键名列表": "Key List", "解锁": "Unlock", "请选择": "Please select",
        "没有找到匹配的记录": "No matching records found", "每页显示": "Show per page",
        "运行时长": "Uptime", "系统架构": "Architecture", "详细": "Details", "中文": "Chinese",
        "简体中文（默认）": "Simplified Chinese (Default)", "数据": "Data", "参数": "Parameter",
        "参数值": "Parameter Value", "参数名": "Parameter Name", "导航": "Navigation", "统计": "Statistics",
        "订单": "Orders", "访客": "Visitors", "月": "Month", "年": "Year", "天": "Day", "今天": "Today",
        "全年": "Whole Year", "支付": "Payment", "付款数": "Payments", "订单数": "Order Count",
        "订单总数": "Total Orders", "数据加载中，请稍候...": "Loading data, please wait...",
        /* 登录页配置页字段 */
        "页面标题": "Page Title", "品牌名称": "Brand Name", "欢迎语": "Welcome Text", "心灵标语": "Slogan",
        "表单标题": "Form Title", "用户名占位符": "Username Placeholder", "密码占位符": "Password Placeholder",
        "验证码占位符": "Captcha Placeholder", "登录按钮": "Login Button", "能力列表（每行一条）": "Capabilities (one per line)",
        "在这里配置后台登录/注册页的所有文案，保存后刷新登录页即可生效，无需重启。留空则使用系统默认值。能力列表每行一条。":
          "Configure all login/register page texts here. Changes take effect after refreshing the login page. Leave empty to use defaults. One capability per line.",
        "登录页文案配置：": "Login Page Texts: ",
        "在这里搜索参数键": "Search parameter key here ",
        "（品牌名）、": " (brand name), ",
        "（标语）、": " (slogan), ",
        "（能力列表，每行一条）；英文版在键名后加": " (capabilities, one per line); for English add suffix ",
        "系统运行参数统一配置，在线修改即时生效。登录页品牌、标语、能力列表也在此配置（参数键 login.*）。":
          "System parameters, editable online with immediate effect. Login page brand, slogan and capabilities are also configured here (keys: login.*).",
        "列表": "List", "Java虚拟机信息": "JVM Info", "本地固定磁盘": "Local Fixed Disk",
        "天": "d", "小时": "h", "分钟": "min", "0天0小时0分钟": "0d 0h 0min",
        "在线用户列表": "Online Users", "登录日志列表": "Login Logs", "操作日志列表": "Operation Logs",
        "操作日志详细": "Operation Log Details", "服务器监控": "Server Monitor", "项目路径": "Project Path",
        "离线": "Offline", "异常": "Error", "请求信息": "Request Info", "请求参数": "Request Params",
        "返回参数": "Response Params", "毫秒": "ms"
    };

    // 词典键去除尾部冒号后的简写也自动生效，让“登录名称：”同时匹配表格列名“登录名称”
    (function normalizeDict() {
        var keys = Object.keys(DICT);
        for (var i = 0; i < keys.length; i++) {
            var base = keys[i].replace(/[：:]+$/, '').trim();
            if (base && base !== keys[i] && !Object.prototype.hasOwnProperty.call(DICT, base)) {
                DICT[base] = String(DICT[keys[i]]).replace(/[：:]\s*$/, '');
            }
        }
    })();

    var PATTERNS = [
        // 版本号：当前版本 v1.0.0
        [/^当前版本\s+(v[\d.]+)$/, "Version $1"],
        [/^显示第\s*(\d+)\s*到第\s*(\d+)\s*条记录，总共\s*(\d+)\s*条记录$/, "Showing $1 to $2 of $3 entries"],
        [/^显示第\s*(\d+)\s*到第\s*(\d+)\s*条记录，总共\s*(\d+)\s*条记录（从\s*(\d+)\s*总记录中过滤）$/, "Showing $1 to $2 of $3 entries (filtered from $4 total)"],
        [/^每页显示\s*(\d+)\s*条记录$/, "Show $1 entries per page"],
        [/^总共\s*(\d+)\s*条记录$/, "$1 entries"],
        [/^第\s*(\d+)\s*页$/, "Page $1"],
        [/^共\s*(\d+)\s*条$/, "$1 total"],
        [/^共\s*(\d+)\s*条记录$/, "$1 records"],
        [/^是否确认删除.*[？?]?$/, "Are you sure you want to delete?"],
        [/^确认要删除.*[？?]?$/, "Confirm delete?"],
        [/^(\d+)天(\d+)小时(\d+)分钟$/, "$1d $2h $3min"],
        [/^(\d+)天(\d+)时(\d+)分(\d+)秒$/, "$1d $2h $3m $4s"],
        [/^(\d+)个$/, "$1 items"],
        [/^本地固定磁盘\s*\(/, "Local Fixed Disk ("]
    ];

    var SKIP_TAGS = { SCRIPT: 1, STYLE: 1, NOSCRIPT: 1, TEXTAREA: 1, CODE: 1, PRE: 1 };
    var translating = false;

    function hasHan(text) {
        return /[\u4e00-\u9fff]/.test(text);
    }

    function translate(raw) {
        if (raw === null || raw === undefined) {
            return raw;
        }
        var s = String(raw);
        if (!hasHan(s)) {
            return raw;
        }
        var m = /^(\s*)([\s\S]*?)(\s*)$/.exec(s);
        var lead = m[1] || '';
        var core = m[2] || '';
        var tail = m[3] || '';
        if (!core) {
            return raw;
        }
        var key = core.replace(/\u00a0/g, ' ').trim();
        var colon = '';
        // 浏览器标题：Foundry Boot管理系统 / Foundry管理系统 - 模块名 → Foundry Boot - <模块名英译>
        var titleMatch = /^(Foundry Boot管理系统|Foundry Boot管理后台|Foundry管理系统|Foundry管理后台)\s*-\s*(.+)$/.exec(key);
        if (titleMatch) {
            var moduleName = translate(titleMatch[2]);
            moduleName = moduleName === titleMatch[2] ? titleMatch[2] : moduleName;
            return lead + "Foundry Boot - " + moduleName + colon + tail;
        }
        if (/[：:]$/.test(key)) {
            colon = ':';
            key = key.replace(/[：:]$/, '').trim();
        }
        if (Object.prototype.hasOwnProperty.call(DICT, key)) {
            return lead + DICT[key] + colon + tail;
        }
        // 归一化：折叠换行/多空格，并去掉中文标点后因换行产生的空格，让多行模板文本也能命中词典
        var key2 = key.replace(/&nbsp;/g, ' ').replace(/…/g, '...').replace(/\s+/g, ' ')
            .replace(/([，。、；：！？（）])\s+/g, '$1').trim();
        if (Object.prototype.hasOwnProperty.call(DICT, key2)) {
            return lead + DICT[key2] + colon + tail;
        }
        for (var i = 0; i < PATTERNS.length; i++) {
            // PATTERNS 也用归一化后的 key2 匹配，解决跨行正则失配
            if (PATTERNS[i][0].test(key2)) {
                return lead + key2.replace(PATTERNS[i][0], PATTERNS[i][1]) + colon + tail;
            }
        }
        var prefixes = [["新增", "Add "], ["修改", "Edit "], ["编辑", "Edit "], ["查看", "View "], ["选择", "Select "]];
        for (var p = 0; p < prefixes.length; p++) {
            if (key.indexOf(prefixes[p][0]) === 0) {
                var rest = key.substring(prefixes[p][0].length);
                var translatedRest = translate(rest);
                if (translatedRest !== rest && !hasHan(translatedRest)) {
                    return lead + prefixes[p][1] + translatedRest + colon + tail;
                }
            }
        }
        if (/列表$/.test(key)) {
            var listBase = key.slice(0, -2);
            var listTrans = translate(listBase);
            if (listTrans !== listBase && !hasHan(listTrans)) {
                return lead + listTrans + " List" + colon + tail;
            }
        }
        return raw;
    }

    function skipElement(el) {
        if (!el || el.nodeType !== 1) {
            return true;
        }
        if (SKIP_TAGS[el.tagName]) {
            return true;
        }
        if (el.isContentEditable || el.getAttribute('contenteditable') === 'true') {
            return true;
        }
        if (el.classList && (el.classList.contains('no-i18n') || el.classList.contains('note-editable'))) {
            return true;
        }
        return false;
    }

    function translateAttributes(el) {
        var attrs = ['placeholder', 'title', 'alt'];
        for (var i = 0; i < attrs.length; i++) {
            var name = attrs[i];
            if (el.hasAttribute(name)) {
                var val = el.getAttribute(name);
                var next = translate(val);
                if (next !== val) {
                    el.setAttribute(name, next);
                }
            }
        }
        if (el.tagName === 'INPUT') {
            var type = (el.getAttribute('type') || '').toLowerCase();
            if (type === 'button' || type === 'submit' || type === 'reset') {
                var v = el.value;
                var nv = translate(v);
                if (nv !== v) {
                    el.value = nv;
                }
            }
        }
    }

    function translateTree(node) {
        if (!node) {
            return;
        }
        if (node.nodeType === 3) {
            var parent = node.parentNode;
            if (parent && !skipElement(parent)) {
                var next = translate(node.nodeValue);
                if (next !== node.nodeValue) {
                    node.nodeValue = next;
                }
            }
            return;
        }
        if (node.nodeType !== 1) {
            return;
        }
        if (skipElement(node)) {
            return;
        }
        translateAttributes(node);
        var child = node.firstChild;
        while (child) {
            translateTree(child);
            child = child.nextSibling;
        }
    }

    function run() {
        if (translating) {
            return;
        }
        translating = true;
        try {
            translateTree(document.body);
            if (document.title) {
                var t = translate(document.title);
                if (t !== document.title) {
                    document.title = t;
                }
            }
        } finally {
            translating = false;
        }
    }

    function observe() {
        if (!window.MutationObserver || !document.body) {
            return;
        }
        var observer = new MutationObserver(function (mutations) {
            if (translating) {
                return;
            }
            translating = true;
            try {
                for (var i = 0; i < mutations.length; i++) {
                    var mutation = mutations[i];
                    if (mutation.type === 'childList') {
                        for (var j = 0; j < mutation.addedNodes.length; j++) {
                            translateTree(mutation.addedNodes[j]);
                        }
                    } else if (mutation.type === 'characterData') {
                        translateTree(mutation.target);
                    } else if (mutation.type === 'attributes' && mutation.target && mutation.target.nodeType === 1) {
                        translateAttributes(mutation.target);
                    }
                }
            } finally {
                translating = false;
            }
        });
        observer.observe(document.body, { childList: true, subtree: true, characterData: true, attributes: true, attributeFilter: ['placeholder', 'title'] });
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', function () {
            run();
            observe();
        });
    } else {
        run();
        observe();
    }
    if (window.jQuery && jQuery.validator) {
        jQuery.validator.messages = {
            required: "This field is required.",
            remote: "Please fix this field.",
            email: "Please enter a valid email address.",
            url: "Please enter a valid URL.",
            date: "Please enter a valid date.",
            dateISO: "Please enter a valid date (ISO).",
            number: "Please enter a valid number.",
            digits: "Please enter only digits.",
            creditcard: "Please enter a valid credit card number.",
            equalTo: "Please enter the same value again.",
            maxlength: "Please enter no more than {0} characters.",
            minlength: "Please enter at least {0} characters.",
            rangelength: "Please enter a value between {0} and {1} characters long.",
            range: "Please enter a value between {0} and {1}.",
            max: "Please enter a value less than or equal to {0}.",
            min: "Please enter a value greater than or equal to {0}.",
            step: "Please enter a multiple of {0}."
        };
    }
    window.__ADMIN_TRANSLATE__ = run;
})();
