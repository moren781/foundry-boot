/**
 * Foundry Vue 3 页面配置（复用现有 /manage/** 后端接口与权限码）
 */
(function (global) {
    'use strict';
    var F = global.Foundry;
    if (!F) return;

    var yesNo = [{ label: '正常', value: '0' }, { label: '停用', value: '1' }];
    var showHide = [{ label: '显示', value: '0' }, { label: '隐藏', value: '1' }];
    var menuTypes = [{ label: '目录', value: 'M' }, { label: '菜单', value: 'C' }, { label: '按钮', value: 'F' }];
    var dataScopes = [
        { label: '全部数据权限', value: '1' }, { label: '自定义数据权限', value: '2' },
        { label: '本部门数据权限', value: '3' }, { label: '本部门及以下数据权限', value: '4' },
        { label: '仅本人数据权限', value: '5' }
    ];

    function statusCol() {
        return { prop: 'status', label: '状态', width: 90, format: function (r, t) {
            return r.status === '0' ? '<span style="color:#67c23a">' + t('正常') + '</span>' : '<span style="color:#f56c6c">' + t('停用') + '</span>';
        }};
    }

    function crud(cfg) { F.pages[cfg.key] = F.createCrud(cfg); }

    var deptTree = {
        url: '/manage/system/dept/list', method: 'POST', body: { pageNum: 1, pageSize: 1000 },
        idField: 'deptId', labelField: 'deptName', parentField: 'parentId',
        rootLabel: '顶级部门', excludeSelf: true
    };

    // 用户管理
    crud({
        key: 'system/user', name: 'user', title: '用户管理', perm: 'system:user',
        pk: 'userId', listUrl: '/manage/system/user/list', createUrl: '/manage/system/user/add',
        updateUrl: '/manage/system/user/edit', deleteUrl: '/manage/system/user/remove',
        dialogWidth: '700px',
        importConfig: { title: '导入用户', templateUrl: '/manage/system/user/importTemplate', importUrl: '/manage/system/user/importData' },
        exportConfig: { url: '/manage/system/user/export' },
        search: [
            { field: 'loginName', label: '登录名称' },
            { field: 'phonenumber', label: '手机号码' },
            { field: 'status', label: '状态', type: 'select', options: yesNo }
        ],
        columns: [
            { prop: 'userId', label: '用户ID', width: 90 },
            { prop: 'loginName', label: '登录名称', width: 130 },
            { prop: 'userName', label: '用户名称', width: 130 },
            { prop: 'deptName', label: '部门', width: 150 },
            { prop: 'phonenumber', label: '手机', width: 140 },
            { prop: 'status', label: '状态', width: 90, format: function (r, t) { return t(r.status === '0' ? '正常' : '停用'); } },
            { prop: 'createTime', label: '创建时间', width: 170 }
        ],
        fields: [
            { field: 'userId', type: 'hidden' },
            { field: 'deptId', label: '所属部门', type: 'tree-select', default: 0, tree: deptTree },
            { field: 'loginName', label: '登录名称', required: true },
            { field: 'userName', label: '用户名称', required: true },
            { field: 'password', label: '密码', type: 'password', requiredOn: ['add'], placeholder: '新增用户必填，修改时留空表示不修改' },
            { field: 'phonenumber', label: '手机号码' },
            { field: 'email', label: '邮箱' },
            { field: 'sex', label: '性别', type: 'select', options: [{ label: '男', value: '0' }, { label: '女', value: '1' }, { label: '未知', value: '2' }] },
            { field: 'roleIds', label: '角色授权', type: 'multi-select', optionsUrl: '/manage/system/role/list', labelField: 'roleName', valueField: 'roleId', placeholder: '选择角色' },
            { field: 'status', label: '状态', type: 'radio', options: yesNo, default: '0' },
            { field: 'remark', label: '备注', type: 'textarea' }
        ],
        onOpenForm: async function (form, m, row, ctx) {
            if (m === 'edit' && row) {
                try {
                    var res = await ctx.api('/manage/system/user/roles/' + row.userId, { method: 'GET' });
                    form.roleIds = (Array.isArray(res) ? res : (res.rows || []))
                        .filter(function (r) { return r.flag === true; })
                        .map(function (r) { return String(r.roleId); });
                } catch (e) { form.roleIds = []; }
            } else {
                form.roleIds = [];
            }
            form.password = '';
        },
        toolbar: [
            { label: '新增', perm: 'system:user:add', action: 'add' },
            { label: '导入', perm: 'system:user:import', action: 'import', type: 'success', plain: true },
            { label: '导出', perm: 'system:user:export', action: 'export', type: 'info', plain: true },
            { label: '删除', perm: 'system:user:remove', action: 'remove', type: 'danger', plain: true },
            { label: '刷新缓存', perm: 'system:user:remove', type: 'warning', plain: true, handler: function (c) { c.api('/manage/system/user/refreshCache', { method: 'POST' }).then(c.notifySuccess); } }
        ],
        rowActions: [
            { label: '修改', perm: 'system:user:edit', action: 'edit' },
            { label: '分配角色', perm: 'system:user:edit', modal: 'userRole', type: 'warning' },
            { label: '删除', perm: 'system:user:remove', action: 'remove', type: 'danger' }
        ]
    });

    // 角色管理
    var roleMenuField = { field: 'menuIds', label: '菜单权限', type: 'tree-check', tree: {
        url: '/manage/system/menu/roleMenuTreeData', method: 'GET',
        param: 'roleId', idField: 'id', labelField: 'name', parentField: 'pId',
        labelHtml: true, checkedOf: function (x) { return !!x.checked; } } };
    crud({
        key: 'system/role', name: 'role', title: '角色管理', perm: 'system:role',
        pk: 'roleId', listUrl: '/manage/system/role/list', createUrl: '/manage/system/role/add',
        updateUrl: '/manage/system/role/edit', deleteUrl: '/manage/system/role/remove',
        dialogWidth: '720px',
        exportConfig: { url: '/manage/system/role/export' },
        search: [
            { field: 'roleName', label: '角色名称' },
            { field: 'roleKey', label: '权限字符' },
            { field: 'status', label: '状态', type: 'select', options: yesNo }
        ],
        columns: [
            { prop: 'roleId', label: '角色ID', width: 90 },
            { prop: 'roleName', label: '角色名称', width: 150 },
            { prop: 'roleKey', label: '权限字符', width: 160 },
            { prop: 'roleSort', label: '显示顺序', width: 100 },
            { prop: 'status', label: '状态', width: 90, format: function (r, t) { return t(r.status === '0' ? '正常' : '停用'); } },
            { prop: 'createTime', label: '创建时间', width: 170 }
        ],
        fields: [
            { field: 'roleId', type: 'hidden' },
            { field: 'roleName', label: '角色名称', required: true },
            { field: 'roleKey', label: '权限字符', required: true },
            { field: 'roleSort', label: '显示顺序', type: 'number', default: 0 },
            { field: 'dataScope', label: '数据范围', type: 'select', options: dataScopes, default: '1' },
            { field: 'status', label: '状态', type: 'radio', options: yesNo, default: '0' },
            roleMenuField,
            { field: 'remark', label: '备注', type: 'textarea' }
        ],
        onOpenForm: function (form, m, row) {
            roleMenuField.tree.paramValue = (m === 'edit' && row) ? row.roleId : '';
            if (m === 'add') form.menuIds = [];
        },
        beforeSave: function (form) {
            if (form.menuIds && !Array.isArray(form.menuIds)) form.menuIds = String(form.menuIds).split(',');
        },
        toolbar: [
            { label: '新增', perm: 'system:role:add', action: 'add' },
            { label: '导出', perm: 'system:role:export', action: 'export', type: 'info', plain: true },
            { label: '删除', perm: 'system:role:remove', action: 'remove', type: 'danger', plain: true }
        ],
        rowActions: [
            { label: '修改', perm: 'system:role:edit', action: 'edit' },
            { label: '数据权限', perm: 'system:role:edit', modal: 'dataScope', type: 'warning' },
            { label: '分配用户', perm: 'system:role:edit', modal: 'roleUser', type: 'info' },
            { label: '删除', perm: 'system:role:remove', action: 'remove', type: 'danger' }
        ]
    });

    // 部门管理（无限级树形表格）
    F.pages['system/dept'] = F.createTreeCrud({
        key: 'system/dept', name: 'dept', title: '部门管理', perm: 'system:dept',
        pk: 'deptId', parentField: 'parentId', orderField: 'orderNum',
        listUrl: '/manage/system/dept/list', createUrl: '/manage/system/dept/add',
        updateUrl: '/manage/system/dept/edit', deleteUrl: '/manage/system/dept/remove',
        deleteUrlBuilder: function (ids) { return '/manage/system/dept/remove/' + ids[0]; },
        importConfig: { title: '导入部门', templateUrl: '/manage/system/dept/importTemplate', importUrl: '/manage/system/dept/importData' },
        exportConfig: { url: '/manage/system/dept/export' },
        search: [{ field: 'deptName', label: '部门名称' }, { field: 'status', label: '状态', type: 'select', options: yesNo }],
        columns: [
            { prop: 'deptName', label: '部门名称', minWidth: 220 },
            { prop: 'deptId', label: '部门ID', width: 100 },
            { prop: 'orderNum', label: '排序', width: 80 },
            { prop: 'leader', label: '负责人', width: 120 },
            { prop: 'phone', label: '联系电话', width: 140 },
            { prop: 'email', label: '邮箱', width: 180 },
            statusCol(),
            { prop: 'createTime', label: '创建时间', width: 170 }
        ],
        fields: [
            { field: 'deptId', type: 'hidden' },
            { field: 'parentId', label: '上级部门', type: 'tree-select', default: 0, tree: deptTree },
            { field: 'deptName', label: '部门名称', required: true },
            { field: 'orderNum', label: '排序', type: 'number', default: 0 },
            { field: 'leader', label: '负责人' },
            { field: 'phone', label: '联系电话' },
            { field: 'email', label: '邮箱' },
            { field: 'status', label: '状态', type: 'radio', options: yesNo, default: '0' }
        ],
        toolbar: [
            { label: '新增', perm: 'system:dept:add', action: 'add' },
            { label: '导入', perm: 'system:dept:import', action: 'import', type: 'success', plain: true },
            { label: '导出', perm: 'system:dept:export', action: 'export', type: 'info', plain: true }
        ],
        rowActions: [
            { label: '新增下级', action: 'addChild' },
            { label: '修改', perm: 'system:dept:edit', action: 'edit' },
            { label: '删除', perm: 'system:dept:remove', action: 'remove', type: 'danger' }
        ]
    });

    // 菜单管理（无限级树形表格）
    F.pages['system/menu'] = F.createTreeCrud({
        key: 'system/menu', name: 'menu', title: '菜单管理', perm: 'system:menu',
        pk: 'menuId', parentField: 'parentId', orderField: 'orderNum',
        listUrl: '/manage/system/menu/list', createUrl: '/manage/system/menu/add',
        updateUrl: '/manage/system/menu/edit', deleteUrl: '/manage/system/menu/remove',
        deleteUrlBuilder: function (ids) { return '/manage/system/menu/remove/' + ids[0]; },
        search: [{ field: 'menuName', label: '菜单名称' }, { field: 'status', label: '状态', type: 'select', options: yesNo }],
        columns: [
            { prop: 'menuName', label: '菜单名称', minWidth: 220 },
            { prop: 'menuId', label: '菜单ID', width: 100 },
            { prop: 'orderNum', label: '排序', width: 80 },
            { prop: 'menuType', label: '类型', width: 90, format: function (r, t) { return t(r.menuType === 'M' ? '目录' : (r.menuType === 'F' ? '按钮' : '菜单')); } },
            { prop: 'perms', label: '权限标识', width: 200 },
            { prop: 'url', label: '请求地址', width: 200 },
            statusCol()
        ],
        fields: [
            { field: 'menuId', type: 'hidden' },
            { field: 'parentId', label: '上级菜单', type: 'tree-select', default: 0, tree: {
                url: '/manage/system/menu/list', method: 'POST', body: { pageNum: 1, pageSize: 1000 },
                idField: 'menuId', labelField: 'menuName', parentField: 'parentId',
                rootLabel: '主类目', excludeSelf: true,
                filter: function (item) { return item.menuType !== 'F'; } } },
            { field: 'menuName', label: '菜单名称', required: true },
            { field: 'orderNum', label: '排序', type: 'number', default: 0 },
            { field: 'menuType', label: '菜单类型', type: 'radio', options: menuTypes, default: 'C' },
            { field: 'url', label: '菜单地址' },
            { field: 'perms', label: '权限标识' },
            { field: 'icon', label: '菜单图标' },
            { field: 'visible', label: '可见', type: 'radio', options: showHide, default: '0' },
            { field: 'status', label: '状态', type: 'radio', options: yesNo, default: '0' },
            { field: 'remark', label: '备注', type: 'textarea' }
        ],
        toolbar: [
            { label: '新增', perm: 'system:menu:add', action: 'add' }
        ],
        rowActions: [
            { label: '新增下级', action: 'addChild' },
            { label: '修改', perm: 'system:menu:edit', action: 'edit' },
            { label: '删除', perm: 'system:menu:remove', action: 'remove', type: 'danger' }
        ]
    });

    // 字典类型
    crud({
        key: 'system/dict/type', name: 'dictType', title: '字典类型', perm: 'system:dict',
        pk: 'dictId', listUrl: '/manage/system/dict/list', createUrl: '/manage/system/dict/add',
        updateUrl: '/manage/system/dict/edit', deleteUrl: '/manage/system/dict/remove',
        search: [{ field: 'dictName', label: '字典名称' }, { field: 'dictType', label: '字典类型' }, { field: 'status', label: '状态', type: 'select', options: yesNo }],
        columns: [
            { prop: 'dictId', label: '编号', width: 90 },
            { prop: 'dictName', label: '字典名称', width: 180 },
            { prop: 'dictType', label: '字典类型', width: 200 },
            statusCol(),
            { prop: 'createTime', label: '创建时间', width: 170 }
        ],
        fields: [
            { field: 'dictId', type: 'hidden' },
            { field: 'dictName', label: '字典名称', required: true },
            { field: 'dictType', label: '字典类型', required: true },
            { field: 'status', label: '状态', type: 'radio', options: yesNo, default: '0' },
            { field: 'remark', label: '备注', type: 'textarea' }
        ],
        toolbar: [
            { label: '新增', perm: 'system:dict:add', action: 'add' },
            { label: '删除', perm: 'system:dict:remove', action: 'remove', type: 'danger', plain: true },
            { label: '刷新缓存', perm: 'system:dict:remove', type: 'warning', plain: true, handler: function (c) { c.api('/manage/system/dict/refreshCache', { method: 'POST' }).then(c.notifySuccess); } }
        ],
        rowActions: [
            { label: '修改', perm: 'system:dict:edit', action: 'edit' },
            { label: '删除', perm: 'system:dict:remove', action: 'remove', type: 'danger' },
            { label: '字典数据', perm: 'system:dict:list', type: 'warning', handler: function (r) { global.location.href = '/manage/system/dict/data?dictType=' + encodeURIComponent(r.dictType); } }
        ]
    });

    // 字典数据
    crud({
        key: 'system/dict/data', name: 'dictData', title: '字典数据', perm: 'system:dict',
        pk: 'dictCode', listUrl: '/manage/system/dict/data/list', createUrl: '/manage/system/dict/data/add',
        updateUrl: '/manage/system/dict/data/edit', deleteUrl: '/manage/system/dict/data/remove',
        defaultQuery: function () { return { dictType: F.qs('dictType') }; },
        search: [{ field: 'dictLabel', label: '字典标签' }, { field: 'dictValue', label: '字典键值' }, { field: 'status', label: '状态', type: 'select', options: yesNo }],
        columns: [
            { prop: 'dictCode', label: '编号', width: 90 },
            { prop: 'dictLabel', label: '字典标签', width: 160 },
            { prop: 'dictValue', label: '字典键值', width: 130 },
            { prop: 'dictSort', label: '排序', width: 80 },
            { prop: 'dictType', label: '字典类型', width: 180 },
            statusCol()
        ],
        fields: [
            { field: 'dictCode', type: 'hidden' },
            { field: 'dictType', label: '字典类型', required: true },
            { field: 'dictLabel', label: '字典标签', required: true },
            { field: 'dictValue', label: '字典键值', required: true },
            { field: 'dictSort', label: '排序', type: 'number', default: 0 },
            { field: 'listClass', label: '回显样式', default: 'default' },
            { field: 'status', label: '状态', type: 'radio', options: yesNo, default: '0' },
            { field: 'remark', label: '备注', type: 'textarea' }
        ],
        onOpenForm: function (form) { if (!form.dictType) form.dictType = F.qs('dictType'); },
        toolbar: [
            { label: '新增', perm: 'system:dict:add', action: 'add' },
            { label: '删除', perm: 'system:dict:remove', action: 'remove', type: 'danger', plain: true }
        ],
        rowActions: [
            { label: '修改', perm: 'system:dict:edit', action: 'edit' },
            { label: '删除', perm: 'system:dict:remove', action: 'remove', type: 'danger' }
        ]
    });

    // 参数设置
    crud({
        key: 'system/config', name: 'config', title: '参数设置', perm: 'system:config',
        pk: 'configId', listUrl: '/manage/system/config/list', createUrl: '/manage/system/config/add',
        updateUrl: '/manage/system/config/edit', deleteUrl: '/manage/system/config/remove',
        search: [{ field: 'configName', label: '参数名称' }, { field: 'configKey', label: '参数键名' }],
        columns: [
            { prop: 'configId', label: '编号', width: 90 },
            { prop: 'configName', label: '参数名称', width: 180 },
            { prop: 'configKey', label: '参数键名', width: 220 },
            { prop: 'configValue', label: '参数键值', width: 240 },
            { prop: 'configType', label: '系统内置', width: 100 },
            { prop: 'createTime', label: '创建时间', width: 170 }
        ],
        fields: [
            { field: 'configId', type: 'hidden' },
            { field: 'configName', label: '参数名称', required: true },
            { field: 'configKey', label: '参数键名', required: true },
            { field: 'configValue', label: '参数键值', required: true },
            { field: 'configType', label: '系统内置', type: 'radio', options: [{ label: '是', value: 'Y' }, { label: '否', value: 'N' }], default: 'N' },
            { field: 'remark', label: '备注', type: 'textarea' }
        ],
        toolbar: [
            { label: '新增', perm: 'system:config:add', action: 'add' },
            { label: '删除', perm: 'system:config:remove', action: 'remove', type: 'danger', plain: true },
            { label: '刷新缓存', perm: 'system:config:remove', type: 'warning', plain: true, handler: function (c) { c.api('/manage/system/config/refreshCache', { method: 'POST' }).then(c.notifySuccess); } }
        ],
        rowActions: [
            { label: '修改', perm: 'system:config:edit', action: 'edit' },
            { label: '删除', perm: 'system:config:remove', action: 'remove', type: 'danger' }
        ]
    });

    // 通知公告
    crud({
        key: 'system/notice', name: 'notice', title: '通知公告', perm: 'system:notice',
        pk: 'noticeId', listUrl: '/manage/system/notice/list', createUrl: '/manage/system/notice/add',
        updateUrl: '/manage/system/notice/edit', deleteUrl: '/manage/system/notice/remove',
        search: [{ field: 'noticeTitle', label: '公告标题' }, { field: 'noticeType', label: '公告类型', type: 'select', options: [{ label: '通知', value: '1' }, { label: '公告', value: '2' }] }],
        columns: [
            { prop: 'noticeId', label: '编号', width: 90 },
            { prop: 'noticeTitle', label: '公告标题', width: 240 },
            { prop: 'noticeType', label: '公告类型', width: 100, format: function (r, t) { return t(r.noticeType === '1' ? '通知' : '公告'); } },
            { prop: 'createBy', label: '创建者', width: 120 },
            { prop: 'createTime', label: '创建时间', width: 170 }
        ],
        fields: [
            { field: 'noticeId', type: 'hidden' },
            { field: 'noticeTitle', label: '公告标题', required: true },
            { field: 'noticeType', label: '公告类型', type: 'radio', options: [{ label: '通知', value: '1' }, { label: '公告', value: '2' }], default: '1' },
            { field: 'status', label: '状态', type: 'radio', options: yesNo, default: '0' },
            { field: 'content', label: '内容', type: 'textarea' }
        ],
        toolbar: [
            { label: '新增', perm: 'system:notice:add', action: 'add' },
            { label: '删除', perm: 'system:notice:remove', action: 'remove', type: 'danger', plain: true }
        ],
        rowActions: [
            { label: '修改', perm: 'system:notice:edit', action: 'edit' },
            { label: '删除', perm: 'system:notice:remove', action: 'remove', type: 'danger' },
            { label: '查看', perm: 'system:notice:list', action: 'view' }
        ]
    });

    // 登录日志
    crud({
        key: 'monitor/logininfor', name: 'logininfor', title: '登录日志', perm: 'monitor:logininfor',
        pk: 'infoId', listUrl: '/manage/monitor/logininfor/list', deleteUrl: '/manage/monitor/logininfor/remove',
        noCreate: true,
        search: [{ field: 'loginName', label: '登录账号' }, { field: 'ipaddr', label: '登录IP' }, { field: 'status', label: '状态', type: 'select', options: [{ label: '成功', value: '0' }, { label: '失败', value: '1' }] }],
        columns: [
            { prop: 'infoId', label: '访问编号', width: 100 },
            { prop: 'loginName', label: '登录名称', width: 130 },
            { prop: 'ipaddr', label: '登录IP', width: 140 },
            { prop: 'loginLocation', label: '登录地点', width: 140 },
            { prop: 'browser', label: '浏览器', width: 120 },
            { prop: 'os', label: '操作系统', width: 120 },
            { prop: 'status', label: '状态', width: 90, format: function (r, t) { return t(r.status === '0' ? '成功' : '失败'); } },
            { prop: 'msg', label: '操作信息', width: 200 },
            { prop: 'loginTime', label: '登录时间', width: 170 }
        ],
        fields: [],
        toolbar: [],
        rowActions: []
    });

    // 操作日志
    crud({
        key: 'monitor/operlog', name: 'operlog', title: '操作日志', perm: 'monitor:operlog',
        pk: 'operId', listUrl: '/manage/monitor/operlog/list', deleteUrl: '/manage/monitor/operlog/remove',
        noCreate: true,
        search: [{ field: 'title', label: '系统模块' }, { field: 'operName', label: '操作人员' }, { field: 'status', label: '状态', type: 'select', options: [{ label: '正常', value: '0' }, { label: '异常', value: '1' }] }],
        columns: [
            { prop: 'operId', label: '日志编号', width: 100 },
            { prop: 'title', label: '系统模块', width: 160 },
            { prop: 'businessType', label: '操作类型', width: 110, format: function (r, t) {
                var types = ['其他', '新增', '修改', '删除', '授权', '导出', '导入', '强退', '生成代码', '清空'];
                return t(types[Number(r.businessType)] || '其他');
            } },
            { prop: 'operName', label: '操作人员', width: 120 },
            { prop: 'deptName', label: '部门名称', width: 140 },
            { prop: 'operIp', label: '主机', width: 140 },
            { prop: 'status', label: '状态', width: 90, format: function (r, t) { return t(r.status === '0' ? '正常' : '异常'); } },
            { prop: 'operTime', label: '操作时间', width: 170 }
        ],
        fields: [],
        toolbar: [],
        rowActions: [
            { label: '查看', perm: 'monitor:operlog:list', modal: 'operlogDetail', type: 'primary' }
        ]
    });

    // 在线用户
    crud({
        key: 'monitor/online', name: 'online', title: '在线用户', perm: 'monitor:online',
        pk: 'sessionId', listUrl: '/manage/monitor/online/list',
        noCreate: true, selectable: true,
        search: [{ field: 'loginName', label: '登录账号' }, { field: 'ipaddr', label: '登录IP' }],
        columns: [
            { prop: 'sessionId', label: '会话编号', width: 220 },
            { prop: 'loginName', label: '登录名称', width: 130 },
            { prop: 'deptName', label: '部门名称', width: 150 },
            { prop: 'ipaddr', label: '主机', width: 140 },
            { prop: 'loginLocation', label: '登录地点', width: 140 },
            { prop: 'browser', label: '浏览器', width: 120 },
            { prop: 'os', label: '操作系统', width: 120 },
            { prop: 'loginTime', label: '登录时间', width: 170 }
        ],
        fields: [],
        toolbar: [
            { label: '批量强退', perm: 'monitor:online:forceLogout', type: 'danger', plain: true, handler: function (c) {
                var ids = c.selection.value.map(function (r) { return r.sessionId; });
                if (!ids.length) { global.ElementPlus.ElMessage.warning(F.t('请先选择会话')); return; }
                global.ElementPlus.ElMessageBox.confirm(F.t('确认强制下线所选会话？'), F.t('提示'), { type: 'warning' }).then(function () {
                    c.api('/manage/monitor/online/batchForceLogout', { method: 'POST', body: { ids: ids.join(',') } }).then(c.notifySuccess).then(c.load);
                }).catch(function () {});
            }}
        ],
        rowActions: [
            { label: '强退', perm: 'monitor:online:forceLogout', type: 'danger', handler: function (r, c) {
                c.api('/manage/monitor/online/batchForceLogout', { method: 'POST', body: { ids: r.sessionId } }).then(c.notifySuccess).then(c.load);
            }}
        ]
    });

})(window);
