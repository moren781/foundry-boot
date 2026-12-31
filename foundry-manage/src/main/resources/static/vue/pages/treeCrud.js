/**
 * Foundry Vue 3 无限级树形表格页面生成器（部门 / 菜单等）
 * 复用 Foundry.createCrud 的查询、表单、弹窗、导入导出能力，增加父子嵌套与展开/折叠全部
 */
(function (global) {
    'use strict';
    var F = global.Foundry;
    if (!F) return;

    function buildNested(list, pk, parentField, orderField) {
        var map = {}, roots = [];
        (list || []).forEach(function (item) {
            map[item[pk]] = Object.assign({}, item, { children: [] });
        });
        (list || []).forEach(function (item) {
            var node = map[item[pk]];
            var pid = item[parentField];
            if (pid && map[pid]) map[pid].children.push(node);
            else roots.push(node);
        });
        function sortNodes(nodes) {
            if (!orderField) return nodes;
            nodes.sort(function (a, b) { return (Number(a[orderField]) || 0) - (Number(b[orderField]) || 0); });
            nodes.forEach(function (n) { if (n.children && n.children.length) sortNodes(n.children); });
            return nodes;
        }
        return sortNodes(roots);
    }

    F.createTreeCrud = function (config) {
        var pk = config.pk || 'deptId';
        var parentField = config.parentField || 'parentId';
        var orderField = config.orderField || 'orderNum';
        var cfg = Object.assign({}, config, {
            noPage: true,
            rowKey: pk,
            treeProps: { children: 'children', hasChildren: 'hasChildren' },
            transformRows: function (list) { return buildNested(list, pk, parentField, orderField); }
        });
        // 展开全部 / 折叠全部
        cfg.toolbar = (cfg.toolbar || []).concat([
            { label: '展开全部', action: 'expandAll', type: 'default', plain: true, perm: config.perm + ':list' },
            { label: '折叠全部', action: 'collapseAll', type: 'default', plain: true, perm: config.perm + ':list' }
        ]);
        // 新增下级
        cfg.rowActions = (cfg.rowActions || []).map(function (a) {
            if (a.action === 'addChild') {
                return {
                    label: a.label || '新增下级',
                    perm: config.perm + ':add',
                    type: a.type || 'success',
                    handler: async function (row, ctx) {
                        await ctx.openForm('add', null);
                        // openForm 为异步：等待对话框初始化后回填上级 ID
                        setTimeout(function () {
                            ctx.form[parentField] = row[pk];
                        }, 0);
                    }
                };
            }
            return a;
        });
        return F.createCrud(cfg);
    };
})(window);
