<template>
  <div class="single-upload-wrapper">
    <!-- 用原生 input 选文件，完全自己控制上传流程 -->
    <input
      type="file"
      ref="fileInput"
      :accept="accept"
      :disabled="disabled || loading"
      @change="handleFileChange"
      style="display: none"
    />
    <!-- 手动模拟 el-upload 的触发区 -->
    <div
      class="upload-box"
      :class="{ disabled: disabled || loading }"
      v-loading="loading"
      @click="triggerUpload">
      <img v-if="value" :src="value" class="upload-preview">
      <i v-else class="el-icon-plus upload-trigger"></i>
    </div>
    <div v-if="value" class="upload-actions">
      <span class="upload-tip">点击图片可重新上传</span>
      <el-button type="danger" size="mini" icon="el-icon-delete" @click="handleRemove">删除</el-button>
    </div>
    <div v-if="value" class="upload-url">
      <span class="upload-url-label">访问地址：</span>
      <a :href="value" target="_blank" class="upload-url-link">{{ value }}</a>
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
      accept: {
        type: String,
        default: 'image/*'
      },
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
      triggerUpload () {
        if (this.disabled || this.loading) return
        this.$refs.fileInput.value = '' // 清空，让同一个文件能再次触发 change
        this.$refs.fileInput.click()
      },
      handleFileChange (e) {
        const file = e.target.files[0]
        if (!file) return
        // 校验文件大小
        if (file.size / 1024 / 1024 > this.maxSize) {
          this.$message.error(`文件大小不能超过 ${this.maxSize}MB!`)
          return
        }
        this.startUpload(file)
      },
      async startUpload (file) {
        this.loading = true
        try {
          // 1. 从后端获取 OSS 上传签名
          const policyRes = await http({
            url: http.adornUrl('/thirdparty/oss/policy'),
            method: 'get',
            params: http.adornParams()
          })
          const policyData = policyRes.data.data

          // 2. 生成文件名
          const lastDot = file.name.lastIndexOf('.')
          const suffix = lastDot > -1 ? file.name.substring(lastDot) : ''
          const fileName = Date.now() + '-' + Math.random().toString(36).substring(2, 8) + suffix
          const ossKey = policyData.dir + fileName

          // 3. 构建 FormData，直传阿里云 OSS
          const formData = new FormData()
          formData.append('key', ossKey)
          formData.append('policy', policyData.policy)
          formData.append('OSSAccessKeyId', policyData.accessid)
          formData.append('signature', policyData.signature)
          formData.append('success_action_status', '200')
          formData.append('file', file)

          // 直传 OSS，responseType: 'text' 防止 OSS 返回 XML 导致 axios 解析失败
          const ossRes = await axios.post(policyData.host, formData, { responseType: 'text' })
          console.log('OSS 返回:', ossRes.status, ossRes.data)

          // 4. 拼接完整 URL，通过 v-model 回传给父组件
          const fileUrl = policyData.host + '/' + ossKey
          console.log('即将 emit input:', fileUrl)
          this.$emit('input', fileUrl)
          this.$emit('change', fileUrl)
          console.log('emit 完成, 当前 dataForm.logo 将通过 v-model 同步')
          this.$message.success('上传成功')
        } catch (e) {
          console.error('异常对象:', e)
          console.error('response:', e.response)
          console.error('message:', e.message)
          this.$message.error('上传失败，请重试')
        } finally {
          this.loading = false
        }
      },
      handleRemove () {
        this.$emit('input', '')
        this.$emit('change', '')
      }
    }
  }
</script>

<style scoped>
  .single-upload-wrapper {
    display: inline-block;
  }
  .upload-box {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    width: 148px;
    height: 148px;
  }
  .upload-box:hover {
    border-color: #409EFF;
  }
  .upload-box.disabled {
    cursor: not-allowed;
    opacity: 0.6;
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
  .upload-url {
    margin-top: 6px;
    font-size: 12px;
  }
  .upload-url-label {
    color: #666;
  }
  .upload-url-link {
    color: #409EFF;
    word-break: break-all;
  }
</style>
