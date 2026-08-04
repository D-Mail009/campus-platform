<template>
  <div class="recognition-container">
    <div v-if="route.query.returnTo" class="back-nav">
      <el-button text @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
    </div>
    <section class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">智能失物招领</h1>
        <p class="hero-subtitle">利用AI图像识别技术，快速匹配失物和招领信息</p>
      </div>
    </section>

    <div class="content-section">
      <div class="recognition-card">
        <div class="upload-section">
          <el-upload
            class="image-uploader"
            :show-file-list="false"
            :before-upload="beforeUpload"
            :http-request="handleUpload"
            accept="image/*"
          >
            <div v-if="!imageUrl" class="upload-placeholder">
              <el-icon :size="48"><Plus /></el-icon>
              <p>点击上传图片</p>
              <span class="upload-hint">支持 JPG、PNG 格式</span>
            </div>
            <img v-else :src="imageUrl" class="uploaded-image" />
          </el-upload>
        </div>

        <div class="options-section">
          <h3>识别类型</h3>
          <el-checkbox-group v-model="selectedTypes">
            <el-checkbox label="OBJECT">物品识别</el-checkbox>
            <el-checkbox label="OCR">文字识别</el-checkbox>
          </el-checkbox-group>
        </div>

        <div class="action-section">
          <el-button
            type="primary"
            size="large"
            :loading="analyzing"
            :disabled="!imageUrl"
            @click="handleAnalyze"
          >
            开始识别
          </el-button>
          <el-button
            type="success"
            size="large"
            :loading="searching"
            :disabled="!imageUrl"
            @click="handleSearchSimilar"
            style="margin-left: 12px"
          >
            相似图片搜索
          </el-button>
        </div>
      </div>

      <div v-if="recognitionResult" class="result-section">
        <h2 class="section-title">识别结果</h2>
        <div class="result-card">
          <div v-if="recognitionResult.objectResult?.items?.length > 0" class="objects-section">
            <h3>识别到的物品</h3>
            <div class="objects-list">
              <el-tag v-for="(obj, index) in recognitionResult.objectResult.items" :key="index" size="large">
                {{ obj.keyword }} ({{ obj.score.toFixed(0) }}%)
              </el-tag>
            </div>
          </div>

          <div v-if="recognitionResult.ocrResult?.words?.length > 0" class="text-section">
            <h3>识别到的文字</h3>
            <div class="text-content">{{ recognitionResult.ocrResult.words.join(' ') }}</div>
          </div>

          <div v-if="recognitionResult.suggestions" class="suggestions-section">
            <h3>建议分类</h3>
            <div class="suggestion-item">
              <span class="label">类别:</span>
              <span class="value">{{ recognitionResult.suggestions.category }}</span>
            </div>
            <div class="suggestion-item">
              <span class="label">描述:</span>
              <span class="value">{{ recognitionResult.suggestions.description }}</span>
            </div>
          </div>

          <div class="auto-fill-section">
            <el-button type="success" size="large" @click="autoFill">
              <el-icon><Edit /></el-icon>
              自动填充到发布页面
            </el-button>
          </div>
        </div>
      </div>

      <div v-if="matchResults && matchResults.length > 0" class="match-section">
        <h2 class="section-title">智能匹配结果</h2>
        <div class="match-list">
          <div v-for="match in matchResults" :key="match.postId" class="match-card">
            <div class="match-header">
              <h3>{{ match.itemName }}</h3>
              <el-tag type="success">{{ (match.matchScore * 100).toFixed(0) }}% 匹配</el-tag>
            </div>
            <p class="match-desc">{{ match.matchReasons?.join(', ') }}</p>
            <el-button type="primary" size="small" @click="$router.push(`/posts/${match.postId}`)">
              查看详情
            </el-button>
          </div>
        </div>
      </div>

      <div v-if="similarImages && similarImages.length > 0" class="similar-section">
        <h2 class="section-title">相似图片搜索结果</h2>
        <div class="similar-list">
          <div v-for="(item, index) in similarImages" :key="index" class="similar-card">
            <div class="similar-image-container">
              <img :src="getImageUrl(item.imageUrl)" class="similar-image" />
            </div>
            <div class="similar-info">
              <div class="similar-header">
                <h3>{{ item.itemName }}</h3>
              </div>
              <div class="similarity-scores">
                <div class="score-item">
                  <span class="score-label">图片相似度:</span>
                  <el-tag :type="getSimilarityTagType(item.imageSimilarity || item.similarity)" size="small">
                    {{ ((item.imageSimilarity || item.similarity) * 100).toFixed(0) }}%
                  </el-tag>
                </div>
                <div class="score-item">
                  <span class="score-label">综合匹配度:</span>
                  <el-tag :type="getSimilarityTagType(item.similarity)" size="small">
                    {{ (item.similarity * 100).toFixed(0) }}%
                  </el-tag>
                </div>
              </div>
              <el-button type="primary" size="small" @click="$router.push(`/posts/${item.itemId}`)">
                查看详情
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Plus, Edit, ArrowLeft } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { analyzeImage, findMatches } from '../api/recognition'
import { useRecognitionStore } from '../stores/recognition'
import { getImageUrl } from '../utils/format'

