<template>
  <div class="detail-container" v-loading="loading">
    <button class="back-btn" @click="$router.back()">
      <span class="back-arrow">‹</span> 返回
    </button>

    <template v-if="post">
      <div class="detail-card">
        <div class="detail-header">
          <el-tag :type="post.type === 'LOST' ? 'danger' : 'success'" size="default">
            {{ post.type === 'LOST' ? '失物' : '拾物' }}
          </el-tag>
          <el-tag type="info">{{ post.category }}</el-tag>
          <el-tag v-if="post.status === 'RESOLVED'" type="info">已解决</el-tag>
          <span v-if="post.reward" class="reward-badge">悬赏 ¥{{ post.reward }}</span>
        </div>

        <h1 class="detail-title">{{ post.itemName }}</h1>

        <div class="image-section">
          <div v-if="post.images && post.images.length > 0">
            <el-carousel
              v-if="post.images.length > 1"
              :autoplay="false"
              height="420px"
              indicator-position="outside"
            >
              <el-carousel-item v-for="img in post.images" :key="img.id">
                <div class="carousel-item" @click="showImageViewer = true" :data-index="post.images.indexOf(img)">
                  <img :src="getImageUrl(img.imageUrl)" :alt="post.itemName" class="carousel-image" @error="handleImageError" />
                  <div class="image-error-placeholder">
                    <div class="placeholder-icon">📷</div>
                    <div class="placeholder-text">图片加载失败</div>
                  </div>
                </div>
              </el-carousel-item>
            </el-carousel>
            <div v-else class="single-image-container" @click="showImageViewer = true">
              <img :src="getImageUrl(post.images[0].imageUrl)" :alt="post.itemName" class="single-image" @error="handleImageError" />
              <div class="image-error-placeholder">
                <div class="placeholder-icon">📷</div>
                <div class="placeholder-text">图片加载失败</div>
              </div>
            </div>
          </div>
          <div v-else class="single-image-container">
            <div class="image-error-placeholder" style="display: flex;">
              <div class="placeholder-icon">📷</div>
              <div class="placeholder-text">暂无图片</div>
            </div>
          </div>
        </div>

        <el-image-viewer
          v-if="showImageViewer"
          :url-list="imageList"
          @close="showImageViewer = false"
        />

        <div class="detail-info">
          <p class="description">{{ post.description }}</p>

          <div class="meta-grid">
            <div class="meta-row">
              <span class="meta-label">地点</span>
              <span class="meta-value">{{ post.location }}</span>
            </div>
            <div class="meta-row">
              <span class="meta-label">时间</span>
              <span class="meta-value">{{ formatTime(post.eventTime) }}</span>
            </div>
            <div class="meta-row">
              <span class="meta-label">发布时间</span>
              <span class="meta-value">{{ formatTime(post.createdAt) }}</span>
            </div>
          </div>

          <div class="map-section">
            <MapMarker 
              :latitude="post.latitude" 
              :longitude="post.longitude" 
              :location="post.location"
              :amap-key="amapKey"
            />
          </div>
        </div>

        <div class="publisher-info">
          <span class="meta-label">发布者</span>
          <span class="publisher-name">{{ post.publisherName }}</span>
          <CreditBadge :level="post.publisherCreditLevel" />
        </div>

        <div class="contact-action" v-if="post.type === 'FOUND' && !isOwner">
          <el-button type="primary" @click="openContactDialog">
            我丢失了这个物品 - 联系拾物者
          </el-button>
        </div>
      </div>

      <!-- 联系拾物者对话框 -->
      <el-dialog v-model="showContactDialog" title="联系拾物者" width="500px" destroy-on-close>
        <el-form :model="contactForm" label-position="top">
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

      <CommentSection :post-id="postId" />
    </template>

    <el-empty v-if="!loading && !post" description="信息不存在或已被删除" />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getPostDetail } from '../api/post'
import { createContact } from '../api/contact'
import { useUserStore } from '../stores/user'
import CreditBadge from '../components/CreditBadge.vue'
import CommentSection from '../components/CommentSection.vue'
import MapMarker from '../components/MapMarker.vue'
import { ElImageViewer } from 'element-plus'
import { getImageUrl } from '../utils/format'

const amapKey = 'cdcb373a25739a7684aa0805046bba64'

const route = useRoute()
const userStore = useUserStore()
const postId = route.params.id

const loading = ref(false)
const post = ref(null)
const imageLoadError = ref(false)
const showImageViewer = ref(false)
const showContactDialog = ref(false)
const contactLoading = ref(false)
const contactForm = ref({
  message: '',
  contactInfo: '',
  itemDescription: ''
})

