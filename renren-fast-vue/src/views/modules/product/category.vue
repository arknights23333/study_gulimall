<template>
  <div class="mod-category">
    <el-tree
      :data="menus"
      :props="defaultProps"
      node-key="catId"
      default-expand-all
      :expand-on-click-node="false"
    >
      <span class="custom-tree-node" slot-scope="{ node, data }">
        <span>{{ node.label }}</span>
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
    getCategoryTree () {
      this.$http({
        url: this.$http.adornUrl('/product/category/list/tree'),
        method: 'get'
      }).then(({ data }) => {
        if (data && data.code === 0) {
          this.menus = data.data
          console.log('获取三级分类成功', data.data)
        } else {
          console.error('获取三级分类失败', data)
        }
      }).catch(err => {
        console.error('请求三级分类异常', err)
      })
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
}
</style>