const router = useRouter()
const route = useRoute()
const recognitionStore = useRecognitionStore()

function goBack() {
  const returnTo = route.query.returnTo
  if (returnTo) {
    router.push(returnTo)
  } else {
    router.push('/')
  }
}

const imageUrl = ref('')
const analyzing = ref(false)
const searching = ref(false)
const selectedTypes = ref(['OBJECT', 'OCR'])
const recognitionResult = ref(null)
const matchResults = ref([])
const similarImages = ref([])
const currentPostId = ref(null)
const currentImageBase64 = ref(null)

function beforeUpload(file) {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB！')
    return false
  }
  return true
}

function handleUpload(options) {
  const reader = new FileReader()
  reader.onload = (e) => {
    imageUrl.value = e.target.result
    recognitionResult.value = null
    matchResults.value = []
  }
  reader.readAsDataURL(options.file)
  return false
}

async function handleAnalyze() {
  if (!imageUrl.value) {
    ElMessage.warning('请先上传图片')
    return
  }

  analyzing.value = true
  try {
    const base64Data = imageUrl.value.split(',')[1]
    currentImageBase64.value = base64Data
    const res = await analyzeImage({
      imageBase64: base64Data,
      types: selectedTypes.value
    })

    recognitionResult.value = res.data
    recognitionStore.setRecognitionResult(res.data, base64Data)
    ElMessage.success('识别成功')

    if (currentPostId.value) {
      await handleMatch()
    }
  } catch (err) {
    ElMessage.error('识别失败：' + (err.message || '未知错误'))
  } finally {
    analyzing.value = false
  }
}

async function handleMatch() {
  if (!currentPostId.value) return

  try {
    const res = await findMatches(currentPostId.value, 10)
    matchResults.value = res?.matches || []
  } catch (err) {
    ElMessage.error('匹配失败')
  }
}

function autoFill() {
  if (!recognitionResult.value) {
    ElMessage.warning('没有可填充的识别结果')
    return
  }

  // 检查登录状态
  const token = localStorage.getItem('token')
  if (!token) {
    ElMessage.warning('请先登录')
    router.push({
      path: '/login',
      query: {
        redirect: '/publish'
      }
    })
    return
  }

  const autoFillData = recognitionStore.getAutoFillData()
  const params = {}

  if (autoFillData.itemName) {
    params.itemName = encodeURIComponent(autoFillData.itemName)
  }
  if (autoFillData.category) {
    params.category = encodeURIComponent(autoFillData.category)
  }
  if (autoFillData.description) {
    params.description = encodeURIComponent(autoFillData.description)
  }
  if (autoFillData.color) {
    params.color = encodeURIComponent(autoFillData.color)
  }
  if (autoFillData.imageBase64) {
    params.imageBase64 = encodeURIComponent(autoFillData.imageBase64)
  }

  // 检查是否有返回路径
  const returnTo = route.query.returnTo || '/publish'
  
  router.push({
    path: returnTo,
    query: params
  })

  ElMessage.success('已跳转到发布页面，识别结果已自动填充')
}

async function handleSearchSimilar() {
  if (!imageUrl.value) {
    ElMessage.warning('请先上传图片')
    return
  }

  searching.value = true
  try {
    // 从base64创建File对象
    const base64Data = imageUrl.value.split(',')[1]
    const blob = await fetch(imageUrl.value).then(res => res.blob())
    const file = new File([blob], 'search.jpg', { type: blob.type })

    // 创建FormData并发送请求
    const formData = new FormData()
    formData.append('file', file)
    formData.append('topK', 10)

    console.log('开始发送图片搜索请求...')
    console.log('文件:', file)
    console.log('FormData:', formData)

    const res = await fetch('/api/image-search/similar', {
      method: 'POST',
      body: formData
    })

    console.log('响应状态:', res.status)
    console.log('响应状态文本:', res.statusText)

    if (!res.ok) {
      throw new Error('搜索失败，状态码: ' + res.status)
    }

    const data = await res.json()
    console.log('图片搜索结果:', data)
    similarImages.value = data.data || []
    ElMessage.success(`找到 ${similarImages.value.length} 张相似图片`)
  } catch (err) {
    console.error('搜索失败:', err)
    ElMessage.error('搜索失败：' + (err.message || '未知错误'))
  } finally {
    searching.value = false
  }
}

function getSimilarityTagType(similarity) {
  if (similarity >= 0.8) return 'danger'
  if (similarity >= 0.6) return 'warning'
  return 'success'
}
</script>

<style scoped>
.recognition-container {
  margin: 0;
  padding: 0;
}

.back-nav {
  padding: 16px 20px 0;
}

