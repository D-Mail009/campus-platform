<template>
  <div class="publish-container">
    <!-- 智能匹配结果展示 -->
    <el-card class="match-result-card" shadow="hover" v-if="showMatchResult">
      <template #header>
        <div class="match-header">
          <h2 class="card-title">匹配结果</h2>
          <el-button @click="closeMatchResult">关闭</el-button>
        </div>
      </template>

      <p class="match-desc">我们发现了{{ matchedItems.length }}个可能匹配的物品：</p>

      <div class="match-list">
        <el-card
          v-for="item in matchedItems"
          :key="item.id"
          shadow="hover"
          class="match-item-card"
        >
          <div class="match-item-header">
            <h4 class="match-item-title">{{ item.itemName }}</h4>
            <el-tag :type="item.type === 'LOST' ? 'danger' : 'success'">
              {{ item.type === 'LOST' ? '失物' : '拾物' }}
            </el-tag>
          </div>
          <p class="match-item-desc">{{ item.description }}</p>
          <div class="match-item-meta">
            <span>📍 {{ item.location }}</span>
            <span>🕐 {{ formatTime(item.eventTime) }}</span>
          </div>
          <div class="match-item-actions" v-if="item.type === 'FOUND'">
            <el-button type="primary" size="small" @click.stop="openContactDialog(item)">
              联系拾物者
            </el-button>
            <el-button size="small" @click.stop="viewItem(item.id)">查看详情</el-button>
          </div>
          <div class="match-item-actions" v-else>
            <el-tag type="warning">失物信息</el-tag>
          </div>
        </el-card>
      </div>

      <div class="match-actions">
        <el-button type="primary" @click="closeMatchResult">返回首页</el-button>
      </div>
    </el-card>

    <!-- 联系拾物者对话框 -->
    <el-dialog v-model="showContactDialog" title="联系拾物者" width="500px" destroy-on-close>
      <el-form :model="contactForm" label-position="top">
        <el-form-item label="物品名称">
          <span>{{ currentContactItem?.itemName }}</span>
        </el-form-item>
        <el-form-item label="认领说明 *" required>
          <el-input
            v-model="contactForm.message"
            type="textarea"
            :rows="3"
            placeholder="请描述您的失物情况，证明您是失主"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="联系方式 *" required>
          <el-input
            v-model="contactForm.contactInfo"
            placeholder="手机号/微信号/QQ号等"
            maxlength="100"
          />
        </el-form-item>
        <el-form-item label="物品特征描述（可选）">
          <el-input
            v-model="contactForm.itemDescription"
            type="textarea"
            :rows="2"
            placeholder="描述物品特征，如颜色、品牌、特殊标记等，帮助拾物者确认"
            maxlength="300"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showContactDialog = false">取消</el-button>
        <el-button type="primary" :loading="contactLoading" @click="handleContactSubmit">
          提交联系请求
        </el-button>
      </template>
    </el-dialog>

    <!-- 发布表单 -->
    <el-card class="publish-card" shadow="hover" v-if="!showMatchResult">
      <template #header>
        <div class="header-container">
          <div class="title-section">
            <h2 class="card-title">发布信息</h2>
            <p class="card-subtitle">发布失物或拾物信息</p>
          </div>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        @submit.prevent="handleSubmit"
      >
        <el-form-item label="信息类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio label="LOST" value="LOST">我丢失了物品</el-radio>
            <el-radio label="FOUND" value="FOUND">我捡到了物品</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="物品类别" prop="category">
          <el-select v-model="form.category" placeholder="请选择物品类别" style="width: 100%">
            <el-option
              v-for="cat in categories"
              :key="cat"
              :label="cat"
              :value="cat"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="物品名称" prop="itemName">
          <el-input v-model="form.itemName" placeholder="请输入物品名称" maxlength="100" clearable />
        </el-form-item>

        <el-form-item label="详细描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述物品特征、丢失/拾获经过等"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="地点" prop="location">
          <MapSelector
            v-model="form.location"
            :amap-key="amapKey"
            @coords-change="onMapCoordsChange"
          />
        </el-form-item>

        <el-form-item label="颜色（可选）">
          <el-select v-model="form.color" placeholder="请选择物品颜色" style="width: 100%">
            <el-option v-for="color in colorOptions" :key="color.value" :label="color.label" :value="color.value" />
          </el-select>
        </el-form-item>

        <el-form-item label="形状（可选）">
          <el-select v-model="form.shape" placeholder="请选择物品形状" style="width: 100%">
            <el-option v-for="shape in shapeOptions" :key="shape.value" :label="shape.label" :value="shape.value" />
          </el-select>
        </el-form-item>

        <el-form-item label="尺寸（可选）">
          <div class="dimension-input">
            <el-input v-model="form.dimensionLength" placeholder="长度(cm)" style="width: 120px" />
            <span class="dimension-separator">x</span>
            <el-input v-model="form.dimensionWidth" placeholder="宽度(cm)" style="width: 120px" />
            <span class="dimension-separator">x</span>
            <el-input v-model="form.dimensionHeight" placeholder="高度(cm)" style="width: 120px" />
          </div>
          <p class="dimension-hint">格式：长 x 宽 x 高（单位：厘米）</p>
        </el-form-item>

        <el-form-item label="时间" prop="eventTime">
          <el-date-picker
            v-model="form.eventTime"
            type="datetime"
            placeholder="请选择丢失/拾获时间"
            style="width: 100%"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>

        <el-form-item v-if="form.type === 'LOST'" label="悬赏金额（可选）" prop="reward">
          <el-input-number
            v-model="form.reward"
            :min="0"
            :max="99999"
            :precision="2"
            :step="10"
            placeholder="设置悬赏金额"
            controls-position="right"
            style="width: 200px"
          />
          <span class="reward-hint">元（设置悬赏可提高找回概率）</span>
        </el-form-item>

        <el-form-item label="上传图片（可选）">
          <ImageUploader 
            ref="imageUploaderRef" 
            @update:files="handleFilesUpdate" 
            @image-uploaded="handleImageUploaded"
          />
        </el-form-item>

        <!-- 智能推荐标签 -->
        <div v-if="recommendedTags.length > 0 || loadingTags" class="tags-section">
          <div class="tags-header">
            <h4>智能推荐标签</h4>
            <span v-if="loadingTags" class="loading-text">正在识别中...</span>
          </div>
          <div class="tags-container">
            <el-tag
              v-for="tag in recommendedTags"
              :key="tag"
              class="recommend-tag"
              @click="addTag(tag)"
            >
              {{ tag }}
            </el-tag>
          </div>
          <p class="tags-hint">点击标签可自动填充到表单中</p>
        </div>

        <el-form-item>
          <el-button
            type="primary"
            :loading="submitting"
            class="submit-btn"
            @click="handleSubmit"
          >
            提交发布
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createPost, uploadImages } from '../api/post'
import { analyzeImage } from '../api/recognition'
import { createContact } from '../api/contact'
import ImageUploader from '../components/ImageUploader.vue'
import MapSelector from '../components/MapSelector.vue'

