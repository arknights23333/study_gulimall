<template>
  <div class="multi-upload-wrapper">
    <!-- 用原生 input 选文件，完全控制上传 -->
    <input
      type="file"
      ref="fileInput"
      :accept="accept"
      :disabled="disabled"
      multiple
      @change="handleFileChange"
      style="display: none"
    />
    <!-- 图片卡片列表：纯手动渲染，不依赖 el-upload 上传状态 -->
    <ul class="upload-card-list">
      <li
        v-for="(url, index) in value"
        :key="index"
        class="upload-card-item"
        @click="handlePreview(url)">
        <img :src="url" class="upload-card-img">
        <span class="upload-card-actions">
          <i class="el-icon-zoom-in" @click.stop="handlePreview(url)"></i>
          <i class="el-icon-delete" @click.stop="handleRemove(index)"></i>
        </span>
        <div v-if="uploadingIndex === index" class="upload-card-mask">
          <i class="el-icon-loading" style="font-size:24px;color:#fff;"></i>
        </div>
      </li>
      <li
        v-if="value.length < limit && !disabled"
        class="upload-card-trigger"
        @click="triggerUpload">
        <i v-if="!batchLoading" class="el-icon-plus"></i>
        <i v-else class="el-icon-loading"></i>
      </li>
    </ul>
    <!-- 大图预览弹窗 -->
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
      value: {
        type: Array,
        default: () => []
      },
      accept: {
        type: String,
        default: 'image/*'
      },
      maxSize: {
        type: Number,
        default: 10
      },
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
        dialogImageUrl: '',
        batchLoading: false,
        uploadingIndex: -1
      }
    },
    methods: {
      triggerUpload () {
        if (this.disabled || this.batchLoading) return
        this.$refs.fileInput.value = ''
        this.$refs.fileInput.click()
      },
      handleFileChange (e) {
        const files = Array.from(e.target.files)
        if (files.length === 0) return
        // 检查总数量
        if (this.value.length + files.length > this.limit) {
          this.$message.error(`最多只能上传 ${this.limit} 个文件!`)
          return
        }
        // 逐个校验并上传
        this.uploadBatch(files)
      },
      async uploadBatch (files) {
        this.batchLoading = true
        try {
          // 提前获取一次签名（多个文件可共用同一个 policy）
          const policyRes = await http({
            url: http.adornUrl('/thirdparty/oss/policy'),
            method: 'get',
            params: http.adornParams()
          })
          const policyData = policyRes.data.data

          for (let i = 0; i < files.length; i++) {
            const file = files[i]
            // 校验大小
            if (file.size / 1024 / 1024 > this.maxSize) {
              this.$message.warning(`${file.name} 超过 ${this.maxSize}MB，已跳过`)
              continue
            }
            this.uploadingIndex = this.value.length
            await this.uploadOne(policyData, file)
          }
          this.$message.success('上传完成')
        } catch (e) {
          console.error('上传失败:', e)
          this.$message.error('上传失败，请重试')
        } finally {
          this.batchLoading = false
          this.uploadingIndex = -1
        }
      },
      async uploadOne (policyData, file) {
        const lastDot = file.name.lastIndexOf('.')
        const suffix = lastDot > -1 ? file.name.substring(lastDot) : ''
        const fileName = Date.now() + '-' + Math.random().toString(36).substring(2, 8) + suffix
        const ossKey = policyData.dir + fileName

        const formData = new FormData()
        formData.append('key', ossKey)
        formData.append('policy', policyData.policy)
        formData.append('OSSAccessKeyId', policyData.accessid)
        formData.append('signature', policyData.signature)
        formData.append('success_action_status', '200')
        formData.append('file', file)

        await axios.post(policyData.host, formData, { responseType: 'text' })

        const fileUrl = policyData.host + '/' + ossKey
        const newArr = [...this.value, fileUrl]
        this.$emit('input', newArr)
        this.$emit('change', newArr)
      },
      handlePreview (url) {
        this.dialogImageUrl = url
        this.dialogVisible = true
      },
      handleRemove (index) {
        const newArr = [...this.value]
        newArr.splice(index, 1)
        this.$emit('input', newArr)
        this.$emit('change', newArr)
      }
    }
  }
</script>

<style scoped>
  .multi-upload-wrapper {
    display: inline-block;
  }
  .upload-card-list {
    list-style: none;
    padding: 0;
    margin: 0;
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }
  .upload-card-item {
    width: 148px;
    height: 148px;
    border: 1px solid #d9d9d9;
    border-radius: 6px;
    overflow: hidden;
    position: relative;
    cursor: pointer;
    box-sizing: border-box;
  }
  .upload-card-item:hover {
    border-color: #409EFF;
  }
  .upload-card-img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
  .upload-card-actions {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0,0,0,.5);
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: space-around;
    font-size: 20px;
    opacity: 0;
    transition: opacity .3s;
  }
  .upload-card-item:hover .upload-card-actions {
    opacity: 1;
  }
  .upload-card-mask {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0,0,0,.4);
    display: flex;
    align-items: center;
    justify-content: center;
  }
  .upload-card-trigger {
    width: 148px;
    height: 148px;
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 28px;
    color: #8c939d;
    box-sizing: border-box;
  }
  .upload-card-trigger:hover {
    border-color: #409EFF;
  }
</style>