.hero-section {
  position: relative;
  padding: 30px 20px 56px;
  margin: 0 -20px 0;
  background:
    radial-gradient(circle at 14% 12%, rgba(0, 113, 227, 0.48), transparent 42%),
    radial-gradient(circle at 88% 2%, rgba(52, 199, 89, 0.32), transparent 34%),
    linear-gradient(170deg, #051422 0%, #0a344c 46%, #071f2d 100%);
  text-align: center;
  overflow: hidden;
}

.hero-content {
  position: relative;
  z-index: 1;
  max-width: 680px;
  margin: 0 auto;
}

.hero-title {
  margin: 0;
  font-size: clamp(34px, 4.4vw, 48px);
  font-weight: 700;
  color: #f5f5f7;
  letter-spacing: -0.03em;
  line-height: 1.1;
}

.hero-subtitle {
  margin: 16px auto 0;
  max-width: 560px;
  font-size: clamp(15px, 1.8vw, 18px);
  color: #c9e6ff;
  font-weight: 400;
  letter-spacing: 0.01em;
  line-height: 1.6;
}

.content-section {
  max-width: 800px;
  margin: 0 auto;
  padding: 36px 20px 40px;
}

.recognition-card {
  background: #fff;
  border-radius: 16px;
  padding: 30px;
  margin-bottom: 30px;
}

.upload-section {
  margin-bottom: 24px;
}

.image-uploader {
  width: 100%;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  border: 2px dashed #d1d1d6;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.25s cubic-bezier(0.25, 0.1, 0.25, 1);
}

.upload-placeholder:hover {
  border-color: #0071e3;
  background: rgba(0, 113, 227, 0.04);
}

.upload-placeholder p {
  margin: 12px 0 4px;
  font-size: 16px;
  font-weight: 500;
  color: #1d1d1f;
}

.upload-hint {
  font-size: 13px;
  color: #86868b;
}

.uploaded-image {
  width: 100%;
  max-height: 400px;
  object-fit: contain;
  border-radius: 12px;
}

.options-section {
  margin-bottom: 24px;
}

.options-section h3 {
  margin: 0 0 12px;
  font-size: 16px;
  font-weight: 600;
  color: #1d1d1f;
}

.action-section {
  text-align: center;
}

.section-title {
  margin: 0 0 20px;
  font-size: 20px;
  font-weight: 600;
  color: #1d1d1f;
}

.result-section,
.match-section {
  margin-bottom: 30px;
}

.result-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
}

.objects-section,
.text-section,
.suggestions-section {
  margin-bottom: 20px;
}

.objects-section:last-child,
.text-section:last-child,
.suggestions-section:last-child {
  margin-bottom: 0;
}

.objects-section h3,
.text-section h3,
.suggestions-section h3 {
  margin: 0 0 12px;
  font-size: 16px;
  font-weight: 600;
  color: #1d1d1f;
}

.objects-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.text-content {
  padding: 16px;
  background: #f5f5f7;
  border-radius: 12px;
  font-size: 15px;
  line-height: 1.6;
  color: #1d1d1f;
  white-space: pre-wrap;
}

.suggestions-section {
  background: #f5f5f7;
  border-radius: 12px;
  padding: 16px;
}

.suggestion-item {
  display: flex;
  margin-bottom: 8px;
}

.suggestion-item:last-child {
  margin-bottom: 0;
}

.suggestion-item .label {
  font-weight: 600;
  color: #1d1d1f;
  width: 60px;
}

.suggestion-item .value {
  color: #515151;
  flex: 1;
}

.auto-fill-section {
  margin-top: 20px;
  text-align: center;
}

.auto-fill-section .el-button {
  width: 100%;
  max-width: 300px;
}

.match-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.match-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  border: 1px solid rgba(0, 0, 0, 0.06);
}

.match-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.match-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #1d1d1f;
}

.match-desc {
  margin: 0 0 16px;
  font-size: 14px;
  color: #86868b;
  line-height: 1.5;
}

.similar-section {
  margin-bottom: 30px;
}

.similar-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.similar-card {
  background: #fff;
  border-radius: 16px;
  padding: 16px;
  border: 1px solid rgba(0, 0, 0, 0.06);
  transition: all 0.3s;
}

.similar-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.similar-image-container {
  width: 100%;
  height: 180px;
  margin-bottom: 12px;
  border-radius: 8px;
  overflow: hidden;
  background: #f5f5f7;
}

.similar-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.similar-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.similar-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.similar-header h3 {
  margin: 0;
  font-size: 14px;
  font-weight: 600;
  color: #1d1d1f;
  flex: 1;
  margin-right: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.similarity-scores {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin: 8px 0;
}

.score-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.score-label {
  font-size: 12px;
  color: #86868b;
  min-width: 75px;
}

@media (max-width: 768px) {
  .hero-section {
    padding: 56px 16px 48px;
    margin: -24px -16px 0;
  }

  .content-section {
    padding: 28px 16px 34px;
  }

  .recognition-card {
    padding: 20px;
  }
}
</style>