/**
 * Foundry Vue 3 授权弹窗组件（用户批量分配角色 / 角色批量分配用户）
 * 与后端 sys_user_role 双向同步：用户管理分配后，角色管理的已分配用户列表立即体现
 */
(function (global) {
    'use strict';
    var F = global.Foundry;
    if (!F) return;
    var V = global.Vue;
    var t = F.t;

    // 用户管理 → 批量分配角色
    var userRoleModal = {
        name: 'FdUserRoleModal',
        props: { payload: { type: Object, default: function () { return {}; } } },
        template: [
            '<div class="fd-modal-body">',
            '  <el-alert type="info" :closable="false" :title="t(\'为账号「\') + (payload.loginName || payload.userName || \'\') + t(\'」批量分配角色\')" style="margin-bottom:14px"></el-alert>',
            '  <div class="fd-modal-bar">',
            '    <el-button size="small" @click="selectAll()">{{ t(\'全选角色\') }}</el-button>',
            '    <el-button size="small" @click="clearAll()">{{ t(\'清空选择\') }}</el-button>',
            '    <span class="fd-modal-hint">{{ t(\'已选择\') }} {{ selected.length }} {{ t(\'个角色\') }}</span>',
            '  </div>',
            '  <el-checkbox-group v-model="selected" class="fd-role-grid" v-loading="loading">',
            '    <el-checkbox v-for="r in roles" :key="r.roleId" :value="String(r.roleId)" border>',
            '      {{ t(r.roleName) }} <em class="fd-role-key">{{ r.roleKey }}</em>',
            '    </el-checkbox>',
            '  </el-checkbox-group>',
            '  <div class="fd-modal-footer">',
            '    <el-button @click="$emit(\'cancel\')">{{ t(\'取消\') }}</el-button>',
            '    <el-button type="primary" :loading="saving" @click="save()">{{ t(\'保存授权\') }}</el-button>',
            '  </div>',
            '</div>'
        ].join('\n'),
        setup: function (props, ctx) {
            var ref = V.ref, onMounted = V.onMounted;
            var roles = ref([]), selected = ref([]), loading = ref(false), saving = ref(false);
            onMounted(async function () {
                loading.value = true;
                try {
                    var res = await F.api('/manage/system/role/list', { method: 'POST', body: { pageNum: 1, pageSize: 500 } });
                    roles.value = res.rows || [];
                    var cur = await F.api('/manage/system/user/roles/' + props.payload.userId, { method: 'GET' });
                    selected.value = (Array.isArray(cur) ? cur : (cur.rows || []))
                        .filter(function (r) { return r.flag === true; })
                        .map(function (r) { return String(r.roleId); });
                } catch (e) { roles.value = []; }
                finally { loading.value = false; }
            });
            function selectAll() { selected.value = roles.value.map(function (r) { return String(r.roleId); }); }
            function clearAll() { selected.value = []; }
            async function save() {
                saving.value = true;
                try {
                    await F.api('/manage/system/user/authRole/insertAuthRole', {
                        method: 'POST',
                        body: { userId: props.payload.userId, roleIds: selected.value.join(',') }
                    });
                    F.notifySuccess();
                    ctx.emit('done');
                } catch (e) { /* api 已提示 */ }
                finally { saving.value = false; }
            }
            return { t: t, roles: roles, selected: selected, loading: loading, saving: saving,
                selectAll: selectAll, clearAll: clearAll, save: save };
        }
    };

    // 角色管理 → 批量分配用户（已分配用户默认显示在右侧）
    var roleUserModal = {
        name: 'FdRoleUserModal',
        props: { payload: { type: Object, default: function () { return {}; } } },
        template: [
            '<div class="fd-modal-body">',
            '  <el-alert type="info" :closable="false" :title="t(\'为角色「\') + (payload.roleName || \'\') + t(\'」批量分配用户，右侧为已分配用户\')" style="margin-bottom:14px"></el-alert>',
            '  <el-transfer v-model="selected" :data="options" :titles="[t(\'待选用户\'), t(\'已分配用户\')]" :button-texts="[t(\'移除\'), t(\'添加\')]" :filterable="true" :filter-placeholder="t(\'搜索登录名或姓名\')" :props="{ key: \'value\', label: \'label\' }" class="fd-role-transfer"></el-transfer>',
            '  <div class="fd-modal-footer">',
            '    <el-button @click="$emit(\'cancel\')">{{ t(\'取消\') }}</el-button>',
            '    <el-button type="primary" :loading="saving" @click="save()">{{ t(\'保存授权\') }}</el-button>',
            '  </div>',
            '</div>'
        ].join('\n'),
        setup: function (props, ctx) {
            var ref = V.ref, onMounted = V.onMounted;
            var options = ref([]), selected = ref([]), original = [], loading = ref(false), saving = ref(false);
            onMounted(async function () {
                loading.value = true;
                try {
                    var roleId = props.payload.roleId;
                    var allocated = await F.api('/manage/system/role/authUser/allocatedList', {
                        method: 'POST', body: { roleId: roleId, pageNum: 1, pageSize: 1000 }
                    });
                    var unallocated = await F.api('/manage/system/role/authUser/unallocatedList', {
                        method: 'POST', body: { roleId: roleId, pageNum: 1, pageSize: 1000 }
                    });
                    var a = allocated.rows || [], u = unallocated.rows || [];
                    options.value = a.concat(u).map(function (x) {
                        return { value: String(x.userId), label: x.loginName + ' / ' + (x.userName || '') };
                    });
                    original = a.map(function (x) { return String(x.userId); });
                    selected.value = original.slice();
                } catch (e) { options.value = []; }
                finally { loading.value = false; }
            });
            async function save() {
                var added = selected.value.filter(function (id) { return original.indexOf(id) < 0; });
                var removed = original.filter(function (id) { return selected.value.indexOf(id) < 0; });
                if (!added.length && !removed.length) {
                    global.ElementPlus.ElMessage.info(t('授权未变更'));
                    ctx.emit('done');
                    return;
                }
                saving.value = true;
                try {
                    if (added.length) {
                        await F.api('/manage/system/role/authUser/selectAll', {
                            method: 'POST', body: { roleId: props.payload.roleId, userIds: added.join(',') }
                        });
                    }
                    if (removed.length) {
                        await F.api('/manage/system/role/authUser/cancelAll', {
                            method: 'POST', body: { roleId: props.payload.roleId, userIds: removed.join(',') }
                        });
                    }
                    F.notifySuccess();
                    ctx.emit('done');
                } catch (e) { /* api 已提示 */ }
                finally { saving.value = false; }
            }
            return { t: t, options: options, selected: selected, loading: loading, saving: saving, save: save };
        }
    };

    // 角色管理 → 数据权限（含自定义部门树）
    var dataScopeModal = {
        name: 'FdDataScopeModal',
        props: { payload: { type: Object, default: function () { return {}; } } },
        template: [
            '<div class="fd-modal-body">',
            '  <el-alert type="info" :closable="false" :title="t(\'设置角色「\') + (form.roleName || \'\') + t(\'」的数据可见范围\')" style="margin-bottom:14px"></el-alert>',
            '  <el-form label-width="110px">',
            '    <el-form-item :label="t(\'数据范围\')"><el-radio-group v-model="form.dataScope"><el-radio v-for="o in scopes" :key="o.value" :value="o.value">{{ t(o.label) }}</el-radio></el-radio-group></el-form-item>',
            '    <el-form-item v-if="form.dataScope===\'2\'" :label="t(\'自定义部门\')">',
            '      <div class="fd-tree-check-bar"><el-button link type="primary" size="small" @click="expandAll(true)">{{ t(\'展开全部\') }}</el-button><el-button link type="primary" size="small" @click="expandAll(false)">{{ t(\'折叠全部\') }}</el-button></div>',
            '      <el-tree ref="deptTree" :data="depts" :props="{ label: \'name\', children: \'children\' }" node-key="id" show-checkbox default-expand-all :default-checked-keys="checkedIds" class="fd-auth-tree"></el-tree>',
            '    </el-form-item>',
            '  </el-form>',
            '  <div class="fd-modal-footer">',
            '    <el-button @click="$emit(\'cancel\')">{{ t(\'取消\') }}</el-button>',
            '    <el-button type="primary" :loading="saving" @click="save()">{{ t(\'保存\') }}</el-button>',
            '  </div>',
            '</div>'
        ].join('\n'),
        setup: function (props, ctx) {
            var ref = V.ref, reactive = V.reactive, onMounted = V.onMounted;
            var roleId = props.payload.roleId;
            var form = reactive({ roleId: roleId, roleName: '', dataScope: '1', deptIds: '' });
            var depts = ref([]), checkedIds = ref([]), deptTree = ref(null), saving = ref(false);
            var scopes = [
                { label: '全部数据权限', value: '1' }, { label: '自定义数据权限', value: '2' },
                { label: '本部门数据权限', value: '3' }, { label: '本部门及以下数据权限', value: '4' },
                { label: '仅本人数据权限', value: '5' }
            ];
            onMounted(async function () {
                try {
                    var res = await F.api('/manage/system/role/list', { method: 'POST', body: { pageNum: 1, pageSize: 500 } });
                    var r = (res.rows || []).find(function (x) { return String(x.roleId) === String(roleId); });
                    if (r) { form.roleName = r.roleName; form.dataScope = r.dataScope || '1'; }
                    var list = await F.api('/manage/system/role/deptTreeData?roleId=' + encodeURIComponent(roleId), { method: 'GET' });
                    var flat = Array.isArray(list) ? list : (list.rows || []);
                    checkedIds.value = flat.filter(function (x) { return !!x.checked; }).map(function (x) { return x.id; });
                    var map = {}, roots = [];
                    flat.forEach(function (x) { map[x.id] = Object.assign({}, x, { children: [] }); });
                    flat.forEach(function (x) {
                        var node = map[x.id];
                        if (x.pId && map[x.pId]) map[x.pId].children.push(node); else roots.push(node);
                    });
                    depts.value = roots;
                } catch (e) { depts.value = []; }
            });
            function expandAll(expand) {
                var inst = deptTree.value;
                if (!inst) return;
                var nodes = inst.store?.nodesMap || {};
                Object.keys(nodes).forEach(function (k) { nodes[k].expanded = !!expand; });
            }
            async function save() {
                saving.value = true;
                try {
                    if (form.dataScope === '2' && deptTree.value) {
                        form.deptIds = deptTree.value.getCheckedKeys(false).concat(deptTree.value.getHalfCheckedKeys()).join(',');
                    } else {
                        form.deptIds = '';
                    }
                    await F.api('/manage/system/role/authDataScope', { method: 'POST', body: Object.assign({}, form) });
                    F.notifySuccess();
                    ctx.emit('done');
                } catch (e) { /* api 已提示 */ }
                finally { saving.value = false; }
            }
            return { t: t, form: form, scopes: scopes, depts: depts, checkedIds: checkedIds,
                deptTree: deptTree, saving: saving, expandAll: expandAll, save: save };
        }
    };

    // 操作日志 → 查看详情
    var BUSINESS_TYPES = ['其他', '新增', '修改', '删除', '授权', '导出', '导入', '强退', '生成代码', '清空'];
    var operlogDetailModal = {
        name: 'FdOperlogDetailModal',
        props: { payload: { type: Object, default: function () { return {}; } } },
        template: [
            '<div class="fd-modal-body">',
            '  <el-descriptions :column="2" border size="default">',
            '    <el-descriptions-item :label="t(\'日志编号\')">{{ payload.operId }}</el-descriptions-item>',
            '    <el-descriptions-item :label="t(\'系统模块\')">{{ t(payload.title) }}</el-descriptions-item>',
            '    <el-descriptions-item :label="t(\'操作类型\')">{{ businessTypeLabel(payload.businessType) }}</el-descriptions-item>',
            '    <el-descriptions-item :label="t(\'请求方式\')">{{ payload.requestMethod }}</el-descriptions-item>',
            '    <el-descriptions-item :label="t(\'请求地址\')" :span="2">{{ payload.operUrl }}</el-descriptions-item>',
            '    <el-descriptions-item :label="t(\'操作人员\')">{{ payload.operName }}</el-descriptions-item>',
            '    <el-descriptions-item :label="t(\'部门名称\')">{{ payload.deptName }}</el-descriptions-item>',
            '    <el-descriptions-item :label="t(\'主机\')">{{ payload.operIp }}</el-descriptions-item>',
            '    <el-descriptions-item :label="t(\'操作地点\')">{{ payload.operLocation }}</el-descriptions-item>',
            '    <el-descriptions-item :label="t(\'状态\')"><el-tag :type="payload.status===\'0\' ? \'success\' : \'danger\'" size="small">{{ t(payload.status===\'0\' ? \'正常\' : \'异常\') }}</el-tag></el-descriptions-item>',
            '    <el-descriptions-item :label="t(\'操作时间\')">{{ payload.operTime }}</el-descriptions-item>',
            '    <el-descriptions-item :label="t(\'耗时\')">{{ payload.costTime }} {{ t(\'毫秒\') }}</el-descriptions-item>',
            '  </el-descriptions>',
            '  <div class="fd-detail-block"><div class="fd-detail-label">{{ t(\'请求参数\') }}</div><pre class="fd-detail-pre">{{ payload.operParam || \'-\' }}</pre></div>',
            '  <div class="fd-detail-block"><div class="fd-detail-label">{{ t(\'返回结果\') }}</div><pre class="fd-detail-pre">{{ payload.jsonResult || \'-\' }}</pre></div>',
            '  <div v-if="payload.errorMsg" class="fd-detail-block"><div class="fd-detail-label">{{ t(\'错误信息\') }}</div><pre class="fd-detail-pre fd-detail-error">{{ payload.errorMsg }}</pre></div>',
            '  <div class="fd-modal-footer"><el-button type="primary" @click="$emit(\'cancel\')">{{ t(\'关闭\') }}</el-button></div>',
            '</div>'
        ].join('\n'),
        setup: function () {
            function businessTypeLabel(v) {
                var idx = Number(v);
                return t(BUSINESS_TYPES[idx] || '其他');
            }
            return { t: t, businessTypeLabel: businessTypeLabel };
        }
    };

    F.modals['userRole'] = { title: '分配角色', width: '620px', component: userRoleModal };
    F.modals['roleUser'] = { title: '分配用户', width: '760px', component: roleUserModal };
    F.modals['dataScope'] = { title: '数据权限', width: '680px', component: dataScopeModal };
    F.modals['operlogDetail'] = { title: '操作详情', width: '760px', component: operlogDetailModal };
})(window);
