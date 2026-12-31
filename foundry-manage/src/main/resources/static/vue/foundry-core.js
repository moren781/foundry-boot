/**
 * Foundry Vue 3 + Element Plus 核心基座（UMD 浏览器版，无需构建）
 * 复用 Spring Security Session + CSRF + 服务端权限与 i18n 上下文
 */
(function (global) {
    'use strict';

    // 主题初始化：iframe 内页面加载时也应用当前主题（与外壳 localStorage 同步）
    try {
        if (global.localStorage && global.localStorage.getItem('fd-theme') === 'dark') {
            document.documentElement.classList.add('dark');
        }
    } catch (e) { /* 忽略隐私模式等异常 */ }

    var ctxEl = document.getElementById('foundry-context');
    var ctx = {};
    if (ctxEl) {
        try { ctx = JSON.parse(ctxEl.textContent || '{}'); } catch (e) { ctx = {}; }
    }
    if (global.__FOUNDRY_CTX__) {
        ctx = Object.assign({}, ctx, global.__FOUNDRY_CTX__);
    }
    var DICT = global.__FOUNDRY_I18N_DICT__ || {};
    var lang = ctx.lang || 'zh';

    function t(text) {
        if (text === undefined || text === null) return '';
        var s = String(text);
        return lang === 'en' ? (DICT[s] || s) : s;
    }

    function hasPerm(code) {
        if (!code) return true;
        if (ctx.isAdmin) return true;
        var perms = ctx.permissions || [];
        return perms.indexOf('*:*:*') >= 0 || perms.indexOf(code) >= 0;
    }

    function csrfToken() {
        var meta = document.querySelector('meta[name="csrf-token"]');
        return (meta && meta.getAttribute('content')) || ctx.csrfToken || '';
    }

    function serialize(params) {
        if (!params) return '';
        var sp = new URLSearchParams();
        Object.keys(params).forEach(function (k) {
            var v = params[k];
            if (v === undefined || v === null || v === '') return;
            if (Array.isArray(v)) {
                // Spring MVC 将逗号分隔字符串绑定为 Long[] / String[] / Integer[]
                var simple = v.every(function (x) { return x === null || x === undefined || typeof x === 'string' || typeof x === 'number' || typeof x === 'boolean'; });
                sp.append(k, simple ? v.join(',') : JSON.stringify(v));
            } else if (typeof v === 'object') {
                sp.append(k, JSON.stringify(v));
            } else {
                sp.append(k, String(v));
            }
        });
        return sp.toString();
    }

    function notifyError(msg) {
        if (global.ElementPlus && global.ElementPlus.ElMessage) {
            global.ElementPlus.ElMessage.error(msg || '操作失败');
        }
    }

    function notifySuccess(msg) {
        if (global.ElementPlus && global.ElementPlus.ElMessage) {
            global.ElementPlus.ElMessage.success(msg || t('操作成功'));
        }
    }

    async function api(url, options) {
        options = options || {};
        var method = (options.method || 'GET').toUpperCase();
        var headers = Object.assign({ 'X-CSRF-Token': csrfToken() }, options.headers || {});
        var body = options.body;
        if (body !== undefined && body !== null && !(body instanceof FormData) && typeof body !== 'string') {
            headers['Content-Type'] = 'application/x-www-form-urlencoded; charset=UTF-8';
            body = serialize(body);
        }
        var res = await fetch(url, {
            method: method,
            headers: headers,
            body: method === 'GET' ? undefined : body,
            credentials: 'same-origin'
        });
        if (res.redirected && res.url.indexOf('/manage/login') >= 0) {
            global.location.href = '/manage/login';
            throw new Error('登录已超时，请重新登录');
        }
        var text = await res.text();
        var data;
        try { data = text ? JSON.parse(text) : {}; } catch (e) {
            throw new Error('服务响应格式异常（HTTP ' + res.status + '）');
        }
        if (data && data.code !== undefined && data.code !== 0 && data.code !== 200) {
            var msg = data.msg || '操作失败';
            notifyError(msg);
            throw new Error(msg);
        }
        return data;
    }

    function qs(name) {
        var m = new RegExp('[?&]' + name + '=([^&#]*)').exec(global.location.search);
        return m ? decodeURIComponent(m[1]) : '';
    }

    function pathId() {
        var m = /\/(\d+)(?:\/)?$/.exec(global.location.pathname);
        return m ? m[1] : '';
    }

    /** 通用 CRUD 页面组件生成器 */
    function createCrud(config) {
        var pk = config.pk || 'id';
        var listUrl = config.listUrl;
        var createUrl = config.createUrl;
        var updateUrl = config.updateUrl;
        var deleteUrl = config.deleteUrl;
        var perm = config.perm || '';
        var searchFields = config.search || [];
        var columns = config.columns || [];
        var formFields = config.fields || [];
        var rowActions = config.rowActions || [];
        var toolbar = config.toolbar || [];

        return {
            name: 'FoundryCrud_' + (config.name || 'page'),
            template: [
                '<div class="fd-page">',
                '  <el-card shadow="never" class="fd-card">',
                '    <template #header><div class="fd-header"><span>{{ t(title) }}</span><span class="fd-sub">{{ t(subtitle) }}</span></div></template>',
                '    <el-form v-if="searchFields.length" :model="query" inline size="default" class="fd-search">',
                '      <el-form-item v-for="f in searchFields" :key="f.field" :label="t(f.label)">',
                '        <el-select v-if="f.type===\'select\'" v-model="query[f.field]" :placeholder="t(\'全部\')" clearable style="width:180px">',
                '          <el-option v-for="o in optionsOf(f)" :key="o.value" :label="t(o.label)" :value="o.value"></el-option>',
                '        </el-select>',
                '        <el-date-picker v-else-if="f.type===\'date\'" v-model="query[f.field]" type="date" value-format="YYYY-MM-DD" :placeholder="t(f.label)"></el-date-picker>',
                '        <el-input v-else v-model="query[f.field]" :placeholder="t(f.label)" clearable style="width:200px" @keyup.enter="load()"></el-input>',
                '      </el-form-item>',
                '      <el-form-item>',
                '        <el-button type="primary" @click="load()">{{ t(\'搜索\') }}</el-button>',
                '        <el-button @click="resetQuery()">{{ t(\'重置\') }}</el-button>',
                '      </el-form-item>',
                '    </el-form>',
                '    <div class="fd-toolbar">',
                '      <el-button v-for="b in visibleToolbar" :key="b.label" :type="b.type || \'primary\'" :plain="!!b.plain" size="default" @click="runToolbar(b)">{{ t(b.label) }}</el-button>',
                '    </div>',
                '    <el-table ref="tableRef" :data="rows" v-loading="loading" border stripe size="default" style="width:100%" @selection-change="onSelect" :row-key="config.rowKey" :tree-props="config.treeProps" :default-expand-all="!!config.treeProps">',
                '      <el-table-column v-if="config.selectable" type="selection" width="46"></el-table-column>',
                '      <el-table-column v-for="c in columns" :key="c.prop" :prop="c.prop" :label="t(c.label)" :min-width="c.width || c.minWidth || 80" :align="c.align || \'left\'" show-overflow-tooltip>',
                '        <template #default="scope">',
                '          <span v-if="c.format" v-html="c.format(scope.row, t)"></span>',
                '          <span v-else>{{ scope.row[c.prop] }}</span>',
                '        </template>',
                '      </el-table-column>',
                '      <el-table-column v-if="visibleRowActions.length" :label="t(\'操作\')" :width="actionWidth" fixed="right">',
                '        <template #default="scope">',
                '          <el-button v-for="a in visibleRowActions" :key="a.label" link :type="a.type || \'primary\'" size="small" @click="runRowAction(a, scope.row)">{{ t(a.label) }}</el-button>',
                '        </template>',
                '      </el-table-column>',
                '    </el-table>',
                '    <div class="fd-pagination" v-if="!config.noPage">',
                '      <el-pagination background layout="total, sizes, prev, pager, next" :total="total" v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :page-sizes="[10,20,50,100]" @size-change="load()" @current-change="load()"></el-pagination>',
                '    </div>',
                '  </el-card>',
                '  <el-dialog v-model="dialogVisible" :title="t(dialogTitle)" :width="config.dialogWidth || \'620px\'" destroy-on-close>',
                '    <el-form ref="formRef" :model="form" :rules="rules" label-width="130px">',
                '      <div v-for="f in formFields" :key="f.field">',
                '        <input v-if="f.type===\'hidden\'" type="hidden" :value="form[f.field]">',
                '        <el-form-item v-else :label="t(f.label)" :prop="f.field">',
                '        <el-tree-select v-if="f.type===\'tree-select\'" v-model="form[f.field]" :data="treeData[f.field] || []" :props="{ value: f.valueField || \'value\', label: f.labelField || \'label\', children: \'children\' }" :disabled="!!f.readonly" check-strictly :render-after-expand="false" filterable default-expand-all clearable style="width:100%"></el-tree-select>',
                '        <div v-else-if="f.type===\'tree-check\'" class="fd-tree-check">',
                '          <div class="fd-tree-check-bar"><el-checkbox v-model="treeCheckAll[f.field]" @change="toggleTreeAll(f, $event)">{{ t(\'全选\') }}</el-checkbox><el-button link type="primary" size="small" @click="expandTreeAll(f, true)">{{ t(\'展开全部\') }}</el-button><el-button link type="primary" size="small" @click="expandTreeAll(f, false)">{{ t(\'折叠全部\') }}</el-button></div>',
                '          <el-tree :ref="(el) => setTreeRef(f.field, el)" :data="treeData[f.field] || []" :props="{ label: \'label\', children: \'children\' }" node-key="id" show-checkbox default-expand-all :default-checked-keys="checkedKeys[f.field] || []" class="fd-auth-tree"></el-tree>',
                '        </div>',
                '        <el-select v-else-if="f.type===\'multi-select\'" v-model="form[f.field]" multiple :disabled="!!f.readonly" filterable clearable collapse-tags style="width:100%">',
                '          <el-option v-for="o in optionsOf(f)" :key="o.value" :label="t(o.label)" :value="o.value"></el-option>',
                '        </el-select>',
                '        <el-select v-else-if="f.type===\'select\'" v-model="form[f.field]" :disabled="!!f.readonly" clearable style="width:100%">',
                '          <el-option v-for="o in optionsOf(f)" :key="o.value" :label="t(o.label)" :value="o.value"></el-option>',
                '        </el-select>',
                '        <el-input v-else-if="f.type===\'textarea\'" type="textarea" :rows="3" v-model="form[f.field]" :disabled="!!f.readonly"></el-input>',
                '        <el-input-number v-else-if="f.type===\'number\'" v-model="form[f.field]" :min="0" :disabled="!!f.readonly" style="width:100%"></el-input-number>',
                '        <el-switch v-else-if="f.type===\'switch\'" v-model="form[f.field]" :disabled="!!f.readonly" active-value="0" inactive-value="1"></el-switch>',
                '        <el-radio-group v-else-if="f.type===\'radio\'" v-model="form[f.field]" :disabled="!!f.readonly">',
                '          <el-radio v-for="o in optionsOf(f)" :key="o.value" :value="o.value">{{ t(o.label) }}</el-radio>',
                '        </el-radio-group>',
                '        <el-date-picker v-else-if="f.type===\'date\' || f.type===\'datetime\'" v-model="form[f.field]" :type="f.type===\'date\' ? \'date\' : \'datetime\'" :value-format="f.type===\'date\' ? \'YYYY-MM-DD\' : \'YYYY-MM-DD HH:mm:ss\'" :disabled="!!f.readonly" style="width:100%"></el-date-picker>',
                '        <el-input v-else :type="f.type===\'password\' ? \'password\' : \'text\'" v-model="form[f.field]" :disabled="!!f.readonly" :placeholder="t(f.placeholder || f.label)"></el-input>',
                '        </el-form-item>',
                '      </div>',
                '    </el-form>',
                '    <template #footer>',
                '      <el-button @click="dialogVisible=false">{{ t(\'取消\') }}</el-button>',
                '      <el-button v-if="mode!==\'view\'" type="primary" :loading="saving" @click="save()">{{ t(\'确定\') }}</el-button>',
                '    </template>',
                '  </el-dialog>',
                '  <el-dialog v-model="importVisible" :title="t((config.importConfig && config.importConfig.title) || \'导入数据\')" width="520px" destroy-on-close>',
                '    <el-form label-width="120px">',
                '      <el-form-item :label="t(\'导入模板\')"><el-link type="primary" :href="importTemplateUrl">{{ t(\'下载导入模板\') }}</el-link></el-form-item>',
                '      <el-form-item :label="t(\'选择文件\')"><el-upload :auto-upload="false" :limit="1" :on-change="onImportFile" :file-list="importFiles" accept=".xls,.xlsx"><el-button type="primary">{{ t(\'选择Excel文件\') }}</el-button></el-upload></el-form-item>',
                '      <el-form-item :label="t(\'更新支持\')"><el-checkbox v-model="importUpdateSupport">{{ t(\'编码已存在时更新\') }}</el-checkbox></el-form-item>',
                '    </el-form>',
                '    <template #footer>',
                '      <el-button @click="importVisible=false">{{ t(\'取消\') }}</el-button>',
                '      <el-button type="primary" :loading="importing" @click="doImport()">{{ t(\'开始导入\') }}</el-button>',
                '    </template>',
                '  </el-dialog>',
                '  <el-dialog v-model="modalVisible" :title="t(modalTitle)" :width="modalWidth" destroy-on-close>',
                '    <component :is="modalComp" v-if="modalComp" :payload="modalPayload" @done="onModalDone" @cancel="modalVisible=false"></component>',
                '  </el-dialog>',
                '</div>'
            ].join('\n'),
            setup: function (props, vctx) {
                var ref = global.Vue.ref, reactive = global.Vue.reactive, computed = global.Vue.computed, onMounted = global.Vue.onMounted;
                var P = Object.assign({}, (global.Foundry && global.Foundry.currentProps) || {}, (vctx && vctx.attrs) || {}, props || {});
                var intentApplied = false;
                var query = reactive({ pageNum: 1, pageSize: 10 });
                var defaults = typeof config.defaultQuery === 'function' ? config.defaultQuery() : (config.defaultQuery || {});
                Object.assign(query, defaults);
                var rows = ref([]), total = ref(0), loading = ref(false), selection = ref([]);
                var dialogVisible = ref(false), dialogTitle = ref(''), mode = ref('add'), saving = ref(false);
                var form = reactive({}), formRef = ref(null), tableRef = ref(null);
                var treeRaw = {}, treeData = reactive({});
                var treeRefs = {}, checkedKeys = reactive({}), treeCheckAll = reactive({});
                var importVisible = ref(false), importFile = ref(null), importFiles = ref([]);
                var importUpdateSupport = ref(false), importing = ref(false);
                var importTemplateUrl = (config.importConfig && config.importConfig.templateUrl) || '';
                var modalVisible = ref(false), modalTitle = ref(''), modalComp = ref(null), modalPayload = ref(null);
                var modalWidth = ref('680px');

                function openModal(name, payload) {
                    var def = (global.Foundry && global.Foundry.modals && global.Foundry.modals[name]) || {};
                    modalComp.value = def.component || null;
                    modalTitle.value = def.title || name;
                    modalWidth.value = def.width || '680px';
                    modalPayload.value = payload || {};
                    modalVisible.value = true;
                }
                function onModalDone() { modalVisible.value = false; load(); }

                function setTreeRef(field, el) { treeRefs[field] = el; }
                function expandTreeAll(f, expand) {
                    var inst = treeRefs[f.field];
                    if (!inst) return;
                    var nodes = inst.store?.nodesMap || {};
                    Object.keys(nodes).forEach(function (k) { nodes[k].expanded = !!expand; });
                }
                function toggleTreeAll(f, checked) {
                    var inst = treeRefs[f.field];
                    if (inst) inst.setCheckedKeys(checked ? getAllIds(treeData[f.field] || []) : []);
                }
                function getAllIds(nodes) {
                    var out = [];
                    (nodes || []).forEach(function (n) { out.push(n.id); out = out.concat(getAllIds(n.children)); });
                    return out;
                }
                function stripHtml(s) {
                    return String(s === undefined || s === null ? '' : s)
                        .replace(/<[^>]*>/g, '')
                        .replace(/&nbsp;/gi, ' ')
                        .replace(/&amp;/gi, '&')
                        .replace(/&lt;/gi, '<')
                        .replace(/&gt;/gi, '>')
                        .replace(/\s+/g, ' ')
                        .trim();
                }

                function optionsOf(f) {
                    return typeof f.options === 'function' ? f.options() : (f.options || []);
                }

                /** 把平面或嵌套数据构建为 el-tree / el-tree-select 可用的树 */
                function buildTreeOptions(f) {
                    var t = f.tree || {};
                    var list = treeRaw[f.field] || [];
                    var idF = t.idField || 'id', labelF = t.labelField || 'label', parentF = t.parentField || 'parentId';
                    var items = list.filter(function (item) { return !t.filter || t.filter(item); });
                    var idOf = function (item) { return item[idF]; };
                    var pidOf = function (item) { return item[parentF]; };
                    var labelOf = function (item) { return t.labelHtml ? stripHtml(item[labelF]) : item[labelF]; };
                    var banned = {};
                    if (t.excludeSelf && form[config.pk]) {
                        var queue = [form[config.pk]];
                        queue.forEach(function (id) { banned[id] = true; });
                        var changed = true;
                        while (changed) {
                            changed = false;
                            items.forEach(function (item) {
                                if (pidOf(item) && banned[pidOf(item)] && !banned[idOf(item)]) { banned[idOf(item)] = true; changed = true; }
                            });
                        }
                    }
                    var nodes = {}, roots = [];
                    items.forEach(function (item) {
                        if (banned[idOf(item)]) return;
                        nodes[idOf(item)] = { id: idOf(item), value: idOf(item), label: labelOf(item), children: [] };
                    });
                    items.forEach(function (item) {
                        if (banned[idOf(item)]) return;
                        var node = nodes[idOf(item)];
                        var pid = pidOf(item);
                        if (pid && nodes[pid]) nodes[pid].children.push(node);
                        else roots.push(node);
                    });
                    if (t.rootLabel) roots.unshift({ id: 0, value: 0, label: t.rootLabel, children: [] });
                    treeData[f.field] = roots;
                    if (f.type === 'tree-check' && t.checkedOf) {
                        checkedKeys[f.field] = items.filter(t.checkedOf).map(idOf);
                    } else if (f.type === 'tree-check' && !checkedKeys[f.field]) {
                        checkedKeys[f.field] = [];
                    }
                }

                async function loadTreeField(f) {
                    var t = f.tree || {};
                    if (!t.url) return;
                    var url = t.url;
                    if (t.param && t.paramValue) {
                        url += (url.indexOf('?') >= 0 ? '&' : '?') + t.param + '=' + encodeURIComponent(t.paramValue);
                    }
                    var data = await api(url, { method: t.method || 'POST', body: t.body || {} });
                    var list = Array.isArray(data) ? data : (data.rows || data.data || []);
                    treeRaw[f.field] = list;
                    buildTreeOptions(f);
                }

                async function loadTreeFields() {
                    var fields = formFields.filter(function (f) { return (f.type === 'tree-select' || f.type === 'tree-check') && f.tree && f.tree.url; });
                    for (var i = 0; i < fields.length; i++) {
                        try { await loadTreeField(fields[i]); }
                        catch (e) { treeData[fields[i].field] = []; }
                    }
                }

                function loadOptionsFields() {
                    formFields.filter(function (f) { return f.type === 'multi-select' && f.optionsUrl; }).forEach(function (f) {
                        api(f.optionsUrl, { method: f.optionsMethod || 'POST', body: f.optionsBody || { pageSize: 500 } })
                            .then(function (data) {
                                var list = Array.isArray(data) ? data : (data.rows || data.data || []);
                                f.options = list.map(function (item) {
                                    return { label: String(item[f.labelField || 'roleName']), value: String(item[f.valueField || 'roleId']) };
                                });
                            }).catch(function () { f.options = []; });
                    });
                }

                var rules = computed(function () {
                    var r = {};
                    formFields.forEach(function (f) {
                        var active = f.requiredOn ? f.requiredOn.indexOf(mode.value) >= 0 : (f.required && mode.value !== 'view');
                        if (active) {
                            r[f.field] = [{ required: true, message: t('请输入') + t(f.label), trigger: 'blur' }];
                        }
                    });
                    return r;
                });
                var visibleToolbar = computed(function () {
                    return toolbar.filter(function (b) { return hasPerm(b.perm || perm + ':*'); });
                });
                var visibleRowActions = computed(function () {
                    return rowActions.filter(function (a) { return hasPerm(a.perm || perm + ':*'); });
                });
                var actionWidth = computed(function () { return Math.max(90, visibleRowActions.value.length * 66 + 20); });

                async function load() {
                    loading.value = true;
                    try {
                        var p = Object.assign({}, query);
                        var data = await api(listUrl, { method: 'POST', body: p });
                        if (Array.isArray(data)) {
                            rows.value = data;
                            total.value = data.length;
                        } else {
                            rows.value = data.rows || data.data || [];
                            total.value = data.total !== undefined ? data.total : rows.value.length;
                        }
                        if (config.transformRows) rows.value = config.transformRows(rows.value);
                        applyIntent();
                    } catch (e) { rows.value = []; }
                    finally { loading.value = false; }
                }

                function applyIntent() {
                    if (intentApplied || !P.intent) return;
                    intentApplied = true;
                    var intent = P.intent;
                    var targetId = P.targetId;
                    var row = targetId ? rows.value.find(function (r) { return String(r[pk]) === String(targetId); }) : null;
                    if (intent === 'add') {
                        var init = Object.assign({}, config.defaultForm || {});
                        if (P.parentId && config.parentField) init[config.parentField] = Number(P.parentId);
                        openForm('add', init);
                    } else if ((intent === 'edit' || intent === 'view') && row) {
                        openForm(intent, row);
                    }
                }

                function resetQuery() {
                    Object.keys(query).forEach(function (k) {
                        if (k !== 'pageNum' && k !== 'pageSize') query[k] = '';
                    });
                    query.pageNum = 1;
                    load();
                }

                function onSelect(val) { selection.value = val; }

                async function openForm(m, row) {
                    mode.value = m;
                    dialogTitle.value = m === 'add' ? t('新增') + t(config.title) : (m === 'view' ? t('查看') + t(config.title) : t('修改') + t(config.title));
                    formFields.forEach(function (f) {
                        form[f.field] = row && row[f.field] !== undefined ? row[f.field] : (f.default !== undefined ? f.default : '');
                    });
                    if (row) Object.keys(row).forEach(function (k) { if (!(k in form)) form[k] = row[k]; });
                    formFields.forEach(function (f) { if (f.type === 'tree-check') checkedKeys[f.field] = []; });
                    if (config.onOpenForm) await config.onOpenForm(form, m, row, { api: api, t: t, loadTreeField: loadTreeField });
                    for (var i = 0; i < formFields.length; i++) {
                        var f = formFields[i];
                        if (f.type === 'tree-select' || f.type === 'tree-check') {
                            if (f.tree && f.tree.url) {
                                try { await loadTreeField(f); } catch (e) { treeData[f.field] = []; }
                            } else if (treeRaw[f.field]) {
                                buildTreeOptions(f);
                            }
                        }
                    }
                    formFields.forEach(function (f) {
                        if (f.type === 'tree-check') checkedKeys[f.field] = (checkedKeys[f.field] || []).slice();
                    });
                    dialogVisible.value = true;
                }

                async function save() {
                    if (formRef.value) {
                        try { await formRef.value.validate(); } catch (e) { return; }
                    }
                    saving.value = true;
                    try {
                        var url = mode.value === 'add' ? createUrl : updateUrl;
                        formFields.forEach(function (f) {
                            if (f.type === 'tree-check' && treeRefs[f.field]) {
                                var inst = treeRefs[f.field];
                                form[f.field] = inst.getCheckedKeys(false).concat(inst.getHalfCheckedKeys());
                            }
                        });
                        if (config.beforeSave) await config.beforeSave(form, mode.value);
                        await api(url, { method: 'POST', body: Object.assign({}, form) });
                        notifySuccess();
                        dialogVisible.value = false;
                        load();
                    } catch (e) { /* api 已提示 */ }
                    finally { saving.value = false; }
                }

                async function removeRows(url, ids) {
                    if (!ids || !ids.length) {
                        global.ElementPlus.ElMessage.warning(t('请先选择数据'));
                        return;
                    }
                    try {
                        await global.ElementPlus.ElMessageBox.confirm(t('确认删除选中的数据吗？'), t('提示'), { type: 'warning' });
                        var body = {};
                        body[config.idsParam || 'ids'] = ids.join(',');
                        var targetUrl = typeof config.deleteUrlBuilder === 'function' ? config.deleteUrlBuilder(ids) : url;
                        await api(targetUrl, { method: 'POST', body: body });
                        notifySuccess();
                        load();
                    } catch (e) { /* 取消或失败 */ }
                }

                function onImportFile(file, files) {
                    importFile.value = file.raw || file;
                    importFiles.value = files.slice(-1);
                }
                async function doImport() {
                    if (!importFile.value) { global.ElementPlus.ElMessage.warning(t('请先选择Excel文件')); return; }
                    var ic = config.importConfig || {};
                    var fd = new FormData();
                    fd.append('file', importFile.value);
                    fd.append('updateSupport', importUpdateSupport.value ? 'true' : 'false');
                    importing.value = true;
                    try {
                        var res = await api(ic.importUrl, { method: 'POST', body: fd });
                        if (res && res.msg) global.ElementPlus.ElMessage.success(res.msg);
                        else notifySuccess();
                        importVisible.value = false;
                        importFile.value = null;
                        importFiles.value = [];
                        load();
                    } catch (e) { /* api 已提示 */ }
                    finally { importing.value = false; }
                }
                async function doExport() {
                    var ec = config.exportConfig || {};
                    try {
                        var res = await api(ec.url, { method: 'POST', body: Object.assign({}, query) });
                        var fileName = typeof res === 'string' ? res : (res && (res.data || res.msg));
                        if (fileName && fileName.indexOf('.xls') >= 0) {
                            var a = document.createElement('a');
                            a.href = '/manage/common/download?fileName=' + encodeURIComponent(fileName);
                            document.body.appendChild(a); a.click(); document.body.removeChild(a);
                        }
                    } catch (e) { /* api 已提示 */ }
                }

                function toggleAllRows(expand) {
                    var tbl = tableRef.value;
                    if (!tbl) return;
                    (function walk(list) {
                        (list || []).forEach(function (r) {
                            if (tbl.toggleRowExpansion) tbl.toggleRowExpansion(r, expand);
                            if (r.children && r.children.length) walk(r.children);
                        });
                    })(rows.value);
                }

                function runToolbar(b) {
                    if (b.action === 'expandAll' || b.action === 'collapseAll') return toggleAllRows(b.action === 'expandAll');
                    if (b.action === 'add') return openForm('add', null);
                    if (b.action === 'remove') return removeRows(deleteUrl, selection.value.map(function (r) { return r[pk]; }));
                    if (b.action === 'import') {
                        importFile.value = null;
                        importFiles.value = [];
                        importVisible.value = true;
                        return;
                    }
                    if (b.action === 'export') return doExport();
                    if (b.modal) return openModal(b.modal, { selection: selection.value });
                    if (b.handler) return b.handler({ load: load, query: query, selection: selection.value, api: api, t: t, notifySuccess: notifySuccess, openForm: openForm });
                }

                function runRowAction(a, row) {
                    if (a.action === 'edit') return openForm('edit', row);
                    if (a.action === 'view') return openForm('view', row);
                    if (a.action === 'remove') return removeRows(deleteUrl, [row[pk]]);
                    if (a.modal) return openModal(a.modal, row);
                    if (a.handler) return a.handler(row, { load: load, api: api, t: t, notifySuccess: notifySuccess, openForm: openForm, form: form });
                }

                onMounted(function () {
                    load();
                    loadTreeFields();
                    loadOptionsFields();
                    if (config.onMounted) config.onMounted({ load: load, openForm: openForm, query: query });
                });

                return {
                    config: config, title: config.title || '', subtitle: config.subtitle || '',
                    searchFields: searchFields, columns: columns, formFields: formFields,
                    query: query, rows: rows, total: total, loading: loading, selection: selection, tableRef: tableRef,
                    dialogVisible: dialogVisible, dialogTitle: dialogTitle, mode: mode, saving: saving,
                    form: form, formRef: formRef, rules: rules, treeData: treeData, treeCheckAll: treeCheckAll, checkedKeys: checkedKeys,
                    setTreeRef: setTreeRef, expandTreeAll: expandTreeAll, toggleTreeAll: toggleTreeAll,
                    importVisible: importVisible, importFile: importFile, importFiles: importFiles,
                    importUpdateSupport: importUpdateSupport, importing: importing, importTemplateUrl: importTemplateUrl,
                    onImportFile: onImportFile, doImport: doImport, doExport: doExport,
                    modalVisible: modalVisible, modalTitle: modalTitle, modalComp: modalComp,
                    modalPayload: modalPayload, modalWidth: modalWidth, openModal: openModal, onModalDone: onModalDone,
                    visibleToolbar: visibleToolbar, visibleRowActions: visibleRowActions, actionWidth: actionWidth,
                    t: t, hasPerm: hasPerm, optionsOf: optionsOf, load: load, resetQuery: resetQuery,
                    onSelect: onSelect, save: save, runToolbar: runToolbar, runRowAction: runRowAction, openForm: openForm,
                    toggleAllRows: toggleAllRows
                };
            }
        };
    }

    /** 自定义页面组件（自由模板 + setup）；服务端注入的 props 统一合并后传给 setup */
    function createPage(definition) {
        var origSetup = definition.setup;
        return Object.assign({}, definition, {
            setup: function (props, vctx) {
                var P = Object.assign({}, (global.Foundry && global.Foundry.currentProps) || {},
                        (vctx && vctx.attrs) || {}, props || {});
                var utils = { t: t, hasPerm: hasPerm, api: api, ctx: ctx, qs: qs, pathId: pathId,
                        notifySuccess: notifySuccess, ElementPlus: global.ElementPlus };
                var custom = origSetup ? origSetup.call(this, P, vctx) : {};
                return Object.assign(utils, custom || {});
            }
        });
    }

    var ZH_LOCALE = {
        name: 'zh-cn',
        el: {
            colorpicker: { confirm: '确定', clear: '清空' },
            datepicker: {
                now: '此刻', today: '今天', cancel: '取消', clear: '清空', confirm: '确定',
                selectDate: '选择日期', selectTime: '选择时间', startDate: '开始日期', startTime: '开始时间',
                endDate: '结束日期', endTime: '结束时间', prevYear: '前一年', nextYear: '后一年',
                prevMonth: '上个月', nextMonth: '下个月', year: '年', month: '月', date: '日',
                weeks: { sun: '日', mon: '一', tue: '二', wed: '三', thu: '四', fri: '五', sat: '六' },
                months: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
            },
            messagebox: { title: '提示', confirm: '确定', cancel: '取消' },
            select: { placeholder: '请选择', loading: '加载中', noMatch: '无数据', noData: '暂无数据' },
            transfer: { noData: '暂无数据', noMatch: '无匹配数据' },
            pagination: { goto: '前往', pagesize: '条/页', total: '共 {total} 条', pageClassifier: '页' },
            table: { emptyText: '暂无数据', confirmFilter: '筛选', resetFilter: '重置', clearFilter: '全部', sumText: '合计' },
            tree: { emptyText: '暂无数据' },
            upload: { deleteTip: '按 Delete 键可删除', delete: '删除', preview: '查看图片', continue: '继续上传' }
        }
    };

    function mount(pageName, props) {
        var pages = global.Foundry && global.Foundry.pages ? global.Foundry.pages : {};
        var comp = pages[pageName];
        var el = document.getElementById('app');
        if (!el) return null;
        if (!comp) {
            el.innerHTML = '<div style="padding:40px;text-align:center;color:#909399">页面未配置：' + pageName + '</div>';
            return null;
        }
        global.Foundry.currentProps = props || {};
        var hasEP = !!global.ElementPlus;
        var root = {
            name: 'FoundryRoot',
            // 轻量登录页不加载 Element Plus，跳过 ElConfigProvider
            template: hasEP
                ? '<el-config-provider :locale="locale"><component :is="comp" v-bind="passProps"></component></el-config-provider>'
                : '<component :is="comp" v-bind="passProps"></component>',
            setup: function () {
                return { comp: comp, passProps: props || {}, locale: lang === 'en' ? undefined : ZH_LOCALE };
            }
        };
        var app = global.Vue.createApp(root);
        if (hasEP) app.use(global.ElementPlus);
        app.config.globalProperties.t = t;
        app.config.globalProperties.hasPerm = hasPerm;
        app.config.globalProperties.api = api;
        var comps = (global.Foundry && global.Foundry.components) || {};
        Object.keys(comps).forEach(function (name) { app.component(name, comps[name]); });
        app.mount('#app');
        return app;
    }

    global.Foundry = {
        ctx: ctx, lang: lang, t: t, hasPerm: hasPerm, api: api, csrfToken: csrfToken,
        serialize: serialize, qs: qs, pathId: pathId, notifySuccess: notifySuccess, notifyError: notifyError,
        createCrud: createCrud, createPage: createPage, mount: mount,
        pages: {}, components: {}, modals: {}
    };
})(window);
