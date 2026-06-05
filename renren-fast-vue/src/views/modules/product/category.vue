<template>
  <div class="mod-category">
    <div class="toolbar">
      <el-switch
        v-model="dragEnabled"
        active-text="拖拽模式"
        inactive-text="拖拽模式"
      />
      <el-button
        v-if="dragEnabled && hasPendingDrag"
        type="primary"
        size="small"
        icon="el-icon-upload2"
        :loading="saveAllLoading"
        @click="saveAllDrags"
        style="margin-left: 12px"
      >一键保存</el-button>
      <el-tag
        v-if="dragEnabled && hasPendingDrag"
        type="warning"
        size="small"
        style="margin-left: 8px"
      >有未保存的更改</el-tag>
      <el-button
        v-if="checkedCount > 0"
        type="danger"
        size="small"
        icon="el-icon-delete"
        :loading="batchDeleteLoading"
        @click="handleBatchDelete"
        style="margin-left: 12px"
      >批量删除 ({{ checkedCount }})</el-button>
    </div>
    <el-tree
      ref="categoryTree"
      :data="menus"
      :props="defaultProps"
      node-key="catId"
      show-checkbox
      :expand-on-click-node="false"
      highlight-current
      :draggable="dragEnabled"
      :allow-drop="allowDrop"
      @node-drop="handleDrop"
      @check="handleCheck"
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
          <!-- 所有节点都可编辑 -->
          <el-button
            type="text"
            size="mini"
            icon="el-icon-edit"
            @click.stop="edit(data)"
          >编辑</el-button>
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

    <!-- ========== 编辑弹窗 ========== -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="editForm"
        :model="editForm"
        :rules="editRules"
        label-width="100px"
      >
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="editForm.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="图标" prop="icon">
          <el-input v-model="editForm.icon" placeholder="如 el-icon-folder" />
        </el-form-item>
        <el-form-item label="计量单位" prop="productUnit">
          <el-input v-model="editForm.productUnit" placeholder="如 台、件、个" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number
            v-model="editForm.sort"
            :min="0"
            :max="9999"
            controls-position="right"
          />
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit" :loading="submitLoading">保存</el-button>
      </span>
    </el-dialog>

    <!-- ========== 批量删除确认弹窗 ========== -->
    <el-dialog
      title="批量删除确认"
      :visible.sync="batchDeleteVisible"
      width="480px"
      :close-on-click-modal="false"
    >
      <div style="margin-bottom: 10px">
        <el-alert
          title="确认逻辑删除以下分类？勾选父节点时其子节点也会一并删除。"
          type="warning"
          :closable="false"
          show-icon
        />
      </div>
      <div
        style="max-height:300px;overflow-y:auto;padding:10px;background:#f5f5f5;border-radius:4px;font-size:13px;line-height:1.8"
      >
        <div v-if="!batchDeleteExpanded">
          <div v-for="n in batchDeleteNodes.slice(0, 10)" :key="n.catId">
            [ID:{{ n.catId }}] {{ n.name }}
          </div>
          <div v-if="batchDeleteNodes.length > 10" style="color:#999;margin-top:6px">
            ... 等共 {{ batchDeleteNodes.length }} 个分类
            <el-button type="text" size="mini" @click="batchDeleteExpanded = true">展开全部</el-button>
          </div>
        </div>
        <div v-else>
          <div v-for="n in batchDeleteNodes" :key="n.catId">
            [ID:{{ n.catId }}] {{ n.name }}
          </div>
          <div style="color:#999;margin-top:6px">
            <el-button type="text" size="mini" @click="batchDeleteExpanded = false">收起</el-button>
          </div>
        </div>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="batchDeleteVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmBatchDelete" :loading="batchDeleteLoading">确定删除</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data () {
    return {
      menus: [],
      dragEnabled: false,
      hasPendingDrag: false,
      saveAllLoading: false,
      checkedCount: 0,
      batchDeleteLoading: false,
      batchDeleteVisible: false,
      batchDeleteNodes: [],
      batchDeleteExpanded: false,
      defaultProps: {
        children: 'children',
        label: 'name'
      },
      // 编辑弹窗
      dialogVisible: false,
      dialogTitle: '编辑分类',
      submitLoading: false,
      editForm: {
        catId: null,
        name: '',
        icon: '',
        productUnit: '',
        sort: 0,
        showStatus: 1
      },
      editRules: {
        name: [
          { required: true, message: '分类名称不能为空', trigger: 'blur' }
        ]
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

    // ========== 编辑分类（先回显，再修改） ==========
    edit (data) {
      this.dialogTitle = '编辑分类 - ' + data.name
      this.dialogVisible = true
      // 回显：从后端获取最新数据填充到表单
      this.$http({
        url: this.$http.adornUrl('/product/category/info/' + data.catId),
        method: 'get'
      }).then(({ data }) => {
        if (data && data.code === 0) {
          const info = data.data
          // 用 $set 逐个赋值，确保 el-switch 等组件能够响应变化
          this.editForm.catId = info.catId
          this.editForm.name = info.name || ''
          this.editForm.icon = info.icon || ''
          this.editForm.productUnit = info.productUnit || ''
          this.editForm.sort = info.sort != null ? info.sort : 0
          // 清除表单校验状态
          this.$nextTick(() => {
            if (this.$refs.editForm) {
              this.$refs.editForm.clearValidate()
            }
          })
        } else {
          this.$message.error('获取分类信息失败')
          this.dialogVisible = false
        }
      }).catch(() => {
        this.$message.error('获取分类信息异常')
        this.dialogVisible = false
      })
    },

    // ========== 提交修改 ==========
    submitEdit () {
      this.$refs.editForm.validate(valid => {
        if (!valid) return
        this.submitLoading = true
        const expandedKeys = this.saveExpandedKeys()
        this.$http({
          url: this.$http.adornUrl('/product/category/update'),
          method: 'post',
          data: this.$http.adornData({
            catId: this.editForm.catId,
            name: this.editForm.name,
            icon: this.editForm.icon,
            productUnit: this.editForm.productUnit,
            sort: this.editForm.sort
          }, false)
        }).then(({ data }) => {
          if (data && data.code === 0) {
            this.$message.success('修改成功')
            this.dialogVisible = false
            // 刷新分类树并恢复展开状态
            this.getCategoryTree().then(() => this.restoreExpandedKeys(expandedKeys))
          } else {
            this.$message.error(data.msg || '修改失败')
          }
        }).catch(() => {
          this.$message.error('修改请求异常')
        }).finally(() => {
          this.submitLoading = false
        })
      })
    },

    // ========== 拖拽规则校验 ==========
    allowDrop (draggingNode, dropNode, type) {
      // 1. 不能拖到自己身上
      if (draggingNode.data.catId === dropNode.data.catId) {
        return false
      }
      // 2. 不能拖到自己的子节点下（循环引用）
      let parent = dropNode.parent
      while (parent) {
        if (parent.data.catId === draggingNode.data.catId) {
          return false
        }
        parent = parent.parent
      }
      // 3. 计算拖拽后的新层级
      let newLevel
      if (type === 'inner') {
        newLevel = dropNode.level + 1
      } else {
        newLevel = dropNode.level // before/after 与目标同级
      }
      // 4. 层级不能超过 3
      if (newLevel > 3) return false
      // 5. 被拖节点子树最深层级也不能超过 3
      const maxChildLevel = this.getMaxChildLevel(draggingNode)
      if (newLevel + (maxChildLevel - draggingNode.level) > 3) return false
      return true
    },

    // 递归获取子树最深层级
    getMaxChildLevel (treeNode) {
      let max = treeNode.level
      if (treeNode.childNodes && treeNode.childNodes.length) {
        treeNode.childNodes.forEach(child => {
          max = Math.max(max, this.getMaxChildLevel(child))
        })
      }
      return max
    },

    // ========== 拖拽完成回调（批量模式：只更新内存数据，不请求后端）==========
    handleDrop (draggingNode, dropNode, dropType) {
      let newParentCid, newCatLevel

      if (dropType === 'inner') {
        newParentCid = dropNode.data.catId
        newCatLevel = dropNode.level + 1
      } else {
        // 虚拟根节点的 data 是顶层数组（无 catId），真实节点的 data 才是单个实体
        var pdata = dropNode.parent && dropNode.parent.data
        newParentCid = (pdata && !Array.isArray(pdata)) ? pdata.catId : 0
        newCatLevel = dropNode.level
      }

      // 同步更新被拖节点数据的 parentCid 和 catLevel（保证后续拖拽校验正确）
      draggingNode.data.parentCid = newParentCid
      draggingNode.data.catLevel = newCatLevel

      this.hasPendingDrag = true
    },

    // 从树数据中查找节点
    findNodeInTree (treeData, catId) {
      for (const item of treeData) {
        if (item.catId === catId) return item
        if (item.children && item.children.length) {
          const found = this.findNodeInTree(item.children, catId)
          if (found) return found
        }
      }
      return null
    },

    // 收集拖拽后同级节点的 sort 数据（按视觉顺序）
    // 可选参数 draggedCatId/newParentCid/newCatLevel：被拖节点需要更新 parentCid 和 catLevel 时传入
    collectSiblingSort (parentCid, draggedCatId, newParentCid, newCatLevel) {
      const siblings = parentCid === 0
        ? this.menus
        : (this.findNodeInTree(this.menus, parentCid) || {}).children || []

      console.log('collectSiblingSort parentCid=' + parentCid + ' siblings.length=' + siblings.length + ' draggedCatId=' + draggedCatId + ' newParentCid=' + newParentCid + ' newCatLevel=' + newCatLevel)

      return siblings.map((item, index) => {
        const node = { catId: item.catId, sort: index }
        if (draggedCatId !== undefined && item.catId === draggedCatId) {
          node.parentCid = newParentCid
          node.catLevel = newCatLevel
        }
        return node
      })
    },

    // 递归收集子树所有节点的层级更新（被拖节点的所有后代）
    collectSubtreeLevelUpdates (children, levelDelta) {
      const updates = []
      children.forEach(child => {
        updates.push({ catId: child.catId, catLevel: (child.catLevel || 0) + levelDelta })
        if (child.children && child.children.length) {
          updates.push(...this.collectSubtreeLevelUpdates(child.children, levelDelta))
        }
      })
      return updates
    },

    // ========== 一键保存所有拖拽变更 ==========
    saveAllDrags () {
      const expandedKeys = this.saveExpandedKeys()
      this.saveAllLoading = true

      // 从当前内存中的树数据计算所有节点的最终 parentCid / catLevel / sort
      const updateList = this.collectAllNodes(this.menus, 0, 1)

      console.log('批量保存数据', JSON.stringify(updateList, null, 2))

      this.$http({
        url: this.$http.adornUrl('/product/category/batch/update'),
        method: 'post',
        data: this.$http.adornData(updateList, false)
      }).then(({ data }) => {
        if (data && data.code === 0) {
          this.$message.success('批量保存成功')
          this.hasPendingDrag = false
        } else {
          this.$message.error(data.msg || '批量保存失败')
        }
        this.getCategoryTree().then(() => this.restoreExpandedKeys(expandedKeys))
      }).catch(() => {
        this.$message.error('批量保存请求异常')
        this.getCategoryTree().then(() => this.restoreExpandedKeys(expandedKeys))
      }).finally(() => {
        this.saveAllLoading = false
      })
    },

    // 递归收集整棵树的最终状态：parentCid / catLevel / sort
    collectAllNodes (nodes, parentCid, catLevel) {
      const result = []
      nodes.forEach((item, index) => {
        result.push({
          catId: item.catId,
          parentCid: parentCid,
          catLevel: catLevel,
          sort: index
        })
        if (item.children && item.children.length) {
          result.push(...this.collectAllNodes(item.children, item.catId, catLevel + 1))
        }
      })
      return result
    },

    // ========== 复选框变更（批量删除计数）==========
    handleCheck (node, checkedInfo) {
      this.checkedCount = checkedInfo.checkedKeys.length
    },

    // ========== 批量删除 ==========
    handleBatchDelete () {
      const tree = this.$refs.categoryTree
      if (!tree) return
      const checkedNodes = tree.getCheckedNodes()
      if (checkedNodes.length === 0) {
        this.$message.warning('请先选择要删除的节点')
        return
      }
      this.batchDeleteNodes = checkedNodes
      this.batchDeleteExpanded = false
      this.batchDeleteVisible = true
    },

    // 确认执行批量删除
    confirmBatchDelete () {
      this.batchDeleteLoading = true
      const expandedKeys = this.saveExpandedKeys()
      const checkedKeys = this.batchDeleteNodes.map(n => n.catId)
      this.$http({
        url: this.$http.adornUrl('/product/category/delete'),
        method: 'post',
        data: this.$http.adornData(checkedKeys, false)
      }).then(({ data }) => {
        if (data && data.code === 0) {
          this.$message.success(`成功逻辑删除 ${checkedKeys.length} 个分类`)
          this.checkedCount = 0
          this.batchDeleteVisible = false
          this.getCategoryTree().then(() => this.restoreExpandedKeys(expandedKeys))
        } else {
          this.$message.error(data.msg || '批量删除失败')
        }
      }).catch(() => {
        this.$message.error('批量删除请求异常')
      }).finally(() => {
        this.batchDeleteLoading = false
      })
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

.toolbar {
  margin-bottom: 12px;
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
