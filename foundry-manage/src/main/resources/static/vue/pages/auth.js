/**
 * 轻量登录 / 注册页（仅依赖 Vue 3，不加载 Element Plus，首屏体积减少约 1.4MB）
 * 与 shell.js 登录页保持一致的科技感视觉与服务端契约
 */
(function (global) {
    'use strict';
    var F = global.Foundry;
    if (!F) return;
    var V = global.Vue;
    var t = F.t;

    var hero = [
        '<div class="fd-login-hero">',
        '  <div class="fd-brand-mark"><span>K</span></div>',
        '  <div class="fd-hero-badge">FOUNDRY BOOT · SPRING BOOT 4</div>',
        '  <h1 class="fd-hero-title">{{ t(brand) }}</h1>',
        '  <p class="fd-hero-slogan">{{ t(slogan) }}</p>',
        '  <ul class="fd-hero-features"><li v-for="(c, i) in capabilities" :key="i"><span class="fd-dot"></span>{{ t(c) }}</li></ul>',
        '  <div class="fd-tech-tags"><span>Spring Boot 4</span><span>Spring Security 7</span><span>Vue 3</span><span>Element Plus</span><span>JDK 25</span></div>',
        '</div>'
    ].join('\n');

    var AUTH_PROPS = ['captchaEnabled', 'captchaType', 'captchaUrl', 'isRemembered', 'isAllowRegister',
        'loginBrand', 'loginSlogan', 'loginWelcome', 'loginCapabilities', 'loginFormTitle',
        'loginUsername', 'loginPassword', 'loginCaptcha', 'loginRemember', 'loginButton'];

    F.pages['login'] = {
        name: 'FdLoginLight',
        props: AUTH_PROPS,
        template: [
            '<div class="fd-login-wrap"><div class="fd-login-grid"></div>',
            '  <div class="fd-login-orb orb-a"></div><div class="fd-login-orb orb-b"></div><div class="fd-login-orb orb-c"></div>',
            '  <div class="fd-login-shell">',
            hero,
            '    <div class="fd-login-card">',
            '      <div class="fd-login-card-head"><div><div class="fd-card-kicker">{{ t(welcome) }}</div><h2 class="fd-login-title">{{ t(formTitle) }}</h2></div>',
            '        <div class="fd-login-lang"><a href="javascript:void(0)" @click="switchLang(\'zh\')">中文</a><i>/</i><a href="javascript:void(0)" @click="switchLang(\'en\')">EN</a></div></div>',
            '      <form class="fd-login-form" @submit.prevent="submit()">',
            '        <label class="fd-field"><span>{{ t(usernameLabel) }}</span><input class="fd-input" v-model="form.username" autocomplete="username" placeholder="admin"></label>',
            '        <label class="fd-field"><span>{{ t(passwordLabel) }}</span><input class="fd-input" type="password" v-model="form.password" autocomplete="current-password" :placeholder="t(passwordLabel)"></label>',
            '        <label v-if="captchaEnabled" class="fd-field"><span>{{ t(captchaLabel) }}</span><div class="fd-captcha-row"><input class="fd-input" v-model="form.code" :placeholder="t(captchaLabel)"><img :src="captchaUrl" @click="refreshCaptcha()" alt="captcha" :title="t(\'点击刷新\')"></div></label>',
            '        <div v-if="errorMsg" class="fd-login-error">{{ errorMsg }}</div>',
            '        <div class="fd-login-row"><label v-if="rememberEnabled" class="fd-checkbox"><input type="checkbox" v-model="form.rememberme"><span>{{ t(rememberLabel) }}</span></label>',
            '          <a v-if="allowRegister" class="fd-link" href="/manage/register">{{ t(\'立即注册\') }}</a></div>',
            '        <button type="submit" class="fd-login-submit" :disabled="loading">{{ loading ? t(\'正在验证登录，请稍候...\') : t(buttonLabel) }}</button>',
            '      </form>',
            '      <div class="fd-login-foot"><span>Foundry Boot</span><span>© 2026 Foundry Boot</span></div>',
            '    </div>',
            '  </div>',
            '</div>'
        ].join('\n'),
        setup: function (props) {
            var reactive = V.reactive, ref = V.ref;
            var captchaEnabled = !!(props && props.captchaEnabled);
            var captchaType = (props && props.captchaType) || 'math';
            var captchaUrl = ref((props && props.captchaUrl) || '');
            var form = reactive({ username: 'admin', password: '', rememberme: true, code: '' });
            var loading = ref(false), errorMsg = ref('');
            function refreshCaptcha() {
                captchaUrl.value = '/manage/captcha/captchaImage?type=' + captchaType + '&t=' + Date.now();
            }
            function switchLang(lang) { global.location.href = '/manage/login?lang=' + lang; }
            async function submit() {
                errorMsg.value = '';
                if (!form.username) { errorMsg.value = t('请输入用户名'); return; }
                if (!form.password) { errorMsg.value = t('请输入密码'); return; }
                if (captchaEnabled && !form.code) { errorMsg.value = t('请输入验证码'); return; }
                loading.value = true;
                try {
                    var body = { username: form.username, password: form.password, rememberMe: form.rememberme };
                    if (captchaEnabled) body.validateCode = form.code;
                    var res = await F.api('/manage/login', { method: 'POST', body: body });
                    if (res.code === 0) global.location.href = '/manage/index';
                    else errorMsg.value = res.msg || t('登录失败');
                } catch (e) {
                    errorMsg.value = e.message || t('登录失败');
                    form.code = '';
                    if (captchaEnabled) refreshCaptcha();
                } finally { loading.value = false; }
            }
            return {
                t: t, form: form, loading: loading, errorMsg: errorMsg,
                captchaEnabled: captchaEnabled, rememberEnabled: !!(props && props.isRemembered),
                allowRegister: !!(props && props.isAllowRegister),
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
    };

    F.pages['register'] = {
        name: 'FdRegisterLight',
        props: AUTH_PROPS,
        template: [
            '<div class="fd-login-wrap"><div class="fd-login-grid"></div>',
            '  <div class="fd-login-orb orb-a"></div><div class="fd-login-orb orb-b"></div>',
            '  <div class="fd-login-shell">',
            hero,
            '    <div class="fd-login-card">',
            '      <div class="fd-login-card-head"><div><div class="fd-card-kicker">{{ t(\'欢迎使用\') }}</div><h2 class="fd-login-title">{{ t(\'系统注册\') }}</h2></div>',
            '        <div class="fd-login-lang"><a href="javascript:void(0)" @click="switchLang(\'zh\')">中文</a><i>/</i><a href="javascript:void(0)" @click="switchLang(\'en\')">EN</a></div></div>',
            '      <form class="fd-login-form" @submit.prevent="submit()">',
            '        <label class="fd-field"><span>{{ t(\'用户名\') }}</span><input class="fd-input" v-model="form.username" placeholder="admin"></label>',
            '        <label class="fd-field"><span>{{ t(\'密码\') }}</span><input class="fd-input" type="password" v-model="form.password"></label>',
            '        <label class="fd-field"><span>{{ t(\'确认密码\') }}</span><input class="fd-input" type="password" v-model="form.confirm"></label>',
            '        <label v-if="captchaEnabled" class="fd-field"><span>{{ t(\'验证码\') }}</span><div class="fd-captcha-row"><input class="fd-input" v-model="form.code"><img :src="captchaUrl" @click="refreshCaptcha()" alt="captcha"></div></label>',
            '        <div v-if="errorMsg" class="fd-login-error">{{ errorMsg }}</div>',
            '        <div class="fd-login-row"><a class="fd-link" href="/manage/login">{{ t(\'直接登录\') }}</a></div>',
            '        <button type="submit" class="fd-login-submit" :disabled="loading">{{ t(\'注册\') }}</button>',
            '      </form>',
            '    </div>',
            '  </div>',
            '</div>'
        ].join('\n'),
        setup: function (props) {
            var reactive = V.reactive, ref = V.ref;
            var captchaEnabled = !!(props && props.captchaEnabled);
            var captchaType = (props && props.captchaType) || 'math';
            var captchaUrl = ref((props && props.captchaUrl) || '');
            var form = reactive({ username: '', password: '', confirm: '', code: '' });
            var loading = ref(false), errorMsg = ref('');
            function refreshCaptcha() { captchaUrl.value = '/manage/captcha/captchaImage?type=' + captchaType + '&t=' + Date.now(); }
            function switchLang(lang) { global.location.href = '/manage/register?lang=' + lang; }
            async function submit() {
                errorMsg.value = '';
                if (form.password !== form.confirm) { errorMsg.value = t('两次密码不一致'); return; }
                loading.value = true;
                try {
                    var body = { username: form.username, password: form.password };
                    if (captchaEnabled) body.validateCode = form.code;
                    var res = await F.api('/manage/register', { method: 'POST', body: body });
                    if (res.code === 0) global.location.href = '/manage/login';
                    else errorMsg.value = res.msg || t('注册失败');
                } catch (e) {
                    errorMsg.value = e.message || t('注册失败');
                    form.code = '';
                    if (captchaEnabled) refreshCaptcha();
                } finally { loading.value = false; }
            }
            return {
                t: t, form: form, loading: loading, errorMsg: errorMsg,
                captchaEnabled: captchaEnabled, captchaUrl: captchaUrl,
                refreshCaptcha: refreshCaptcha, switchLang: switchLang, submit: submit
            };
        }
    };
})(window);
