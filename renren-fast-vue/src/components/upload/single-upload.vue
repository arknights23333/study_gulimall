<template>
  <div class="single-upload-wrapper">
    <el-upload
      class="single-upload"
      action=""
      :http-request="handleUpload"
      :show-file-list="false"
      :before-upload="beforeUpload"
      :accept="accept"
      :disabled="disabled"
      :limit="1">
      <img v-if="value" :src="value" class="upload-preview">
      <i v-else class="el-icon-plus upload-trigger"></i>
    </el-upload>
    <div v-if="value" class="upload-actions">
      <span class="upload-tip">点击图片可重新上传</span>
      <el-button type="danger" size="mini" icon="el-icon-delete" @click="handleRemove">删除</el-button>
    </div>
  </div>
</template>

<script>
  import http from '@/utils/httpRequest'
  import axios from 'axios'
  export default {
    name: 'single-upload',
    props: {
      value: {
        type: String,
        default: ''
      },
      // 允许的文件类型，如 'image/*' '.pdf,.doc'
      accept: {
        type: String,
        default: 'image/*'
      },
      // 最大文件大小，单位 MB
      maxSize: {
        type: Number,
        default: 10
      },
      disabled: {
        type: Boolean,
        default: false
      }
    },
    data () {
      return {
        loading: false
      }
    },
    methods: {
      // 上传前校验
      beforeUpload (file) {
        const isLt = file.size / 1024 / 1024 < this.maxSize
        if (!isLt) {
          this.$message.error(`文件大小不能超过 ${this.maxSize}MB!`)
          return false
        }
        return true
      },
      // 核心上传逻辑：返回 Promise，让 el-upload 正确感知成功/失败
      handleUpload (option) {
        this.loading = true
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
          // 直传 OSS（不走项目 http 工具，避免带 token）
          return axios.post(policyData.host, formData)
        }).then(() => {
          const fileUrl = policyData.host + '/' + ossKey
          this.$emit('input', fileUrl)
          this.$message.success('上传成功')
        }).catch(e => {
          this.$message.error('上传失败，请重试')
          throw e
        }).finally(() => {
          this.loading = false
        })
      },
      // 生成唯一文件名：时间戳 + 随机串 + 原后缀
      buildFileName (originalName) {
        const lastDot = originalName.lastIndexOf('.')
        const suffix = lastDot > -1 ? originalName.substring(lastDot) : ''
        return Date.now() + '-' + Math.random().toString(36).substring(2, 8) + suffix
      },
      // 删除已上传文件
      handleRemove () {
        this.$emit('input', '')
      }
    }
  }
</script>

<style scoped>
  .single-upload-wrapper {
    display: inline-block;
  }
  .single-upload .el-upload {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
  }
  .single-upload .el-upload:hover {
    border-color: #409EFF;
  }
  .upload-trigger {
    font-size: 28px;
    color: #8c939d;
    width: 148px;
    height: 148px;
    line-height: 148px;
    text-align: center;
  }
  .upload-preview {
    width: 148px;
    height: 148px;
    display: block;
    object-fit: cover;
  }
  .upload-actions {
    margin-top: 8px;
  }
  .upload-tip {
    font-size: 12px;
    color: #999;
    margin-right: 8px;
  }
</style>
