/**
 * Foundry Vue 3 扩展页面：树形选择、角色/用户授权、数据权限、详情查看
 */
(function (global) {
    'use strict';
    var F = global.Foundry;
    if (!F) return;
    var V = global.Vue;
    var page = F.createPage;

    function toTree(list, idField, labelField, parentField) {
        idField = idField || 'id';
        labelField = labelField || 'label';
        parentField = parentField || 'parentId';
        var map = {}, roots = [];
        (list || []).forEach(function (item) {
            map[item[idField]] = Object.assign({}, item, { label: item[labelField], children: [] });
        });
        Object.keys(map).forEach(function (k) {
            var node = map[k], p = node[parentField];
            if (p && map[p]) map[p].children.push(node);
            else roots.push(node);
        });
        return roots;
    }

    // 通用树形管理页（部门树 / 菜单树 / 字典树）
    F.pages['tree/view'] = page({
        template: [
            '<div class="fd-page"><el-card shadow="never"><template #header><b>{{ t(title) }}</b></template>',
            '  <el-input v-model="filterText" :placeholder="t(\'输入关键字过滤\')" clearable style="max-width:320px;margin-bottom:12px"></el-input>',
            '  <el-tree ref="treeRef" :data="tree" :props="{ label: \'label\', children: \'children\' }" node-key="id" :filter-node-method="filterNode" default-expand-all highlight-current @node-click="selectNode"></el-tree>',
            '  <el-divider></el-divider>',
            '  <el-descriptions v-if="current" :column="2" border size="small" :title="t(\'节点信息\')">',
            '    <el-descriptions-item v-for="(v,k) in display" :key="k" :label="t(k)">{{ v }}</el-descriptions-item>',
            '  </el-descriptions>',
            '</el-card></div>'
        ].join('\n'),
        setup: function (props) {
            var ref = V.ref, computed = V.computed, watch = V.watch, onMounted = V.onMounted;
            var tree = ref([]), filterText = ref(''), current = ref(null), treeRef = ref(null);
            var cfg = (props && props.treeConfig) || {};
            var title = cfg.title || '树形结构';
            var display = computed(function () {
                if (!current.value) return {};
                var out = {};
                Object.keys(current.value).forEach(function (k) {
                    if (k !== 'children' && current.value[k] !== null && current.value[k] !== undefined && String(current.value[k]).length < 120) {
                        out[k] = current.value[k];
                    }
                });
                return out;
            });
            function filterNode(value, data) { return !value || (data.label || '').indexOf(value) !== -1; }
            function selectNode(node) { current.value = node; }
            watch(filterText, function (v) { if (treeRef.value) treeRef.value.filter(v); });
            onMounted(async function () {
                try {
                    var url = cfg.url || '/manage/system/dept/list';
                    var res = await F.api(url, { method: cfg.method || 'POST', body: cfg.body || {} });
                    var list = Array.isArray(res) ? res : (res.rows || res.data || []);
                    tree.value = toTree(list, cfg.idField || 'deptId', cfg.labelField || 'deptName', cfg.parentField || 'parentId');
                } catch (e) { tree.value = []; }
            });
            return { tree: tree, filterText: filterText, current: current, treeRef: treeRef, title: title, display: display, filterNode: filterNode, selectNode: selectNode };
        }
    });

    // 用户授权角色
    F.pages['auth/userRole'] = page({
        template: [
            '<div class="fd-page"><el-card shadow="never"><template #header><b>{{ t(\'用户授权角色\') }}</b> <span v-if="userId">（ID: {{ userId }}）</span></template>',
            '  <el-transfer v-model="selected" :data="options" :titles="[t(\'待选角色\'), t(\'已授权角色\')]" filterable :props="{ key: \'value\', label: \'label\' }"></el-transfer>',
            '  <div style="margin-top:16px"><el-button type="primary" :loading="saving" @click="save()">{{ t(\'保存授权\') }}</el-button></div>',
            '</el-card></div>'
        ].join('\n'),
        setup: function (props) {
            var ref = V.ref, onMounted = V.onMounted;
            var userId = (props && props.targetId) || (F.ctx && F.ctx.userId) || F.pathId();
            var options = ref([]), selected = ref([]), saving = ref(false);
            onMounted(async function () {
                try {
                    var res = await F.api('/manage/system/role/list', { method: 'POST', body: { pageSize: 500 } });
                    var roles = res.rows || [];
                    options.value = roles.map(function (r) { return { value: String(r.roleId), label: r.roleName }; });
                    var cur = await F.api('/manage/system/user/roles/' + userId, { method: 'GET' });
                    selected.value = (Array.isArray(cur) ? cur : (cur.rows || []))
                        .filter(function (r) { return r.flag === true; })
                        .map(function (r) { return String(r.roleId); });
                } catch (e) {}
            });
            async function save() {
                saving.value = true;
                try {
                    await F.api('/manage/system/user/authRole/insertAuthRole', { method: 'POST', body: { userId: userId, roleIds: selected.value.join(',') } });
                    F.notifySuccess();
                } catch (e) {} finally { saving.value = false; }
            }
            return { userId: userId, options: options, selected: selected, saving: saving, save: save };
        }
    });

    // 角色分配用户 / 数据权限
    F.pages['auth/roleUser'] = page({
        template: [
            '<div class="fd-page"><el-card shadow="never"><template #header><b>{{ t(\'角色分配用户\') }}</b></template>',
            '  <el-form inline><el-form-item :label="t(\'登录名称\')"><el-input v-model="query.loginName" clearable></el-input></el-form-item>',
            '    <el-form-item><el-button type="primary" @click="load()">{{ t(\'搜索\') }}</el-button></el-form-item></el-form>',
            '  <el-table :data="rows" border v-loading="loading">',
            '    <el-table-column prop="userId" :label="t(\'用户ID\')" width="100"></el-table-column>',
            '    <el-table-column prop="loginName" :label="t(\'登录名称\')"></el-table-column>',
            '    <el-table-column prop="userName" :label="t(\'用户名称\')"></el-table-column>',
            '    <el-table-column prop="deptName" :label="t(\'部门\')"></el-table-column>',
            '    <el-table-column :label="t(\'操作\')" width="120"><template #default="scope"><el-button link type="danger" @click="cancel(scope.row)">{{ t(\'取消授权\') }}</el-button></template></el-table-column>',
            '  </el-table>',
            '  <div class="fd-pagination"><el-pagination background layout="total, prev, pager, next" v-model:current-page="query.pageNum" :total="total" @current-change="load()"></el-pagination></div>',
            '</el-card></div>'
        ].join('\n'),
        setup: function (props) {
            var reactive = V.reactive, ref = V.ref, onMounted = V.onMounted;
            var roleId = (props && props.targetId) || F.pathId();
            var query = reactive({ pageNum: 1, pageSize: 10, loginName: '', roleId: roleId });
            var rows = ref([]), total = ref(0), loading = ref(false);
            async function load() {
                loading.value = true;
                try {
                    var res = await F.api('/manage/system/role/authUser/allocatedList', { method: 'POST', body: query });
                    rows.value = res.rows || []; total.value = res.total || 0;
                } catch (e) { rows.value = []; } finally { loading.value = false; }
            }
            async function cancel(row) {
                await F.api('/manage/system/role/authUser/cancel', { method: 'POST', body: { roleId: roleId, userId: row.userId } });
                F.notifySuccess(); load();
            }
            onMounted(load);
            return { roleId: roleId, query: query, rows: rows, total: total, loading: loading, load: load, cancel: cancel };
        }
    });

    F.pages['auth/dataScope'] = page({
        template: [
            '<div class="fd-page"><el-card shadow="never" style="max-width:720px"><template #header><b>{{ t(\'数据权限\') }}</b></template>',
            '  <el-form label-width="140px">',
            '    <el-form-item :label="t(\'角色名称\')"><el-input v-model="form.roleName" readonly></el-input></el-form-item>',
            '    <el-form-item :label="t(\'数据范围\')"><el-select v-model="form.dataScope"><el-option v-for="o in scopes" :key="o.value" :label="t(o.label)" :value="o.value"></el-option></el-select></el-form-item>',
            '    <el-form-item v-if="form.dataScope===\'2\'" :label="t(\'自定义部门\')">',
            '      <el-tree ref="deptTree" :data="depts" :props="{ label: \'deptName\', children: \'children\' }" node-key="deptId" show-checkbox default-expand-all></el-tree>',
            '    </el-form-item>',
            '    <el-form-item><el-button type="primary" :loading="saving" @click="save()">{{ t(\'保存\') }}</el-button></el-form-item>',
            '  </el-form></el-card></div>'
        ].join('\n'),
        setup: function (props) {
            var reactive = V.reactive, ref = V.ref, onMounted = V.onMounted;
            var roleId = (props && props.targetId) || F.pathId();
            var form = reactive({ roleId: roleId, roleName: '', dataScope: '1' });
            var scopes = [
                { label: '全部数据权限', value: '1' }, { label: '自定义数据权限', value: '2' },
                { label: '本部门数据权限', value: '3' }, { label: '本部门及以下数据权限', value: '4' }, { label: '仅本人数据权限', value: '5' }
            ];
            var depts = ref([]), deptTree = ref(null), saving = ref(false);
            onMounted(async function () {
                try {
                    var res = await F.api('/manage/system/role/list', { method: 'POST', body: { pageSize: 500 } });
                    var r = (res.rows || []).find(function (x) { return String(x.roleId) === String(roleId); });
                    if (r) { form.roleName = r.roleName; form.dataScope = r.dataScope || '1'; }
                    var d = await F.api('/manage/system/dept/list', { method: 'POST', body: { pageSize: 500 } });
                    depts.value = toTree(Array.isArray(d) ? d : (d.rows || d.data || []), 'deptId', 'deptName', 'parentId');
                } catch (e) {}
            });
            async function save() {
                saving.value = true;
                try {
                    if (form.dataScope === '2' && deptTree.value) {
                        form.deptIds = deptTree.value.getCheckedKeys(false).concat(deptTree.value.getHalfCheckedKeys()).join(',');
                    }
                    await F.api('/manage/system/role/authDataScope', { method: 'POST', body: form });
                    F.notifySuccess();
                } catch (e) {} finally { saving.value = false; }
            }
            return { form: form, scopes: scopes, depts: depts, deptTree: deptTree, saving: saving, save: save };
        }
    });

    // 管理员重置用户密码
    F.pages['auth/resetPwd'] = page({
        template: [
            '<div class="fd-page"><el-card shadow="never" style="max-width:520px"><template #header><b>{{ t(\'重置密码\') }}</b></template>',
            '  <el-form label-width="110px">',
            '    <el-form-item :label="t(\'登录名称\')"><el-input v-model="loginName" readonly></el-input></el-form-item>',
            '    <el-form-item :label="t(\'新密码\')"><el-input v-model="password" type="password" show-password></el-input></el-form-item>',
            '    <el-form-item><el-button type="primary" :loading="saving" @click="save()">{{ t(\'保存\') }}</el-button></el-form-item>',
            '  </el-form></el-card></div>'
        ].join('\n'),
        setup: function (props) {
            var ref = V.ref, onMounted = V.onMounted;
            var userId = (props && props.targetId) || F.pathId();
            var loginName = ref(''), password = ref(''), saving = ref(false);
            onMounted(async function () {
                try {
                    var res = await F.api('/manage/system/user/list', { method: 'POST', body: { userId: userId, pageNum: 1, pageSize: 10 } });
                    var u = (res.rows || [])[0];
                    loginName.value = u ? u.loginName : '';
                } catch (e) {}
            });
            async function save() {
                if (!password.value) { global.ElementPlus.ElMessage.warning(F.t('请输入新密码')); return; }
                saving.value = true;
                try {
                    await F.api('/manage/system/user/resetPwd', { method: 'POST', body: { userId: userId, loginName: loginName.value, password: password.value } });
                    F.notifySuccess();
                    password.value = '';
                } catch (e) {} finally { saving.value = false; }
            }
            return { userId: userId, loginName: loginName, password: password, saving: saving, save: save };
        }
    });

    // 通用详情查看（通知/操作日志/公告已读用户等）
    F.pages['detail/view'] = page({
        template: [
            '<div class="fd-page"><el-card shadow="never" style="max-width:820px"><template #header><b>{{ t(title) }}</b></template>',
            '  <el-descriptions :column="2" border size="small">',
            '    <el-descriptions-item v-for="(v,k) in display" :key="k" :label="t(k)">{{ v }}</el-descriptions-item>',
            '  </el-descriptions>',
            '  <div v-if="content" style="margin-top:16px"><b>{{ t(\'详细内容\') }}</b><div class="fd-content" v-html="content"></div></div>',
            '</el-card></div>'
        ].join('\n'),
        setup: function (props) {
            var ref = V.ref, onMounted = V.onMounted;
            var title = (props && props.title) || '详情';
            var url = (props && props.detailUrl) || '';
            var data = ref({}), content = ref('');
            onMounted(async function () {
                if (!url) return;
                try {
                    var res = await F.api(url, { method: 'POST', body: { pageNum: 1, pageSize: 500 } });
                    var list = Array.isArray(res) ? res : (res.rows || []);
                    var id = (props && props.targetId) || F.pathId();
                    var row = list.find(function (r) {
                        return Object.keys(r).some(function (k) { return /Id$/.test(k) && String(r[k]) === String(id); });
                    }) || list[0] || {};
                    data.value = row;
                    content.value = row.content || '';
                } catch (e) {}
            });
            var display = V.computed(function () {
                var out = {};
                Object.keys(data.value).forEach(function (k) {
                    var v = data.value[k];
                    if (k !== 'content' && v !== null && v !== undefined && typeof v !== 'object' && String(v).length < 160) out[k] = v;
                });
                return out;
            });
            return { title: title, display: display, content: content };
        }
    });
})(window);
