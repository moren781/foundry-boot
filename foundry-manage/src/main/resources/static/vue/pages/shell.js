/**
 * Foundry Vue 3 外壳页面：登录 / 注册 / 首页框架 / 主面板 / 锁屏 / 皮肤 / 错误页 / 监控 / 配置
 */
(function (global) {
    'use strict';
    var F = global.Foundry;
    if (!F) return;
    var V = global.Vue;
    var page = F.createPage;

    // 自绘 SVG 图标（stroke 风格，不依赖图标库）
    var SVG_OPEN = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">';
    var ICONS = {
        home: SVG_OPEN + '<path d="M3 11 12 4l9 7"/><path d="M5 10v10h14V10"/><path d="M10 20v-6h4v6"/></svg>',
        user: SVG_OPEN + '<circle cx="12" cy="8" r="3.5"/><path d="M4.5 20c1.5-4 4.2-6 7.5-6s6 2 7.5 6"/></svg>',
        shield: SVG_OPEN + '<path d="M12 3l7 3v5c0 4.5-3 7.5-7 9-4-1.5-7-4.5-7-9V6z"/></svg>',
        menu: SVG_OPEN + '<path d="M4 6h16M4 12h16M4 18h10"/></svg>',
        tree: SVG_OPEN + '<rect x="9" y="3" width="6" height="4" rx="1"/><rect x="3" y="17" width="6" height="4" rx="1"/><rect x="15" y="17" width="6" height="4" rx="1"/><path d="M12 7v4M6 17v-2h12v2"/></svg>',
        book: SVG_OPEN + '<path d="M5 4h11a3 3 0 0 1 3 3v13H8a3 3 0 0 1-3-3z"/><path d="M5 17a3 3 0 0 1 3-3h11"/></svg>',
        sliders: SVG_OPEN + '<path d="M4 7h8M16 7h4M4 12h4M12 12h8M4 17h12M20 17h0"/><circle cx="14" cy="7" r="2"/><circle cx="10" cy="12" r="2"/><circle cx="18" cy="17" r="2"/></svg>',
        bell: SVG_OPEN + '<path d="M6 16V10a6 6 0 1 1 12 0v6l2 2H4z"/><path d="M10 20a2 2 0 0 0 4 0"/></svg>',
        file: SVG_OPEN + '<path d="M6 3h8l4 4v14H6z"/><path d="M14 3v4h4M9 12h6M9 16h6"/></svg>',
        users: SVG_OPEN + '<circle cx="9" cy="8" r="3"/><path d="M3 19c1-3.5 3-5 6-5s5 1.5 6 5"/><circle cx="17" cy="9" r="2.5"/><path d="M16 14c2.5 0 4 1.2 5 4"/></svg>',
        activity: SVG_OPEN + '<path d="M3 12h4l3-8 4 16 3-8h4"/></svg>',
        server: SVG_OPEN + '<rect x="4" y="4" width="16" height="6" rx="1.5"/><rect x="4" y="14" width="16" height="6" rx="1.5"/><path d="M8 7h.01M8 17h.01"/></svg>',
        database: SVG_OPEN + '<ellipse cx="12" cy="6" rx="7" ry="3"/><path d="M5 6v6c0 1.7 3.1 3 7 3s7-1.3 7-3V6"/><path d="M5 12v6c0 1.7 3.1 3 7 3s7-1.3 7-3v-6"/></svg>',
        gear: SVG_OPEN + '<circle cx="12" cy="12" r="3.2"/><path d="M12 2.5v3M12 18.5v3M2.5 12h3M18.5 12h3M5.3 5.3l2.1 2.1M16.6 16.6l2.1 2.1M18.7 5.3l-2.1 2.1M7.4 16.6l-2.1 2.1"/></svg>'
    };
    F.iconFor = function (name) {
        var s = String(name || '');
        if (ICONS[s]) return ICONS[s];
        if (/首页|主页|home/i.test(s)) return ICONS.home;
        if (/用户/.test(s)) return ICONS.user;
        if (/角色/.test(s)) return ICONS.shield;
        if (/菜单/.test(s)) return ICONS.menu;
        if (/部门|组织/.test(s)) return ICONS.tree;
        if (/字典/.test(s)) return ICONS.book;
        if (/参数|设置|配置/.test(s)) return ICONS.sliders;
        if (/通知|公告/.test(s)) return ICONS.bell;
        if (/日志/.test(s)) return ICONS.file;
        if (/在线/.test(s)) return ICONS.users;
        if (/缓存/.test(s)) return ICONS.database;
        if (/服务|服务器/.test(s)) return ICONS.server;
        if (/监控|数据/.test(s)) return ICONS.activity;
        return ICONS.gear;
    };

    // 递归菜单项组件：支持无限级菜单展开/收起
    F.components['FdMenuItem'] = {
        name: 'FdMenuItem',
        props: { menu: { type: Object, required: true } },
        emits: ['open'],
        template: [
            '<el-sub-menu v-if="hasChildren(menu)" :index="String(menu.menuId || menu.menuName)">',
            '  <template #title><span class="fd-menu-icon" v-html="iconSvg(menu)"></span><span class="fd-menu-label">{{ t(menu.menuName) }}</span></template>',
            '  <fd-menu-item v-for="c in menu.children" :key="c.menuId || c.menuName" :menu="c" @open="onOpen"></fd-menu-item>',
            '</el-sub-menu>',
            '<el-menu-item v-else :index="menu.url || String(menu.menuId)" @click="onSelfClick"><span class="fd-menu-icon" v-html="iconSvg(menu)"></span><span class="fd-menu-label">{{ t(menu.menuName) }}</span></el-menu-item>'
        ].join('\n'),
        methods: {
            hasChildren: function (menu) { return !!(menu && menu.children && menu.children.length); },
            iconSvg: function (menu) { return global.Foundry.iconFor(menu.menuName); },
            onSelfClick: function () { this.$emit('open', global.Foundry.t(this.menu.menuName), this.menu.url); },
            onOpen: function (title, url) { this.$emit('open', title, url); }
        }
    };

    // 登录页
    F.pages['login'] = page({
        template: [
            '<div class="fd-login-wrap">',
            '  <div class="fd-login-grid"></div>',
            '  <div class="fd-login-orb orb-a"></div><div class="fd-login-orb orb-b"></div><div class="fd-login-orb orb-c"></div>',
            '  <div class="fd-login-shell">',
            '    <div class="fd-login-hero">',
            '      <div class="fd-brand-mark"><span>K</span></div>',
            '      <div class="fd-hero-badge">FOUNDRY BOOT · SPRING BOOT 4</div>',
            '      <h1 class="fd-hero-title">{{ t(brand) }}</h1>',
            '      <p class="fd-hero-slogan">{{ t(slogan) }}</p>',
            '      <ul class="fd-hero-features">',
            '        <li v-for="(c, i) in capabilities" :key="i"><span class="fd-dot"></span>{{ t(c) }}</li>',
            '      </ul>',
            '      <div class="fd-tech-tags"><span>Spring Boot 4</span><span>Spring Security 7</span><span>Vue 3</span><span>Element Plus</span><span>JDK 25</span></div>',
            '    </div>',
            '    <div class="fd-login-card">',
            '      <div class="fd-login-card-head">',
            '        <div>',
            '          <div class="fd-card-kicker">{{ t(welcome) }}</div>',
            '          <h2 class="fd-login-title">{{ t(formTitle) }}</h2>',
            '        </div>',
            '        <div class="fd-login-lang"><el-link @click="switchLang(\'zh\')">中文</el-link><i>/</i><el-link @click="switchLang(\'en\')">EN</el-link></div>',
            '      </div>',
            '      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="fd-login-form" @keyup.enter="submit()">',
            '        <el-form-item :label="t(usernameLabel)" prop="username">',
            '          <el-input v-model="form.username" size="large" placeholder="admin" prefix-icon="User"></el-input>',
            '        </el-form-item>',
            '        <el-form-item :label="t(passwordLabel)" prop="password">',
            '          <el-input v-model="form.password" type="password" show-password size="large" :placeholder="t(passwordLabel)" prefix-icon="Lock"></el-input>',
            '        </el-form-item>',
            '        <el-form-item v-if="captchaEnabled" :label="t(captchaLabel)" prop="code">',
            '          <div class="fd-captcha-row">',
            '            <el-input v-model="form.code" size="large" :placeholder="t(captchaLabel)"></el-input>',
            '            <img :src="captchaUrl" @click="refreshCaptcha()" alt="captcha" :title="t(\'点击刷新\')">',
            '          </div>',
            '        </el-form-item>',
            '        <div class="fd-login-row">',
            '          <el-checkbox v-if="rememberEnabled" v-model="form.rememberme">{{ t(rememberLabel) }}</el-checkbox>',
            '          <el-link v-if="allowRegister" href="/manage/register" type="primary">{{ t(\'立即注册\') }}</el-link>',
            '        </div>',
            '        <el-button class="fd-login-submit" type="primary" size="large" :loading="loading" @click="submit()">{{ t(buttonLabel) }}</el-button>',
            '      </el-form>',
            '      <div class="fd-login-foot"><span>Foundry Boot</span><span>© 2026 Foundry Boot</span></div>',
            '    </div>',
            '  </div>',
            '</div>'
        ].join('\n'),
        setup: function (props) {
            var ref = V.ref, reactive = V.reactive, onMounted = V.onMounted;
            var form = reactive({ username: 'admin', password: '', rememberme: true, code: '' });
            var formRef = ref(null), loading = ref(false);
            var captchaEnabled = !!(props && props.captchaEnabled);
            var captchaType = (props && props.captchaType) || 'math';
            var rememberEnabled = !!(props && props.isRemembered);
            var allowRegister = !!(props && props.isAllowRegister);
            var captchaUrl = ref((props && props.captchaUrl) || '');
            var rules = {
                username: [{ required: true, message: F.t('请输入用户名'), trigger: 'blur' }],
                password: [{ required: true, message: F.t('请输入密码'), trigger: 'blur' }]
            };
            function refreshCaptcha() {
                captchaUrl.value = '/manage/captcha/captchaImage?type=' + captchaType + '&t=' + Date.now();
            }
            function switchLang(lang) { global.location.href = '/manage/login?lang=' + lang; }
            async function submit() {
                try { await formRef.value.validate(); } catch (e) { return; }
                if (captchaEnabled && !form.code) {
                    global.ElementPlus.ElMessage.warning(F.t('请输入验证码'));
                    return;
                }
                loading.value = true;
                try {
                    var body = { username: form.username, password: form.password, rememberMe: form.rememberme };
                    if (captchaEnabled) { body.validateCode = form.code; }
                    var res = await F.api('/manage/login', { method: 'POST', body: body });
                    if (res.code === 0) global.location.href = '/manage/index';
                } catch (e) { form.code = ''; refreshCaptcha(); }
                finally { loading.value = false; }
            }
            onMounted(function () { if (captchaEnabled && !captchaUrl.value) refreshCaptcha(); });
            return {
                form: form, formRef: formRef, loading: loading, rules: rules,
                captchaEnabled: captchaEnabled, rememberEnabled: rememberEnabled, allowRegister: allowRegister,
                brand: (props && props.loginBrand) || 'Foundry Boot',
                slogan: (props && props.loginSlogan) || '',
                welcome: (props && props.loginWelcome) || '欢迎使用',
                capabilities: (props && props.loginCapabilities && props.loginCapabilities.length)
                    ? props.loginCapabilities
                    : ['细粒度权限控制', '五级数据范围隔离', '中英文国际化', '单机 / 多实例双模式'],
                formTitle: (props && props.loginFormTitle) || '登录',
                usernameLabel: (props && props.loginUsername) || '用户名',
                passwordLabel: (props && props.loginPassword) || '密码',
                captchaLabel: (props && props.loginCaptcha) || '验证码',
                rememberLabel: (props && props.loginRemember) || '记住我',
                buttonLabel: (props && props.loginButton) || '登 录',
                captchaUrl: captchaUrl, refreshCaptcha: refreshCaptcha, switchLang: switchLang, submit: submit
            };
        }
    });

    // 注册页
    F.pages['register'] = page({
        template: [
            '<div class="fd-login-wrap"><div class="fd-login-card">',
            '  <h2 class="fd-login-title">{{ t(\'用户注册\') }}</h2>',
            '  <el-form ref="formRef" :model="form" :rules="rules" label-position="top">',
            '    <el-form-item :label="t(\'用户名\')" prop="username"><el-input v-model="form.username" size="large"></el-input></el-form-item>',
            '    <el-form-item :label="t(\'密码\')" prop="password"><el-input v-model="form.password" type="password" show-password size="large"></el-input></el-form-item>',
            '    <el-form-item :label="t(\'确认密码\')" prop="confirm"><el-input v-model="form.confirm" type="password" show-password size="large"></el-input></el-form-item>',
            '    <el-form-item v-if="captchaEnabled" :label="t(\'验证码\')"><div style="display:flex;gap:10px"><el-input v-model="form.code" style="flex:1"></el-input><img :src="captchaUrl" @click="refreshCaptcha()" style="height:40px;cursor:pointer"></div></el-form-item>',
            '    <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="submit()">{{ t(\'注 册\') }}</el-button>',
            '    <div style="text-align:center;margin-top:12px"><el-link href="/manage/login">{{ t(\'返回登录\') }}</el-link></div>',
            '  </el-form>',
            '</div></div>'
        ].join('\n'),
        setup: function (props) {
            var reactive = V.reactive, ref = V.ref, onMounted = V.onMounted;
            var form = reactive({ username: '', password: '', confirm: '', code: '' });
            var formRef = ref(null), loading = ref(false), captchaUrl = ref('');
            var captchaEnabled = !!(props && props.captchaEnabled);
            var captchaType = (props && props.captchaType) || 'math';
            var rules = {
                username: [{ required: true, message: F.t('请输入用户名'), trigger: 'blur' }],
                password: [{ required: true, min: 5, message: F.t('密码至少5位'), trigger: 'blur' }],
                confirm: [{ required: true, validator: function (r, v, cb) { v === form.password ? cb() : cb(new Error(F.t('两次密码不一致'))); }, trigger: 'blur' }]
            };
            function refreshCaptcha() { captchaUrl.value = '/manage/captcha/captchaImage?type=' + captchaType + '&t=' + Date.now(); }
            async function submit() {
                try { await formRef.value.validate(); } catch (e) { return; }
                if (captchaEnabled && !form.code) {
                    global.ElementPlus.ElMessage.warning(F.t('请输入验证码'));
                    return;
                }
                loading.value = true;
                try {
                    var body = { username: form.username, password: form.password };
                    if (captchaEnabled) { body.validateCode = form.code; }
                    await F.api('/manage/register', { method: 'POST', body: body });
                    global.location.href = '/manage/login';
                } catch (e) { form.code = ''; refreshCaptcha(); } finally { loading.value = false; }
            }
            onMounted(function () { if (captchaEnabled && !captchaUrl.value) refreshCaptcha(); });
            return { form: form, formRef: formRef, rules: rules, loading: loading, captchaEnabled: captchaEnabled, captchaUrl: captchaUrl, refreshCaptcha: refreshCaptcha, submit: submit };
        }
    });

    // 后台外壳（侧栏菜单 + 顶部栏 + 多标签页 iframe）
    function shellTemplate(topnav) {
        return [
            '<el-container class="fd-shell">',
            (topnav ? '' : '  <el-aside :width="isCollapse ? \'64px\' : \'230px\'" class="fd-aside">'),
            (topnav ? '' : '    <div class="fd-logo" :class="{ collapsed: isCollapse }">{{ isCollapse ? \'K\' : t(brand) }}</div>'),
            (topnav ? '' : '    <el-menu :default-active="activePath" :collapse="isCollapse" :collapse-transition="false" class="fd-menu" unique-opened @select="onMenuPick">'),
            (topnav ? '' : '      <el-menu-item index="/manage/system/main" @click="openTab(\'首页\', \'/manage/system/main\')"><span class="fd-menu-icon" v-html="homeIcon"></span><span class="fd-menu-label">{{ t(\'首页\') }}</span></el-menu-item>'),
            (topnav ? '' : '      <fd-menu-item v-for="m in menus" :key="m.menuId || m.menuName" :menu="m" @open="onMenuOpen"></fd-menu-item>'),
            (topnav ? '' : '    </el-menu>'),
            (topnav ? '' : '  </el-aside>'),
            '  <el-container>',
            '    <el-header class="fd-header">',
            '      <div class="fd-header-left">',
            '        <el-button text class="fd-collapse-btn" :title="isCollapse ? t(\'展开菜单\') : t(\'收起菜单\')" @click="toggleCollapse()">☰</el-button>',
            '        <el-breadcrumb separator="/" class="fd-breadcrumb"><el-breadcrumb-item>{{ t(\'首页\') }}</el-breadcrumb-item><el-breadcrumb-item v-if="showBreadcrumbTitle">{{ t(activeTitle) }}</el-breadcrumb-item></el-breadcrumb>',
            '      </div>',
            '      <div class="fd-header-right">',
            '        <el-select v-model="menuSearch" filterable clearable :placeholder="t(\'搜索菜单\')" class="fd-menu-search" @change="onMenuSelect"><el-option v-for="m in flatMenus" :key="m.url" :label="t(m.title)" :value="m.url"></el-option></el-select>',
            '        <el-tooltip :content="t(\'切换主题\')" placement="bottom"><el-button text class="fd-icon-btn" @click="toggleDark()">{{ isDark ? \'☀\' : \'☾\' }}</el-button></el-tooltip>',
            '        <el-tooltip :content="t(\'全屏\')" placement="bottom"><el-button text class="fd-icon-btn" @click="toggleFullscreen()">⛶</el-button></el-tooltip>',
            '        <el-tooltip :content="t(\'通知公告\')" placement="bottom"><el-badge is-dot class="fd-badge"><el-button text class="fd-icon-btn" @click="openTab(\'通知公告\', \'/manage/system/notice\')">◉</el-button></el-badge></el-tooltip>',
            '        <el-dropdown @command="switchLang"><el-button text class="fd-icon-btn">{{ lang === \'en\' ? \'EN\' : \'中\' }}</el-button><template #dropdown><el-dropdown-menu><el-dropdown-item command="zh">简体中文</el-dropdown-item><el-dropdown-item command="en">English</el-dropdown-item></el-dropdown-menu></template></el-dropdown>',
            '        <el-tooltip :content="t(\'锁屏\')" placement="bottom"><el-button text class="fd-icon-btn" @click="openTab(\'锁屏\', \'/manage/lockscreen\')">⏻</el-button></el-tooltip>',
            '        <el-dropdown @command="userCommand"><el-button text class="fd-user-btn"><span class="fd-avatar">{{ (loginName || \'A\').charAt(0).toUpperCase() }}</span><span>{{ loginName }}</span></el-button><template #dropdown><el-dropdown-menu><el-dropdown-item command="profile">{{ t(\'个人中心\') }}</el-dropdown-item><el-dropdown-item command="resetPwd">{{ t(\'修改密码\') }}</el-dropdown-item><el-dropdown-item command="logout" divided>{{ t(\'退出登录\') }}</el-dropdown-item></el-dropdown-menu></template></el-dropdown>',
            '      </div>',
            '    </el-header>',
            '    <div class="fd-tabs">',
            '      <div class="fd-tabs-list">',
            '        <el-dropdown v-for="tab in tabs" :key="tab.url" trigger="contextmenu" @command="onTabCommand">',
            '          <span class="fd-tab-wrap" @contextmenu="activate(tab)"><el-tag :type="tab.url===activeUrl ? \'\' : \'info\'" closable :disable-transitions="false" @click="activate(tab)" @close="closeTab(tab)">{{ t(tab.title) }}</el-tag></span>',
            '          <template #dropdown><el-dropdown-menu><el-dropdown-item command="closeOthers">{{ t(\'关闭其他\') }}</el-dropdown-item><el-dropdown-item command="closeAll">{{ t(\'关闭全部\') }}</el-dropdown-item></el-dropdown-menu></template>',
            '        </el-dropdown>',
            '      </div>',
            '      <el-dropdown trigger="click" @command="onTabCommand"><el-button text class="fd-icon-btn fd-tabs-more" :title="t(\'标签页操作\')">⋯</el-button>',
            '        <template #dropdown><el-dropdown-menu><el-dropdown-item command="closeOthers">{{ t(\'关闭其他\') }}</el-dropdown-item><el-dropdown-item command="closeAll">{{ t(\'关闭全部\') }}</el-dropdown-item></el-dropdown-menu></template>',
            '      </el-dropdown>',
            '    </div>',
            '    <el-main class="fd-main"><iframe v-if="activeUrl" :src="activeUrl" frameborder="0" class="fd-iframe" @load="syncFrames"></iframe></el-main>',
            '  </el-container>',
            '</el-container>'
        ].join('\n');
    }

    function shellSetup(props) {
        var ref = V.ref, reactive = V.reactive, computed = V.computed, onMounted = V.onMounted;
        var menus = (props && props.menus) || [];
        var tabs = ref([{ title: '首页', url: '/manage/system/main' }]);
        var activeUrl = ref('/manage/system/main');
        var activePath = ref('/manage/system/main');
        var isCollapse = ref(false);
        function toggleCollapse() { isCollapse.value = !isCollapse.value; }
        function onMenuOpen(title, url) { openTab(title, url); }
        var pageTitle = (props && props.title) || 'Foundry Boot 管理系统';
        var isDark = ref(false);
        try { isDark.value = !!(global.localStorage && global.localStorage.getItem('fd-theme') === 'dark'); } catch (e) {}
        function applyTheme() {
            if (global.document && global.document.documentElement) {
                global.document.documentElement.classList.toggle('dark', isDark.value);
            }
        }
        function syncFrames() {
            var frames = global.document.querySelectorAll('iframe.fd-iframe');
            for (var i = 0; i < frames.length; i++) {
                try {
                    var d = frames[i].contentDocument;
                    if (d && d.documentElement) d.documentElement.classList.toggle('dark', isDark.value);
                } catch (e) {}
            }
        }
        function toggleDark() {
            isDark.value = !isDark.value;
            applyTheme();
            try { global.localStorage.setItem('fd-theme', isDark.value ? 'dark' : 'light'); } catch (e) {}
            syncFrames();
        }
        function toggleFullscreen() {
            var el = global.document.documentElement;
            if (!global.document.fullscreenElement) { if (el.requestFullscreen) el.requestFullscreen(); }
            else if (global.document.exitFullscreen) { global.document.exitFullscreen(); }
        }
        var flatMenus = computed(function () {
            var out = [];
            (function walk(list) {
                (list || []).forEach(function (m) {
                    if (m.url && m.url !== '#') out.push({ title: m.menuName, url: m.url });
                    if (m.children && m.children.length) walk(m.children);
                });
            })(menus);
            return out;
        });
        var menuSearch = ref('');
        function onMenuSelect(url) {
            var m = flatMenus.value.find(function (x) { return x.url === url; });
            if (m) openTab(m.title, m.url);
            menuSearch.value = '';
        }
        function onMenuPick(index) {
            if (!index) return;
            if (index === '/manage/system/main') { openTab('首页', index); return; }
            var m = flatMenus.value.find(function (x) { return x.url === index; });
            if (m) openTab(m.title, m.url);
        }
        var activeTitle = computed(function () {
            var tab = tabs.value.find(function (x) { return x.url === activeUrl.value; });
            return tab ? tab.title : F.t(pageTitle);
        });
        var showBreadcrumbTitle = computed(function () {
            return !!activeTitle.value && activeTitle.value !== '首页';
        });
        function openTab(title, url) {
            if (!url || url === '#') return;
            var exists = tabs.value.find(function (t) { return t.url === url; });
            if (!exists) tabs.value.push({ title: title, url: url });
            activeUrl.value = url;
            activePath.value = url;
        }
        function activate(tab) { activeUrl.value = tab.url; activePath.value = tab.url; }
        function closeOthers() {
            if (tabs.value.length <= 1) return;
            var cur = tabs.value.find(function (x) { return x.url === activeUrl.value; }) || tabs.value[0];
            tabs.value = [cur];
            activeUrl.value = cur.url;
            activePath.value = cur.url;
        }
        function closeAll() {
            tabs.value = [{ title: '首页', url: '/manage/system/main' }];
            activeUrl.value = '/manage/system/main';
            activePath.value = '/manage/system/main';
        }
        function onTabCommand(cmd) {
            if (cmd === 'closeOthers') closeOthers();
            else if (cmd === 'closeAll') closeAll();
        }
        function closeTab(tab) {
            var idx = tabs.value.findIndex(function (t) { return t.url === tab.url; });
            if (idx >= 0) tabs.value.splice(idx, 1);
            if (activeUrl.value === tab.url) {
                var last = tabs.value[tabs.value.length - 1];
                activeUrl.value = last ? last.url : '';
                activePath.value = activeUrl.value;
            }
        }
        function hasChildren(m) { return !!(m && m.children && m.children.length); }
        function switchLang(lang) { global.location.href = (global.location.pathname || '/manage/index') + '?lang=' + lang; }
        async function userCommand(cmd) {
            if (cmd === 'logout') {
                try { await F.api('/manage/logout', { method: 'POST' }); } catch (e) {}
                global.location.href = '/manage/login';
            } else if (cmd === 'profile') {
                openTab('个人中心', '/manage/system/user/profile');
            } else if (cmd === 'resetPwd') {
                openTab('修改密码', '/manage/system/user/profile/resetPwd');
            }
        }
        onMounted(function () { applyTheme(); if (props && props.initialUrl) openTab('页面', props.initialUrl); });
        return {
            menus: menus, tabs: tabs, activeUrl: activeUrl, activePath: activePath,
            homeIcon: F.iconFor('首页'),
            isCollapse: isCollapse, toggleCollapse: toggleCollapse, onMenuOpen: onMenuOpen, onMenuPick: onMenuPick,
            isDark: isDark, toggleDark: toggleDark, toggleFullscreen: toggleFullscreen, syncFrames: syncFrames,
            flatMenus: flatMenus, menuSearch: menuSearch, onMenuSelect: onMenuSelect, activeTitle: activeTitle, showBreadcrumbTitle: showBreadcrumbTitle,
            brand: (props && props.brand) || 'Foundry Boot',
            title: pageTitle,
            loginName: (F.ctx && F.ctx.loginName) || 'admin',
            lang: F.lang, hasChildren: hasChildren, openTab: openTab, activate: activate, closeTab: closeTab,
            closeOthers: closeOthers, closeAll: closeAll, onTabCommand: onTabCommand,
            switchLang: switchLang, userCommand: userCommand
        };
    }

    F.pages['index'] = page({ template: shellTemplate(false), setup: shellSetup });
    F.pages['index-topnav'] = page({ template: shellTemplate(true), setup: shellSetup });

    // 主面板
    F.pages['main'] = page({
        template: [
            '<div class="fd-page fd-dashboard">',
            '  <div class="fd-dash-hero">',
            '    <div class="fd-dash-hero-bg"></div>',
            '    <div class="fd-dash-hero-left">',
            '      <div class="fd-dash-kicker">{{ greeting }}，{{ loginName }}</div>',
            '      <h1 class="fd-dash-title">Foundry Boot <span>Admin Console</span></h1>',
            '      <p class="fd-dash-sub">{{ t(\'基于 Spring Boot 4 + Spring Security 7 + Vue 3 / Element Plus 的企业级后台管理脚手架\') }}</p>',
            '      <div class="fd-dash-meta"><span>{{ t(\'版本\') }} v{{ version }}</span><span>{{ t(\'部署模式\') }} {{ clusterMode }}</span><span>{{ today }}</span></div>',
            '    </div>',
            '    <div class="fd-dash-hero-right">',
            '      <div class="fd-ring"><div class="fd-ring-inner"><b>{{ stats.menus }}</b><span>{{ t(\'菜单节点\') }}</span></div></div>',
            '    </div>',
            '  </div>',
            '  <el-row :gutter="14" class="fd-stat-row">',
            '    <el-col :xs="12" :sm="8" :md="4" v-for="s in statCards" :key="s.label">',
            '      <div class="fd-stat-card" :class="s.tone"><div class="fd-stat-label"><span class="fd-stat-icon" v-html="iconFor(s.icon)"></span>{{ t(s.label) }}</div><div class="fd-stat-value">{{ s.value }}</div><div class="fd-stat-foot">{{ t(s.hint) }}</div></div>',
            '    </el-col>',
            '  </el-row>',
            '  <el-row :gutter="14">',
            '    <el-col :xs="24" :lg="15">',
            '      <el-card shadow="never" class="fd-panel">',
            '        <template #header><div class="fd-panel-head"><b>{{ t(\'快捷入口\') }}</b><span>{{ t(\'常用功能一键直达\') }}</span></div></template>',
            '        <div class="fd-shortcuts">',
            '          <div class="fd-shortcut" v-for="q in shortcuts" :key="q.url" @click="go(q.url)">',
            '            <div class="fd-shortcut-icon" :class="q.tone" v-html="iconFor(q.icon)"></div>',
            '            <div class="fd-shortcut-name">{{ t(q.label) }}</div>',
            '            <div class="fd-shortcut-desc">{{ t(q.desc) }}</div>',
            '          </div>',
            '        </div>',
            '      </el-card>',
            '      <el-card shadow="never" class="fd-panel">',
            '        <template #header><div class="fd-panel-head"><b>{{ t(\'平台能力\') }}</b></div></template>',
            '        <div class="fd-cap-grid">',
            '          <div class="fd-cap" v-for="c in capabilities" :key="c.title"><div class="fd-cap-title">{{ t(c.title) }}</div><div class="fd-cap-desc">{{ t(c.desc) }}</div></div>',
            '        </div>',
            '      </el-card>',
            '    </el-col>',
            '    <el-col :xs="24" :lg="9">',
            '      <el-card shadow="never" class="fd-panel">',
            '        <template #header><div class="fd-panel-head"><b>{{ t(\'技术栈\') }}</b></div></template>',
            '        <div class="fd-stack-list"><div class="fd-stack-item" v-for="s in stack" :key="s.name"><span>{{ s.name }}</span><em>{{ s.ver }}</em></div></div>',
            '      </el-card>',
            '      <el-card shadow="never" class="fd-panel">',
            '        <template #header><div class="fd-panel-head"><b>{{ t(\'最新公告\') }}</b></div></template>',
            '        <div v-if="notices.length === 0" class="fd-empty">{{ t(\'暂无公告\') }}</div>',
            '        <div class="fd-notice" v-for="n in notices" :key="n.noticeId" @click="go(\'/manage/system/notice\')"><span class="fd-notice-dot"></span><span class="fd-notice-title">{{ n.noticeTitle }}</span><span class="fd-notice-time">{{ n.createTime }}</span></div>',
            '      </el-card>',
            '    </el-col>',
            '  </el-row>',
            '</div>'
        ].join('\n'),
        setup: function (props) {
            var reactive = V.reactive, ref = V.ref, computed = V.computed, onMounted = V.onMounted;
            var stats = reactive({ users: 0, roles: 0, depts: 0, menus: 0, online: 0, operlogs: 0 });
            var notices = ref([]);
            var now = new Date();
            var hour = now.getHours();
            var greeting = F.t(hour < 12 ? '早上好' : (hour < 18 ? '下午好' : '晚上好'));
            var today = now.getFullYear() + '-' + String(now.getMonth() + 1).padStart(2, '0') + '-' + String(now.getDate()).padStart(2, '0');
            var shortcuts = [
                { label: '用户管理', desc: '账号与角色授权', icon: 'user', tone: 'cyan', url: '/manage/system/user' },
                { label: '角色管理', desc: '权限与数据范围', icon: 'shield', tone: 'blue', url: '/manage/system/role' },
                { label: '菜单管理', desc: '菜单与按钮权限', icon: 'menu', tone: 'violet', url: '/manage/system/menu' },
                { label: '部门管理', desc: '组织架构树', icon: 'tree', tone: 'green', url: '/manage/system/dept' },
                { label: '字典管理', desc: '字典类型与数据', icon: 'book', tone: 'amber', url: '/manage/system/dict' },
                { label: '参数设置', desc: '系统动态参数', icon: 'sliders', tone: 'pink', url: '/manage/system/config' },
                { label: '通知公告', desc: '公告与已读跟踪', icon: 'bell', tone: 'indigo', url: '/manage/system/notice' },
                { label: '服务监控', desc: '运行状态与日志', icon: 'activity', tone: 'teal', url: '/manage/monitor/server' }
            ];
            var capabilities = [
                { title: '细粒度权限控制', desc: '菜单、按钮、接口三级鉴权，管理员通配授权' },
                { title: '五级数据范围隔离', desc: '全部、自定义、本部门、本部门及以下、仅本人' },
                { title: '中英文国际化', desc: '服务端消息、前端词典与菜单多语言' },
                { title: '单机 / 多实例双模式', desc: '默认单机零 Redis，多实例一键切换 Redis 共享' },
                { title: '安全基线加固', desc: 'BCrypt 平滑升级、CSRF、登录限流与验证码' },
                { title: '可观测与审计', desc: 'JSON 结构化日志、traceId、操作与登录日志' }
            ];
            var stack = [
                { name: 'Spring Boot', ver: '4.2.1' }, { name: 'Spring Security', ver: '7.2.1' },
                { name: 'Vue 3', ver: '3.5.48' }, { name: 'Element Plus', ver: '2.14.10' },
                { name: 'MyBatis', ver: '4.1.0' }, { name: 'MySQL', ver: '8.0+' }
            ];
            var statCards = computed(function () {
                return [
                    { label: '用户总数', value: stats.users, hint: '系统账号', tone: 'cyan', icon: 'users' },
                    { label: '角色数量', value: stats.roles, hint: '权限角色', tone: 'blue', icon: 'shield' },
                    { label: '部门数量', value: stats.depts, hint: '组织节点', tone: 'green', icon: 'tree' },
                    { label: '菜单节点', value: stats.menus, hint: '菜单与按钮', tone: 'violet', icon: 'menu' },
                    { label: '在线会话', value: stats.online, hint: '活跃用户', tone: 'amber', icon: 'activity' },
                    { label: '操作日志', value: stats.operlogs, hint: '审计记录', tone: 'pink', icon: 'file' }
                ];
            });
            function safe(promise, fn) { return promise.then(fn).catch(function () {}); }
            function go(url) { global.location.href = url; }
            onMounted(function () {
                safe(F.api('/manage/system/user/list', { method: 'POST', body: { pageNum: 1, pageSize: 1 } }), function (d) { stats.users = d.total || 0; });
                safe(F.api('/manage/system/role/list', { method: 'POST', body: { pageNum: 1, pageSize: 1 } }), function (d) { stats.roles = d.total || 0; });
                safe(F.api('/manage/system/dept/list', { method: 'POST', body: { pageNum: 1, pageSize: 1000 } }), function (d) { stats.depts = Array.isArray(d) ? d.length : (d.rows ? d.rows.length : 0); });
                safe(F.api('/manage/system/menu/list', { method: 'POST', body: { pageNum: 1, pageSize: 1000 } }), function (d) { stats.menus = d.total !== undefined ? d.total : (Array.isArray(d) ? d.length : (d.rows ? d.rows.length : 0)); });
                safe(F.api('/manage/monitor/online/list', { method: 'POST', body: { pageNum: 1, pageSize: 1 } }), function (d) { stats.online = d.total || 0; });
                safe(F.api('/manage/monitor/operlog/list', { method: 'POST', body: { pageNum: 1, pageSize: 1 } }), function (d) { stats.operlogs = d.total || 0; });
                safe(F.api('/manage/system/notice/list', { method: 'POST', body: { pageNum: 1, pageSize: 5 } }), function (d) { notices.value = d.rows || []; });
            });
            return {
                stats: stats, notices: notices, greeting: greeting, today: today,
                version: (props && props.version) || '1.0.0',
                copyrightYear: (props && props.copyrightYear) || '2026',
                loginName: (F.ctx && F.ctx.loginName) || 'admin',
                clusterMode: (F.ctx && F.ctx.clusterMode) || 'single',
                shortcuts: shortcuts, capabilities: capabilities, stack: stack, statCards: statCards, go: go, iconFor: F.iconFor
            };
        }
    });

    // 锁屏
    F.pages['lock'] = page({
        template: [
            '<div class="fd-login-wrap"><div class="fd-login-card" style="max-width:400px">',
            '  <h2 class="fd-login-title">{{ t(\'锁屏\') }}</h2>',
            '  <p>{{ t(\'请输入密码解锁\') }}：{{ loginName }}</p>',
            '  <el-form @keyup.enter="unlock()"><el-form-item><el-input v-model="password" type="password" show-password :placeholder="t(\'密码\')"></el-input></el-form-item>',
            '  <el-button type="primary" style="width:100%" :loading="loading" @click="unlock()">{{ t(\'解 锁\') }}</el-button></el-form>',
            '</div></div>'
        ].join('\n'),
        setup: function () {
            var ref = V.ref, password = ref(''), loading = ref(false);
            async function unlock() {
                loading.value = true;
                try {
                    await F.api('/manage/unlockscreen', { method: 'POST', body: { password: password.value } });
                    global.location.href = '/manage/index';
                } catch (e) {} finally { loading.value = false; }
            }
            return { password: password, loading: loading, loginName: (F.ctx && F.ctx.loginName) || '', unlock: unlock };
        }
    });

    // 皮肤设置
    F.pages['skin'] = page({
        template: [
            '<div class="fd-page"><el-card shadow="never"><template #header><b>{{ t(\'主题设置\') }}</b></template>',
            '  <el-radio-group v-model="style" @change="changeStyle"><el-radio-button value="index">{{ t(\'左侧菜单\') }}</el-radio-button><el-radio-button value="topnav">{{ t(\'顶部菜单\') }}</el-radio-button></el-radio-group>',
            '</el-card></div>'
        ].join('\n'),
        setup: function () {
            var ref = V.ref, style = ref('index');
            function changeStyle(v) { global.location.href = '/manage/system/menuStyle/' + v; }
            return { style: style, changeStyle: changeStyle };
        }
    });

    // 错误页
    ['404', '500', 'unauth', 'service'].forEach(function (code) {
        var titles = { '404': '页面不存在', '500': '服务器错误', 'unauth': '没有访问权限', 'service': '服务维护中' };
        F.pages['error/' + code] = page({
            template: '<div class="fd-error"><el-result icon="' + (code === '404' ? 'warning' : 'error') + '" :title="t(\'' + titles[code] + '\')" :sub-title="t(\'请返回首页或联系管理员\')"><template #extra><el-button type="primary" @click="back()">{{ t(\'返回首页\') }}</el-button></template></el-result></div>',
            setup: function () { return { back: function () { global.location.href = '/manage/index'; } }; }
        });
    });

    // 缓存监控
    F.pages['monitor/cache'] = page({
        template: [
            '<div class="fd-page"><el-card shadow="never"><template #header><b>{{ t(\'缓存监控\') }}</b></template>',
            '  <el-row :gutter="12">',
            '    <el-col :span="8"><el-select v-model="cacheName" style="width:100%" @change="loadKeys"><el-option v-for="n in names" :key="n" :label="n" :value="n"></el-option></el-select></el-col>',
            '    <el-col :span="6"><el-button type="danger" plain @click="clearName">{{ t(\'清空命名空间\') }}</el-button></el-col>',
            '    <el-col :span="6"><el-button type="danger" @click="clearAll">{{ t(\'清空全部\') }}</el-button></el-col>',
            '  </el-row>',
            '  <el-table :data="keys" style="margin-top:16px" border v-loading="loading">',
            '    <el-table-column prop="key" :label="t(\'缓存键\')"></el-table-column>',
            '    <el-table-column :label="t(\'操作\')" width="180"><template #default="scope"><el-button link type="primary" @click="getValue(scope.row)">{{ t(\'查看\') }}</el-button><el-button link type="danger" @click="removeKey(scope.row)">{{ t(\'删除\') }}</el-button></template></el-table-column>',
            '  </el-table>',
            '  <el-dialog v-model="valueVisible" :title="t(\'缓存值\')" width="600px"><pre style="max-height:400px;overflow:auto">{{ cacheValue }}</pre></el-dialog>',
            '</el-card></div>'
        ].join('\n'),
        setup: function () {
            var ref = V.ref, onMounted = V.onMounted;
            var names = ref([]), cacheName = ref(''), keys = ref([]), loading = ref(false);
            var valueVisible = ref(false), cacheValue = ref('');
            async function loadNames() {
                var res = await F.api('/manage/monitor/cache/getNames', { method: 'POST' });
                var list = res.cacheNames || res.data || res || [];
                names.value = Array.isArray(list) ? list : [];
                if (names.value.length) { cacheName.value = names.value[0]; loadKeys(); }
            }
            async function loadKeys() {
                if (!cacheName.value) return;
                loading.value = true;
                try {
                    var res = await F.api('/manage/monitor/cache/getKeys', { method: 'POST', body: { cacheName: cacheName.value } });
                    var ks = res.keys || res.data || [];
                    keys.value = ks.map(function (k) { return { key: k }; });
                } catch (e) { keys.value = []; } finally { loading.value = false; }
            }
            async function getValue(row) {
                var res = await F.api('/manage/monitor/cache/getValue', { method: 'POST', body: { cacheName: cacheName.value, cacheKey: row.key } });
                cacheValue.value = JSON.stringify(res, null, 2);
                valueVisible.value = true;
            }
            async function removeKey(row) {
                await F.api('/manage/monitor/cache/clearCacheKey', { method: 'POST', body: { cacheName: cacheName.value, cacheKey: row.key } });
                F.notifySuccess(); loadKeys();
            }
            async function clearName() {
                await global.ElementPlus.ElMessageBox.confirm(F.t('确认清空当前命名空间？'), F.t('提示'), { type: 'warning' });
                await F.api('/manage/monitor/cache/clearCacheName', { method: 'POST', body: { cacheName: cacheName.value } });
                F.notifySuccess(); loadKeys();
            }
            async function clearAll() {
                await global.ElementPlus.ElMessageBox.confirm(F.t('确认清空全部缓存？'), F.t('提示'), { type: 'warning' });
                await F.api('/manage/monitor/cache/clearAll');
                F.notifySuccess(); loadKeys();
            }
            onMounted(loadNames);
            return { names: names, cacheName: cacheName, keys: keys, loading: loading, valueVisible: valueVisible, cacheValue: cacheValue, loadKeys: loadKeys, getValue: getValue, removeKey: removeKey, clearName: clearName, clearAll: clearAll };
        }
    });

    // 服务监控（结构化展示 Server：Sys / Cpu / Mem / Jvm / SysFile）
    F.pages['monitor/server'] = page({
        template: [
            '<div class="fd-page fd-server-monitor">',
            '  <el-empty v-if="!hasData" :description="t(\'未获取到服务器监控数据\')"></el-empty>',
            '  <template v-else>',
            '    <el-row :gutter="14">',
            '      <el-col :xs="24" :md="12"><el-card shadow="never" class="fd-panel"><template #header><b>{{ t(\'服务器信息\') }}</b></template>',
            '        <el-descriptions :column="1" border size="small">',
            '          <el-descriptions-item :label="t(\'服务器名称\')">{{ sys.computerName || \'-\' }}</el-descriptions-item>',
            '          <el-descriptions-item :label="t(\'服务器IP\')">{{ sys.computerIp || \'-\' }}</el-descriptions-item>',
            '          <el-descriptions-item :label="t(\'操作系统\')">{{ sys.osName || \'-\' }}</el-descriptions-item>',
            '          <el-descriptions-item :label="t(\'系统架构\')">{{ sys.osArch || \'-\' }}</el-descriptions-item>',
            '          <el-descriptions-item :label="t(\'项目路径\')">{{ sys.userDir || \'-\' }}</el-descriptions-item>',
            '        </el-descriptions>',
            '      </el-card></el-col>',
            '      <el-col :xs="24" :md="12"><el-card shadow="never" class="fd-panel"><template #header><b>CPU</b></template>',
            '        <el-descriptions :column="1" border size="small">',
            '          <el-descriptions-item :label="t(\'核心数\')">{{ cpu.cpuNum || \'-\' }}</el-descriptions-item>',
            '          <el-descriptions-item :label="t(\'用户使用率\')">{{ cpu.used }}%</el-descriptions-item>',
            '          <el-descriptions-item :label="t(\'系统使用率\')">{{ cpu.sys }}%</el-descriptions-item>',
            '          <el-descriptions-item :label="t(\'当前空闲率\')">{{ cpu.free }}%</el-descriptions-item>',
            '          <el-descriptions-item :label="t(\'等待率\')">{{ cpu.wait }}%</el-descriptions-item>',
            '        </el-descriptions>',
            '      </el-card></el-col>',
            '      <el-col :xs="24" :md="12"><el-card shadow="never" class="fd-panel"><template #header><b>{{ t(\'内存\') }}</b></template>',
            '        <el-descriptions :column="1" border size="small">',
            '          <el-descriptions-item :label="t(\'总内存\')">{{ mem.total }} G</el-descriptions-item>',
            '          <el-descriptions-item :label="t(\'已用内存\')">{{ mem.used }} G</el-descriptions-item>',
            '          <el-descriptions-item :label="t(\'剩余内存\')">{{ mem.free }} G</el-descriptions-item>',
            '          <el-descriptions-item :label="t(\'使用率\')"><el-progress :percentage="memUsage" :stroke-width="10"></el-progress></el-descriptions-item>',
            '        </el-descriptions>',
            '      </el-card></el-col>',
            '      <el-col :xs="24" :md="12"><el-card shadow="never" class="fd-panel"><template #header><b>JVM</b></template>',
            '        <el-descriptions :column="1" border size="small">',
            '          <el-descriptions-item :label="t(\'JVM总内存\')">{{ jvm.total }} M</el-descriptions-item>',
            '          <el-descriptions-item :label="t(\'JVM已用内存\')">{{ jvmUsed }} M</el-descriptions-item>',
            '          <el-descriptions-item :label="t(\'JVM剩余内存\')">{{ jvm.free }} M</el-descriptions-item>',
            '          <el-descriptions-item :label="t(\'JVM最大内存\')">{{ jvm.max }} M</el-descriptions-item>',
            '          <el-descriptions-item :label="t(\'JDK版本\')">{{ jvm.version || \'-\' }}</el-descriptions-item>',
            '          <el-descriptions-item label="JavaHome">{{ jvm.home || \'-\' }}</el-descriptions-item>',
            '        </el-descriptions>',
            '      </el-card></el-col>',
            '    </el-row>',
            '    <el-card shadow="never" class="fd-panel"><template #header><b>{{ t(\'磁盘状态\') }}</b></template>',
            '      <el-table :data="sysFiles" border stripe style="width:100%">',
            '        <el-table-column prop="dirName" :label="t(\'盘符路径\')" min-width="160"></el-table-column>',
            '        <el-table-column prop="sysTypeName" :label="t(\'文件系统\')" min-width="120"></el-table-column>',
            '        <el-table-column prop="typeName" :label="t(\'盘符类型\')" min-width="120"></el-table-column>',
            '        <el-table-column prop="total" :label="t(\'总大小\')" min-width="110"></el-table-column>',
            '        <el-table-column prop="free" :label="t(\'可用大小\')" min-width="110"></el-table-column>',
            '        <el-table-column prop="used" :label="t(\'已用大小\')" min-width="110"></el-table-column>',
            '        <el-table-column :label="t(\'已用百分比\')" min-width="160"><template #default="scope"><el-progress :percentage="scope.row.usagePct" :stroke-width="10"></el-progress></template></el-table-column>',
            '      </el-table>',
            '    </el-card>',
            '  </template>',
            '</div>'
        ].join('\n'),
        setup: function (props) {
            var d = (props && props.server) || {};
            var sys = d.sys || {}, cpu = d.cpu || {}, mem = d.mem || {}, jvm = d.jvm || {};
            var sysFiles = (d.sysFiles || []).map(function (f) {
                return Object.assign({}, f, { usagePct: Math.max(0, Math.min(100, Math.round(f.usage || 0))) });
            });
            var memUsage = Math.max(0, Math.min(100, Math.round(((mem.used || 0) / (mem.total || 1)) * 100)));
            var jvmUsed = Math.round(((jvm.total || 0) - (jvm.free || 0)) * 100) / 100;
            var hasData = !!(sys.computerName || sys.osName || cpu.cpuNum || mem.total || jvm.total || sysFiles.length);
            return { sys: sys, cpu: cpu, mem: mem, jvm: jvm, sysFiles: sysFiles, memUsage: memUsage, jvmUsed: jvmUsed, hasData: hasData };
        }
    });

    // 登录页配置（中文 / 英文双语）
    F.pages['system/loginPage'] = page({
        template: [
            '<div class="fd-page"><el-card shadow="never">',
            '  <template #header><div class="fd-header"><span>{{ t(\'登录页配置\') }}</span><span class="fd-sub">{{ t(\'分别配置中文与英文文案，保存后对对应语言登录页生效\') }}</span></div></template>',
            '  <el-alert type="info" :closable="false" show-icon style="margin-bottom:16px" :title="t(\'配置键为 login.*，按语言区分 .zh / .en；能力列表每行一条\')"></el-alert>',
            '  <el-table :data="items" border stripe size="default">',
            '    <el-table-column prop="label" :label="t(\'配置项\')" width="170"></el-table-column>',
            '    <el-table-column prop="key" :label="t(\'配置键\')" width="160"></el-table-column>',
            '    <el-table-column :label="t(\'中文文案\')" min-width="260"><template #default="scope"><el-input v-model="zh[scope.row.key]" type="textarea" :rows="scope.row.key===\'capabilities\' ? 5 : 2"></el-input></template></el-table-column>',
            '    <el-table-column :label="t(\'英文文案\')" min-width="260"><template #default="scope"><el-input v-model="en[scope.row.key]" type="textarea" :rows="scope.row.key===\'capabilities\' ? 5 : 2"></el-input></template></el-table-column>',
            '  </el-table>',
            '  <div class="fd-toolbar">',
            '    <el-button type="primary" :loading="saving" @click="save()">{{ t(\'保存配置\') }}</el-button>',
            '    <el-button @click="resetDefaults()">{{ t(\'恢复默认文案\') }}</el-button>',
            '    <el-link type="primary" href="/manage/login" target="_blank">{{ t(\'预览登录页\') }}</el-link>',
            '  </div>',
            '</el-card></div>'
        ].join('\n'),
        setup: function (props) {
            var reactive = V.reactive, ref = V.ref;
            var items = (props && (props.rows || props.items)) || [];
            var zh = reactive({}), en = reactive({});
            items.forEach(function (i) { zh[i.key] = i.zh || ''; en[i.key] = i.en || ''; });
            var saving = ref(false);
            async function save() {
                saving.value = true;
                try {
                    var payload = {
                        keys: items.map(function (i) { return i.key; }).join('||'),
                        zhValues: items.map(function (i) { return zh[i.key] || ''; }).join('||'),
                        enValues: items.map(function (i) { return en[i.key] || ''; }).join('||')
                    };
                    var res = await F.api('/manage/system/loginPage/save', { method: 'POST', body: payload });
                    if (res && res.msg) global.ElementPlus.ElMessage.success(res.msg);
                    else F.notifySuccess();
                } catch (e) {} finally { saving.value = false; }
            }
            function resetDefaults() {
                items.forEach(function (i) { zh[i.key] = i.zhDefault || ''; en[i.key] = i.enDefault || ''; });
            }
            return { items: items, zh: zh, en: en, saving: saving, save: save, resetDefaults: resetDefaults };
        }
    });

    // 个人中心 / 修改密码 / 头像
    function profileView(mode) {
        F.pages['system/user/profile' + (mode ? '/' + mode : '')] = page({
            template: [
                '<div class="fd-page"><el-card shadow="never" style="max-width:680px"><template #header><b>{{ t(title) }}</b></template>',
                '  <el-form v-if="mode===\'resetPwd\'" label-width="120px">',
                '    <el-form-item :label="t(\'原密码\')"><el-input v-model="form.oldPassword" type="password" show-password></el-input></el-form-item>',
                '    <el-form-item :label="t(\'新密码\')"><el-input v-model="form.newPassword" type="password" show-password></el-input></el-form-item>',
                '    <el-form-item><el-button type="primary" @click="resetPwd()">{{ t(\'保存\') }}</el-button></el-form-item>',
                '  </el-form>',
                '  <el-form v-else-if="mode===\'avatar\'" label-width="120px">',
                '    <el-form-item :label="t(\'上传头像\')"><el-upload :action="\'/manage/system/user/profile/updateAvatar\'" :headers="headers" name="avatarfile" :show-file-list="false" :on-success="onAvatar"><el-button type="primary">{{ t(\'选择图片\') }}</el-button></el-upload></el-form-item>',
                '  </el-form>',
                '  <el-form v-else label-width="120px">',
                '    <el-form-item :label="t(\'用户名\')"><el-input v-model="form.userName"></el-input></el-form-item>',
                '    <el-form-item :label="t(\'手机号码\')"><el-input v-model="form.phonenumber"></el-input></el-form-item>',
                '    <el-form-item :label="t(\'邮箱\')"><el-input v-model="form.email"></el-input></el-form-item>',
                '    <el-form-item :label="t(\'性别\')"><el-radio-group v-model="form.sex"><el-radio value="0">{{ t(\'男\') }}</el-radio><el-radio value="1">{{ t(\'女\') }}</el-radio></el-radio-group></el-form-item>',
                '    <el-form-item><el-button type="primary" @click="saveProfile()">{{ t(\'保存\') }}</el-button></el-form-item>',
                '  </el-form>',
                '</el-card></div>'
            ].join('\n'),
            setup: function (props) {
                var reactive = V.reactive, form = reactive({});
                var u = (props && props.user) || {};
                Object.assign(form, { userName: u.userName || '', phonenumber: u.phonenumber || '', email: u.email || '', sex: u.sex || '0', oldPassword: '', newPassword: '' });
                async function saveProfile() { await F.api('/manage/system/user/profile/update', { method: 'POST', body: form }); F.notifySuccess(); }
                async function resetPwd() { await F.api('/manage/system/user/profile/resetPwd', { method: 'POST', body: form }); form.oldPassword = ''; form.newPassword = ''; F.notifySuccess(); }
                return { form: form, title: mode === 'resetPwd' ? '修改密码' : (mode === 'avatar' ? '修改头像' : '个人中心'), mode: mode, headers: { 'X-CSRF-Token': F.csrfToken() }, saveProfile: saveProfile, resetPwd: resetPwd, onAvatar: function () { F.notifySuccess(); } };
            }
        });
    }
    profileView('');
    profileView('resetPwd');
    profileView('avatar');
})(window);
