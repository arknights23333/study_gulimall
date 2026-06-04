<template>
  <div class="mod-category">
    <el-tree
      ref="categoryTree"
      :data="menus"
      :props="defaultProps"
      node-key="catId"
      show-checkbox
      :expand-on-click-node="false"
      highlight-current
      :filter-node-method="filterNode"
    >
      <span class="custom-tree-node" slot-scope="{ node, data }">
        <span :class="['tree-label', 'level-' + node.level]">
          <i :class="levelIcon(node.level)"></i>
          {{ node.label }}
        </span>
        <span class="tree-actions">
          <!-- 只有一级、二级节点才显示追加 -->
          <el-button
            v-if="node.level <= 2"
            type="text"
            size="mini"
            icon="el-icon-plus"
            @click.stop="append(node, data)"
          >追加</el-button>
          <!-- 没有子节点才显示删除 -->
          <el-button
            v-if="!data.children || data.children.length === 0"
            type="text"
            size="mini"
            icon="el-icon-delete"
            style="color: #F56C6C"
            @click.stop="remove(node, data)"
          >删除</el-button>
        </span>
      </span>
    </el-tree>
  </div>
</template>

<script>
export default {
  data () {
    return {
      menus: [],
      defaultProps: {
        children: 'children',
        label: 'name'
      }
    }
  },

  methods: {
    // ========== 获取分类树 ==========
    getCategoryTree () {
      return this.$http({
        url: this.$http.adornUrl('/product/category/list/tree'),
        method: 'get'
      }).then(({ data }) => {
        if (data && data.code === 0) {
          this.menus = data.data
          console.log('获取三级分类成功', data.data)
        } else {
          this.$message.error(data.msg || '获取分类失败')
        }
      }).catch(err => {
        this.$message.error('请求三级分类异常')
        console.error(err)
      })
    },

    // ========== 保存当前已展开的节点 ==========
    saveExpandedKeys () {
      const tree = this.$refs.categoryTree
      if (!tree || !tree.store) return []
      const keys = []
      const walk = (list) => {
        list.forEach(item => {
          const node = tree.store.nodesMap[item.catId]
          if (node && node.expanded) keys.push(item.catId)
          if (item.children && item.children.length) {
            walk(item.children)
          }
        })
      }
      walk(this.menus)
      return keys
    },

    // ========== 恢复已展开的节点 ==========
    restoreExpandedKeys (keys) {
      this.$nextTick(() => {
        const tree = this.$refs.categoryTree
        if (!tree || !tree.store) return
        keys.forEach(key => {
          const node = tree.store.nodesMap[key]
          if (node) node.expand()
        })
      })
    },

    // ========== 追加分类 ==========
    append (node, data) {
      this.$prompt('请输入新分类名称', '追加分类', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputPattern: /\S/,
        inputErrorMessage: '名称不能为空'
      }).then(({ value }) => {
        const expandedKeys = this.saveExpandedKeys()
        this.$http({
          url: this.$http.adornUrl('/product/category/save'),
          method: 'post',
          data: this.$http.adornData({
            name: value,
            parentCid: data.catId,
            catLevel: node.level + 1,
            showStatus: 1,
            sort: 0
          }, false)
        }).then(({ data }) => {
          if (data && data.code === 0) {
            this.$message.success('追加成功')
            this.getCategoryTree().then(() => this.restoreExpandedKeys(expandedKeys))
          } else {
            this.$message.error(data.msg || '追加失败')
          }
        }).catch(() => {
          this.$message.error('追加请求异常')
        })
      }).catch(() => {})
    },

    // ========== 删除分类 ==========
    remove (node, data) {
      this.$confirm(`确定要删除【${data.name}】吗？该节点下无子分类`, '删除确认', {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }).then(() => {
        const expandedKeys = this.saveExpandedKeys()
        // TODO: 根据自己后端接口调整请求参数
        this.$http({
          url: this.$http.adornUrl('/product/category/delete'),
          method: 'post',
          data: this.$http.adornData([data.catId], false)
        }).then(({ data }) => {
          if (data && data.code === 0) {
            this.$message.success('删除成功')
            this.getCategoryTree().then(() => this.restoreExpandedKeys(expandedKeys))
          } else {
            this.$message.error(data.msg || '删除失败')
          }
        }).catch(() => {
          this.$message.error('删除请求异常')
        })
      }).catch(() => {})
    },

    // ========== 选中节点变更回调 ==========
    handleCheckChange (data, checked, indeterminate) {
      // 后续如果需要处理批量操作可在此扩展
      console.log('选中变更', this.$refs.categoryTree.getCheckedKeys())
    },

    // ========== 搜索过滤（预留） ==========
    filterNode (value, data) {
      if (!value) return true
      return data.name.indexOf(value) !== -1
    },

    // ========== 图标映射 ==========
    levelIcon (level) {
      switch (level) {
        case 1: return 'el-icon-folder-opened'
        case 2: return 'el-icon-folder'
        case 3: return 'el-icon-document'
        default: return 'el-icon-files'
      }
    }
  },

  created () {
    this.getCategoryTree()
  }
}
</script>

<style scoped>
.mod-category {
  padding: 20px;
  background: #fafafa;
  min-height: 400px;
}

/* 树整体 */
.mod-category >>> .el-tree {
  background: transparent;
}

.mod-category >>> .el-tree-node__content {
  height: 42px;
  margin: 2px 0;
  border-radius: 6px;
  transition: all 0.2s ease;
}

.mod-category >>> .el-tree-node__content:hover {
  background: #ecf5ff;
}

/* 让每个节点内容从左侧开始排列 */
.custom-tree-node {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: flex-start;
  gap: 6px;
  padding-right: 8px;
}

/* 操作按钮默认隐藏，hover 节点时显示 */
.tree-actions {
  display: none;
}

.mod-category >>> .el-tree-node__content:hover .tree-actions {
  display: inline-flex;
  gap: 4px;
}

/* 一级：蓝色系 */
.tree-label.level-1 {
  color: #409eff;
  font-size: 16px;
  font-weight: 700;
  padding: 4px 12px;
  background: #ecf5ff;
  border-radius: 4px;
  border-left: 3px solid #409eff;
}

/* 二级：绿色系 */
.tree-label.level-2 {
  color: #67c23a;
  font-size: 14px;
  font-weight: 600;
  padding: 3px 10px;
  background: #f0f9eb;
  border-radius: 4px;
  border-left: 3px solid #67c23a;
}

/* 三级：橙色系 */
.tree-label.level-3 {
  color: #e6a23c;
  font-size: 13px;
  font-weight: 500;
  padding: 2px 8px;
  background: #fdf6ec;
  border-radius: 4px;
  border-left: 3px solid #e6a23c;
}

/* 图标间距 */
.tree-label i {
  margin-right: 6px;
}
</style>