const isOwner = computed(() => {
  return post.value && userStore.userInfo && post.value.userId === userStore.userInfo.id
})

const imageList = computed(() => {
  if (post.value?.images) {
    return post.value.images.map(img => getImageUrl(img.imageUrl))
  }
  return []
})

function formatTime(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN')
}

function handleImageError(event) {
  console.log('图片加载失败')
  imageLoadError.value = true
  if (event.target) {
    event.target.style.display = 'none'
    event.target.nextElementSibling.style.display = 'flex'
  }
}

async function fetchDetail() {
  loading.value = true
  try {
    const res = await getPostDetail(postId)
    post.value = res.data
  } catch (err) {
    post.value = null
  } finally {
    loading.value = false
  }
}

function openContactDialog() {
  contactForm.value.message = ''
  contactForm.value.contactInfo = ''
  contactForm.value.itemDescription = ''
  showContactDialog.value = true
}

async function handleContactSubmit() {
  if (!contactForm.value.message.trim()) {
    ElMessage.warning('请填写认领说明')
    return
  }
  if (!contactForm.value.contactInfo.trim()) {
    ElMessage.warning('请填写联系方式')
    return
  }

  contactLoading.value = true
  try {
    await createContact({
      postId: postId,
      message: contactForm.value.message,
      contactInfo: contactForm.value.contactInfo,
      itemDescription: contactForm.value.itemDescription
    })
    ElMessage.success('联系请求已提交，请等待拾物者处理')
    showContactDialog.value = false
  } catch (err) {
    console.error('提交联系请求失败:', err)
  } finally {
    contactLoading.value = false
  }
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped>
.detail-container {
  max-width: 720px;
  margin: 0 auto;
  padding: 24px 20px;
}

.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  margin-bottom: 24px;
  padding: 0;
  background: none;
  border: none;
  color: var(--primary-500, #0071E3);
  font-size: 15px;
  cursor: pointer;
  transition: color 0.3s;
}

.back-btn:hover {
  color: var(--primary-400, #2997FF);
}

.back-arrow {
  font-size: 22px;
  line-height: 1;
}

.detail-card {
  background: #fff;
  border-radius: var(--apple-radius, 18px);
  padding: 36px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.reward-badge {
  margin-left: auto;
  color: var(--warning, #FF9F0A);
  font-weight: 600;
  font-size: 16px;
}

.detail-title {
  margin: 0 0 24px;
  font-size: 32px;
  font-weight: 700;
  color: var(--text-title, #1D1D1F);
  letter-spacing: -0.03em;
  line-height: 1.15;
}

.image-section {
  margin-bottom: 28px;
  border-radius: var(--apple-radius-sm, 12px);
  overflow: hidden;
}

.single-image-container {
  position: relative;
  width: 100%;
  max-height: 420px;
  background: var(--bg-page, #F5F5F7);
  cursor: pointer;
  transition: transform 0.3s ease;
  border-radius: var(--apple-radius-sm, 12px);
}

.single-image-container:hover {
  transform: scale(1.02);
}

.carousel-item {
  position: relative;
  width: 100%;
  height: 100%;
  cursor: pointer;
  transition: transform 0.3s ease;
  border-radius: var(--apple-radius-sm, 12px);
}

.carousel-item:hover {
  transform: scale(1.02);
}

.carousel-image,
.single-image {
  width: 100%;
  max-height: 420px;
  object-fit: contain;
  display: block;
  margin: 0 auto;
  background: var(--bg-page, #F5F5F7);
  transition: opacity 0.3s ease;
}

.image-error-placeholder {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #34c759 0%, #00c7be 100%);
  color: white;
  border-radius: var(--apple-radius-sm, 12px);
  display: none;
}

.image-error-placeholder .placeholder-icon {
  font-size: 64px;
  margin-bottom: 12px;
}

.image-error-placeholder .placeholder-text {
  font-size: 16px;
  font-weight: 500;
  color: white;
}

.description {
  color: var(--text-body, #1D1D1F);
  font-size: 16px;
  line-height: 1.7;
  margin: 0 0 24px;
}

.meta-grid {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 24px;
}

.meta-row {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 15px;
}

.meta-label {
  color: var(--text-secondary, #6E6E73);
  font-weight: 500;
  min-width: 70px;
}

.meta-value {
  color: var(--text-body, #1D1D1F);
}

.publisher-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-top: 24px;
  border-top: 1px solid var(--border-light, #E5E5EA);
  font-size: 15px;
}

.publisher-name {
  font-weight: 600;
  color: var(--text-title, #1D1D1F);
}

.contact-action {
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid var(--border-light, #E5E5EA);
  text-align: center;
}
</style>