const amapKey = 'cdcb373a25739a7684aa0805046bba64'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const imageUploaderRef = ref(null)
const submitting = ref(false)
const selectedFiles = ref([])
const autoFilledFromRecognition = ref(false)
const recommendedTags = ref([])
const loadingTags = ref(false)
const matchedItems = ref([])
const showMatchResult = ref(false)
const showContactDialog = ref(false)
const currentContactItem = ref(null)
const contactForm = reactive({
  message: '',
  contactInfo: '',
  itemDescription: ''
})
const contactLoading = ref(false)

const categories = ['电子产品', '证件', '钥匙', '书籍', '衣物', '个人物品', '电器', '雨具', '工具', '体育用品', '文具', '箱包', '化妆品', '食品', '其他']

const colorOptions = [
  { label: '红色', value: '红色' },
  { label: '深红色', value: '深红' },
  { label: '粉红色', value: '粉红' },
  { label: '蓝色', value: '蓝色' },
  { label: '深蓝色', value: '深蓝' },
  { label: '浅蓝色', value: '浅蓝' },
  { label: '绿色', value: '绿色' },
  { label: '深绿色', value: '墨绿' },
  { label: '翠绿色', value: '翠绿' },
  { label: '黑色', value: '黑色' },
  { label: '白色', value: '白色' },
  { label: '米白色', value: '米白' },
  { label: '灰色', value: '灰色' },
  { label: '银色', value: '银色' },
  { label: '黄色', value: '黄色' },
  { label: '金色', value: '金色' },
  { label: '紫色', value: '紫色' },
  { label: '橙色', value: '橙色' },
  { label: '棕色', value: '棕色' },
  { label: '咖啡色', value: '咖啡色' }
]

