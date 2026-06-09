<template>
  <div class="multi-upload-wrapper">
    <el-upload
      class="multi-upload"
      action=""
      :http-request="handleUpload"
      :file-list="fileList"
      :before-upload="beforeUpload"
      :accept="accept"
      :disabled="disabled"
      :limit="limit"
      list-type="picture-card"
      multiple>
      <i class="el-icon-plus"></i>
    </el-upload>
    <el-dialog :visible.sync="dialogVisible" append-to-body>
      <img :src="dialogImageUrl" style="width: 100%;" />
    </el-dialog>
  </div>
</template>

<script>
  import http from '@/utils/httpRequest'
  import axios from 'axios'
  export default {
    name: 'multi-upload',
    props: {
      // v-model: 字符串数组，每个元素是完整的 OSS URL
      value: {
        type: Array,
        default: () => []
      },
      // 允许的文件类型
      accept: {
        type: String,
        default: 'image/*'
      },
      // 最大文件大小，单位 MB
      maxSize: {
        type: Number,
        default: 10
      },
      // 最大文件数量
      limit: {
        type: Number,
        default: 9
      },
      disabled: {
        type: Boolean,
        default: false
      }
    },
    data () {
      return {
        dialogVisible: false,
        dialogImageUrl: ''
      }
    },
    computed: {
      // 把外部的 URL 数组转成 el-upload 需要的 file-list 格式
      fileList: {
        get () {
          if (!this.value || this.value.length === 0) {
            return []
          }
          return this.value.map((url, index) => ({
            uid: index,
            name: url.substring(url.lastIndexOf('/') + 1),
            url: url,
            status: 'success'
          }))
        },
        set (val) {
          // el-upload 内部变更时同步回 value
        }
      }
    },
    methods: {
      beforeUpload (file) {
        const isLt = file.size / 1024 / 1024 < this.maxSize
        if (!isLt) {
          this.$message.error(`文件大小不能超过 ${this.maxSize}MB!`)
          return false
        }
        return true
      },
      handleUpload (option) {
        let policyData, ossKey
        return http({
          url: http.adornUrl('/thirdparty/oss/policy'),
          method: 'get',
          params: http.adornParams()
        }).then(res => {
          policyData = res.data.data
          const fileName = this.buildFileName(option.file.name)
          ossKey = policyData.dir + fileName
          const formData = new FormData()
          formData.append('key', ossKey)
          formData.append('policy', policyData.policy)
          formData.append('OSSAccessKeyId', policyData.accessid)
          formData.append('signature', policyData.signature)
          formData.append('success_action_status', '200')
          formData.append('file', option.file)
          return axios.post(policyData.host, formData)
        }).then(() => {
          const fileUrl = policyData.host + '/' + ossKey
          const newArr = [...this.value, fileUrl]
          this.$emit('input', newArr)
        }).catch(e => {
          this.$message.error('上传失败，请重试')
          throw e
        })
      },
      buildFileName (originalName) {
        const lastDot = originalName.lastIndexOf('.')
        const suffix = lastDot > -1 ? originalName.substring(lastDot) : ''
        return Date.now() + '-' + Math.random().toString(36).substring(2, 8) + suffix
      },
      // 点击预览大图
      handlePreview (file) {
        this.dialogImageUrl = file.url
        this.dialogVisible = true
      },
      // 删除某个文件
      handleRemove (file, fileList) {
        const urls = fileList.map(f => f.url).filter(Boolean)
        this.$emit('input', urls)
      }
    }
  }
</script>

<style scoped>
  .multi-upload-wrapper {
    display: inline-block;
  }
</style>
