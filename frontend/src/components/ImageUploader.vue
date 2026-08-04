<template>
  <div class="image-uploader">
    <div class="image-list">
      <div v-for="(img, index) in imageList" :key="index" class="image-item">
        <img :src="img.url" :alt="'图片' + (index + 1)" class="preview-image" />
        <div class="image-overlay">
          <el-button
            type="danger"
            :icon="Delete"
            circle
            size="small"
            @click="removeImage(index)"
          />
        </div>
      </div>

      <div
        v-if="imageList.length < maxCount"
        class="upload-trigger"
        @click="triggerFileInput"
      >
        <el-icon :size="28"><Plus /></el-icon>
        <span class="upload-text">上传图片</span>
      </div>
    </div>

    <input
      ref="fileInputRef"
      type="file"
      accept=".jpg,.jpeg,.png,.gif,.webp,image/*"
      multiple
      class="hidden-input"
      @change="handleFileChange"
    />

    <div class="upload-tip">
      支持 jpg、png、gif 格式，单张不超过 {{ maxSizeMB }}MB，最多 {{ maxCount }} 张
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'

const props = defineProps({
  maxCount: {
    type: Number,
    default: 5
  },
  maxSizeMB: {
    type: Number,
    default: 5
  }
})

const emit = defineEmits(['update:files', 'image-uploaded'])

const fileInputRef = ref(null)
const imageList = ref([])

const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp']
const allowedExtensions = ['.jpg', '.jpeg', '.png', '.gif', '.webp']

function triggerFileInput() {
  fileInputRef.value?.click()
}

function validateFile(file) {
  const type = (file.type || '').toLowerCase()
  const fileName = (file.name || '').toLowerCase()
  const hasAllowedType = allowedTypes.includes(type)
  const hasAllowedExt = allowedExtensions.some(ext => fileName.endsWith(ext))

  if (!hasAllowedType && !hasAllowedExt) {
    ElMessage.warning(`文件 "${file.name}" 格式不支持，请上传图片文件`)
    return false
  }
  if (file.size > props.maxSizeMB * 1024 * 1024) {
    ElMessage.warning(`文件 "${file.name}" 超过 ${props.maxSizeMB}MB 限制`)
    return false
  }
  return true
}

function handleFileChange(event) {
  const files = Array.from(event.target.files || [])
  if (files.length === 0) return

  const remaining = props.maxCount - imageList.value.length
  if (remaining <= 0) {
    ElMessage.warning(`最多上传 ${props.maxCount} 张图片`)
    resetInput()
    return
  }

  const validFiles = files.filter(f => validateFile(f)).slice(0, remaining)

  if (files.length > remaining) {
    ElMessage.warning(`最多还能上传 ${remaining} 张图片，已自动截取`)
  }

  validFiles.forEach(file => {
    const url = URL.createObjectURL(file)
    imageList.value.push({ file, url })
  })

  if (validFiles.length > 0) {
    emit('image-uploaded', validFiles)
  }

  emitFiles()
  resetInput()
}

function removeImage(index) {
  const removed = imageList.value.splice(index, 1)
  if (removed[0]?.url) {
    URL.revokeObjectURL(removed[0].url)
  }
  emitFiles()
}

function resetInput() {
  if (fileInputRef.value) {
    fileInputRef.value.value = ''
  }
}

function emitFiles() {
  emit('update:files', imageList.value.map(img => img.file))
}

function getFiles() {
  return imageList.value.map(img => img.file)
}

function clear() {
  imageList.value.forEach(img => URL.revokeObjectURL(img.url))
  imageList.value = []
  emitFiles()
}

function setBase64Image(base64String) {
  if (!base64String) {
    return
  }

  if (imageList.value.length >= props.maxCount) {
    ElMessage.warning(`最多上传 ${props.maxCount} 张图片`)
    return
  }

  let mime = 'image/jpeg'
  let data = base64String

  if (base64String.includes(',')) {
    const parts = base64String.split(',')
    const match = parts[0].match(/:(.*?);/)
    if (match) {
      mime = match[1]
    }
    data = parts[1]
  }

  const binaryString = atob(data)
  const len = binaryString.length
  const bytes = new Uint8Array(len)
  for (let i = 0; i < len; i++) {
    bytes[i] = binaryString.charCodeAt(i)
  }
  const file = new File([bytes], `recognition_${Date.now()}.jpg`, { type: mime })
  const url = `data:${mime};base64,${data}`

  imageList.value.push({ file, url })
  emitFiles()

  ElMessage.success('已自动填充识别图片')
}

defineExpose({ getFiles, clear, imageList, setBase64Image })
</script>

<style scoped>
.image-uploader {
  width: 100%;
}

.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.image-item {
  position: relative;
  width: 120px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #dcdfe6;
}

.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.2s;
}

.image-item:hover .image-overlay {
  opacity: 1;
}

.upload-trigger {
  width: 120px;
  height: 120px;
  border: 1px dashed #dcdfe6;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: #909399;
  transition: border-color 0.2s;
}

.upload-trigger:hover {
  border-color: var(--primary-500, #2F6BFF);
  color: var(--primary-500, #2F6BFF);
}

.upload-text {
  font-size: 12px;
  margin-top: 4px;
}

.hidden-input {
  display: none;
}

.upload-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}
</style>