const shapeOptions = [
  { label: '方形', value: '方形' },
  { label: '长方形', value: '长方形' },
  { label: '长条形', value: '长条形' },
  { label: '竖长方形', value: '竖长方形' },
  { label: '竖长条形', value: '竖长条形' },
  { label: '圆形', value: '圆形' },
  { label: '椭圆形', value: '椭圆形' },
  { label: '不规则', value: '不规则' }
]

const form = reactive({
  type: 'LOST',
  category: '',
  itemName: '',
  description: '',
  location: '',
  latitude: null,
  longitude: null,
  color: '',
  shape: '',
  dimensionLength: '',
  dimensionWidth: '',
  dimensionHeight: '',
  eventTime: '',
  reward: null
})

const rules = {
  type: [
    { required: true, message: '请选择信息类型', trigger: 'change' }
  ],
  category: [
    { required: true, message: '请选择物品类别', trigger: 'change' }
  ],
  itemName: [
    { required: true, message: '请输入物品名称', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入详细描述', trigger: 'blur' }
  ],
  location: [
    { required: true, message: '请输入地点', trigger: 'blur' }
  ],
  eventTime: [
    { required: true, message: '请选择时间', trigger: 'change' }
  ]
}

function onMapCoordsChange(payload) {
  if (payload == null || payload.latitude == null || payload.longitude == null) {
    form.latitude = null
    form.longitude = null
  } else {
    form.latitude = payload.latitude
    form.longitude = payload.longitude
  }
}

function handleFilesUpdate(files) {
  selectedFiles.value = files
}

async function handleImageUploaded(files) {
  if (!files || files.length === 0) return
  
  loadingTags.value = true
  try {
    // 使用 base64 上传图片
    const base64 = await fileToBase64(files[0])
    
    // 调用识别接口获取标签和图像特征
    const res = await analyzeImage({ imageBase64: base64, types: ['OBJECT', 'OCR'] })
    if (res.data) {
      // 提取标签
      if (res.data.objectResult?.items) {
        recommendedTags.value = res.data.objectResult.items.map(item => item.keyword)
      }
      
      // 自动填充颜色
      if (res.data.imageFeature?.color && !form.color) {
        form.color = res.data.imageFeature.color
      }
      
      // 自动填充形状
      if (res.data.imageFeature?.shape && !form.shape) {
        form.shape = res.data.imageFeature.shape
      }
      
      // 自动填充类别
      if (res.data.suggestions?.category && !form.category) {
        form.category = res.data.suggestions.category
      }
      
      // 自动填充物品名称
      if (res.data.objectResult?.items?.length > 0 && !form.itemName) {
        form.itemName = res.data.objectResult.items[0].keyword
      }
      
      if (recommendedTags.value.length > 0 || res.data.imageFeature) {
        ElMessage.success('已完成智能识别，已自动填充部分字段')
      }
    }
  } catch (error) {
    console.error('获取标签失败:', error)
  } finally {
    loadingTags.value = false
  }
}

function fileToBase64(file) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => resolve(reader.result)
    reader.onerror = reject
    reader.readAsDataURL(file)
  })
}

function addTag(tag) {
  if (!tag) return
  
  // 添加到物品名称
  if (!form.itemName) {
    form.itemName = tag
  } else if (!form.itemName.includes(tag)) {
    form.itemName = `${form.itemName} ${tag}`
  }
  
  // 添加到描述
  if (!form.description) {
    form.description = tag
  } else if (!form.description.includes(tag)) {
    form.description = `${form.description} ${tag}`
  }
  
  // 尝试匹配类别
  const categoryTag = categories.find(cat => tag.includes(cat) || cat.includes(tag))
  if (categoryTag && !form.category) {
    form.category = categoryTag
  }
  
  ElMessage.success(`已添加标签: ${tag}`)
}

async function handleSubmit() {
  if (submitting.value) return

  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    // 收集图片URLs
    const imageUrls = []
    
    // 如果有选中的文件，先上传图片
    if (selectedFiles.value.length > 0) {
      // 先创建一个临时post获取ID
      const postData = {
        type: form.type,
        category: form.category,
        itemName: form.itemName,
        description: form.description,
        location: form.location,
        color: form.color,
        shape: form.shape,
        dimensions: buildDimensions(),
        eventTime: form.eventTime
      }

      if (form.latitude != null && form.longitude != null) {
        postData.latitude = form.latitude
        postData.longitude = form.longitude
      }

      if (form.type === 'LOST' && form.reward && form.reward > 0) {
        postData.reward = form.reward
      }

      // 先创建post
      const initialRes = await createPost(postData)
      const postId = initialRes.data?.post?.id

      if (postId && selectedFiles.value.length > 0) {
        // 上传图片
        try {
          const imgRes = await uploadImages(postId, selectedFiles.value)
          // 收集图片URL
          if (imgRes.data && imgRes.data.length > 0) {
            for (const img of imgRes.data) {
              imageUrls.push(img.imageUrl)
            }
          }
        } catch (imgErr) {
          console.error('图片上传失败:', imgErr)
        }
      }

      // 使用首次发布的响应
      const finalRes = initialRes

      // 显示匹配结果
      if (finalRes.data && finalRes.data.matchedItems && finalRes.data.matchedItems.length > 0) {
        matchedItems.value = finalRes.data.matchedItems
        showMatchResult.value = true
        ElMessage.success(`发布成功！发现${matchedItems.value.length}个可能匹配的物品`)
      } else {
        ElMessage.success('发布成功，等待审核')
        router.push('/')
      }
    } else {
      // 没有图片，直接发布
      const postData = {
        type: form.type,
        category: form.category,
        itemName: form.itemName,
        description: form.description,
        location: form.location,
        color: form.color,
        shape: form.shape,
        dimensions: buildDimensions(),
        eventTime: form.eventTime
      }

      if (form.latitude != null && form.longitude != null) {
        postData.latitude = form.latitude
        postData.longitude = form.longitude
      }

      if (form.type === 'LOST' && form.reward && form.reward > 0) {
        postData.reward = form.reward
      }

      const res = await createPost(postData)
      ElMessage.success('发布成功，等待审核')
      router.push('/')
    }
  } catch (err) {
    console.error('发布失败:', err)
  } finally {
    submitting.value = false
  }
}

function buildDimensions() {
  const parts = []
  if (form.dimensionLength) parts.push(form.dimensionLength)
  if (form.dimensionWidth) parts.push(form.dimensionWidth)
  if (form.dimensionHeight) parts.push(form.dimensionHeight)
  return parts.length > 0 ? parts.join('x') : ''
}

function formatTime(time) {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

function viewItem(id) {
  router.push(`/posts/${id}`)
}

function closeMatchResult() {
  showMatchResult.value = false
  router.push('/')
}

function openContactDialog(item) {
  currentContactItem.value = item
  contactForm.message = ''
  contactForm.contactInfo = ''
  contactForm.itemDescription = ''
  showContactDialog.value = true
}

async function handleContactSubmit() {
  if (!contactForm.message.trim()) {
    ElMessage.warning('请填写认领说明')
    return
  }
  if (!contactForm.contactInfo.trim()) {
    ElMessage.warning('请填写联系方式')
    return
  }

  contactLoading.value = true
  try {
    await createContact({
      postId: currentContactItem.value.id,
      message: contactForm.message,
      contactInfo: contactForm.contactInfo,
      itemDescription: contactForm.itemDescription
    })
    ElMessage.success('联系请求已提交，请等待拾物者处理')
    showContactDialog.value = false
  } catch (err) {
    console.error('提交联系请求失败:', err)
  } finally {
    contactLoading.value = false
  }
}

function applyAutoFill(query) {
  if (query.itemName) {
    form.itemName = decodeURIComponent(query.itemName)
    autoFilledFromRecognition.value = true
  }
  if (query.category) {
    const decodedCategory = decodeURIComponent(query.category)
    if (categories.includes(decodedCategory)) {
      form.category = decodedCategory
    }
  }
  if (query.description) {
    form.description = decodeURIComponent(query.description)
    autoFilledFromRecognition.value = true
  }
  if (query.color) {
    const decodedColor = decodeURIComponent(query.color)
    if (form.description) {
      form.description = `${form.description} [颜色: ${decodedColor}]`
    } else {
      form.description = `[颜色: ${decodedColor}]`
      autoFilledFromRecognition.value = true
    }
  }
  if (query.imageBase64) {
    setTimeout(() => {
      if (imageUploaderRef.value && imageUploaderRef.value.setBase64Image) {
        imageUploaderRef.value.setBase64Image(decodeURIComponent(query.imageBase64))
      }
    }, 200)
  }
}

onMounted(() => {
  const { query } = route
  if (query && Object.keys(query).length > 0) {
    applyAutoFill(query)
  }
})

watch(
  () => form.type,
  (type) => {
    if (type === 'FOUND') {
      form.reward = null
    }
  }
)
</script>

<style scoped>
.publish-container {
  display: flex;
  justify-content: center;
  padding: 24px 20px;
}

.publish-card,
.match-result-card {
  width: 640px;
  border-radius: var(--apple-radius, 18px);
}

.header-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title-section {
  flex: 1;
}

.card-title {
  margin: 0;
  text-align: center;
  font-size: 24px;
  font-weight: 700;
  color: var(--text-title, #1D1D1F);
  letter-spacing: -0.02em;
}

.card-subtitle {
  margin: 8px 0 0;
  text-align: center;
  color: var(--text-secondary, #6E6E73);
  font-size: 15px;
}

.submit-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 12px !important;
}

.reward-hint {
  margin-left: 8px;
  font-size: 13px;
  color: var(--text-secondary, #6E6E73);
}

.tags-section {
  margin-bottom: 20px;
  padding: 16px;
  background: var(--surface-secondary, #f5f5f7);
  border-radius: 12px;
}

.tags-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.tags-header h4 {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary, #1D1D1F);
}

.loading-text {
  font-size: 13px;
  color: var(--text-secondary, #6E6E73);
}

.tags-container {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.recommend-tag {
  cursor: pointer;
  transition: all 0.2s;
  user-select: none;
}

.recommend-tag:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.tags-hint {
  margin: 10px 0 0;
  font-size: 12px;
  color: var(--text-secondary, #6E6E73);
}

.match-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.match-desc {
  color: var(--text-secondary, #6E6E73);
  margin-bottom: 20px;
}

.match-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 20px;
}

.match-item-card {
  cursor: pointer;
  transition: all 0.2s;
}

.match-item-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.match-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.match-item-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-title, #1D1D1F);
}

.match-item-desc {
  margin: 0 0 8px;
  color: var(--text-primary, #424245);
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.match-item-meta {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  color: var(--text-secondary, #6B7280);
  margin-bottom: 12px;
}

.match-item-actions {
  display: flex;
  gap: 8px;
  padding-top: 12px;
  border-top: 1px solid var(--border-light, #E5E5EA);
}

.match-actions {
  text-align: center;
  padding-top: 16px;
  border-top: 1px solid var(--border-light, #e5e5e7);
}
</style>
