<template>
  <div class="detail-container">
    <div v-loading="loading" class="detail-content">
      <el-empty v-if="!loading && !activity" description="活动不存在" />
      <div v-else class="detail-wrapper">
        <div class="detail-header">
          <el-button :icon="ArrowLeft" text @click="$router.back()">返回</el-button>
        </div>
        
        <div class="detail-main">
          <div class="cover-section" @click="showImageViewer = true">
            <img 
              v-if="activity.images?.split(',')[0]"
              :src="getImageUrl(activity.images.split(',')[0])" 
              :alt="activity.title"
              @error="handleImageError"
              class="cover-image"
            />
            <img 
              v-else-if="activity.coverImage"
              :src="getImageUrl(activity.coverImage)" 
              :alt="activity.title"
              @error="handleImageError"
              class="cover-image"
            />
            <div v-if="!activity.images?.split(',')[0] && !activity.coverImage" class="image-placeholder">
              <div class="placeholder-icon">🏆</div>
              <div class="placeholder-text">{{ activity.category || '校园活动' }}</div>
            </div>
          </div>
          
          <div v-if="activity.images?.split(',').length > 1" class="images-gallery">
            <div 
              v-for="(img, index) in activity.images.split(',').slice(1)"
              :key="index"
              class="gallery-item"
              @click="showImageViewer = true; startIndex = index + 1"
            >
              <img :src="getImageUrl(img)" :alt="`活动图片 ${index + 2}`" @error="$event.target.style.display='none'" />
            </div>
          </div>
          
          <el-image-viewer
            v-if="showImageViewer"
            :url-list="imageList"
            :initial-index="startIndex"
            @close="showImageViewer = false"
          />
          
          <div class="info-section">
            <h1 class="activity-title">{{ activity.title }}</h1>
            <div class="activity-tags">
              <el-tag size="small">{{ activity.category }}</el-tag>
              <el-tag v-if="activity.status === 'PENDING'" size="small" type="warning">待审核</el-tag>
              <el-tag v-else-if="activity.status === 'PUBLISHED'" size="small" type="success">报名中</el-tag>
              <el-tag v-else-if="activity.status === 'ONGOING'" size="small" type="primary">进行中</el-tag>
              <el-tag v-else-if="activity.status === 'ENDED'" size="small" type="info">已结束</el-tag>
              <el-tag v-else-if="activity.status === 'CANCELLED'" size="small" type="danger">已取消</el-tag>
            </div>
            
            <div class="activity-description">
              <h3>活动描述</h3>
              <p>{{ activity.description }}</p>
            </div>
            
            <div class="activity-meta">
              <div class="meta-item">
                <span class="meta-label">开始时间</span>
                <span class="meta-value">{{ formatTime(activity.startTime) }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">结束时间</span>
                <span class="meta-value">{{ formatTime(activity.endTime) }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">活动地点</span>
                <span class="meta-value">{{ activity.location }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">报名人数</span>
                <span class="meta-value">{{ activity.currentParticipants }}/{{ activity.maxParticipants }}</span>
              </div>
              <div v-if="activity.contactPhone" class="meta-item">
                <span class="meta-label">联系电话</span>
                <span class="meta-value">{{ activity.contactPhone }}</span>
              </div>
              <div v-if="activity.contactEmail" class="meta-item">
                <span class="meta-label">联系邮箱</span>
                <span class="meta-value">{{ activity.contactEmail }}</span>
              </div>
            </div>
            
            <div class="action-buttons">
              <el-button
                v-if="activity.status === 'PUBLISHED' && !myRegistration"
                type="primary"
                size="large"
                style="flex: 1"
                @click="handleRegister"
              >
                立即报名
              </el-button>
              <el-button
                v-else-if="myRegistration && myRegistration.status === 'PENDING'"
                type="warning"
                size="large"
                disabled
                style="flex: 1"
              >
                等待审核
              </el-button>
              <el-button
                v-else-if="myRegistration && myRegistration.status === 'APPROVED' && !hasCheckedIn && canCheckIn"
                type="warning"
                size="large"
                style="flex: 1"
                @click="handleCheckIn"
              >
                签到
              </el-button>
              <el-button
                v-else-if="myRegistration && myRegistration.status === 'APPROVED' && hasCheckedIn"
                type="success"
                size="large"
                disabled
                style="flex: 1"
              >
                已签到
              </el-button>
              <el-button v-else-if="activity.status === 'ENDED'" size="large" disabled style="flex: 1">
                活动已结束
              </el-button>
              <el-button v-else-if="myRegistration && myRegistration.status === 'REJECTED'" type="danger" size="large" disabled style="flex: 1">
                报名被拒绝
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog
      v-model="checkInDialogVisible"
      title="活动签到"
      width="400px"
    >
      <div class="check-in-content">
        <p class="check-in-tip">请输入签到码完成签到</p>
        <el-input
          v-model="checkInCode"
          placeholder="请输入签到码"
          size="large"
          @keyup.enter="confirmCheckIn"
        />
      </div>
      <template #footer>
        <el-button @click="checkInDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="isCheckingIn" @click="confirmCheckIn">
          确认签到
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getActivityDetail, registerActivity, checkIn, getMyRegistrations } from '../api/activity'
import { ElMessage, ElMessageBox, ElImageViewer } from 'element-plus'
import { getImageUrl } from '../utils/format'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const activity = ref(null)
const showImageViewer = ref(false)
const startIndex = ref(0)
const myRegistration = ref(null)
const hasCheckedIn = ref(false)
const checkInCode = ref('')
const isCheckingIn = ref(false)
const checkInDialogVisible = ref(false)

const imageList = computed(() => {
  const images = []
  if (activity.value?.images) {
    const imgUrls = activity.value.images.split(',')
    images.push(...imgUrls.map(img => getImageUrl(img)))
  }
  if (activity.value?.coverImage && !images.includes(getImageUrl(activity.value.coverImage))) {
    images.push(getImageUrl(activity.value.coverImage))
  }
  return images.length > 0 ? images : []
})

const canCheckIn = computed(() => {
  if (!activity.value) return false
  const now = new Date()
  const startTime = new Date(activity.value.startTime)
  const endTime = new Date(activity.value.endTime)
  // 活动开始后且结束前可以签到
  return now >= startTime && now <= endTime
})

function formatTime(dateStr) {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = date.getMonth() + 1
  const day = date.getDate()
  const hours = date.getHours().toString().padStart(2, '0')
  const minutes = date.getMinutes().toString().padStart(2, '0')
  const seconds = date.getSeconds().toString().padStart(2, '0')
  return `${year}/${month}/${day} ${hours}:${minutes}:${seconds}`
}

function handleImageError(event) {
  const img = event.target
  img.style.display = 'none'
  const placeholder = img.parentElement.querySelector('.image-placeholder')
  if (placeholder) {
    placeholder.style.display = 'flex'
  }
}

async function fetchDetail() {
  loading.value = true
  try {
    const res = await getActivityDetail(route.params.id)
    activity.value = res.data
  } catch (err) {
    ElMessage.error('获取活动详情失败')
  } finally {
    loading.value = false
  }
}

async function checkMyRegistration() {
  try {
    const res = await getMyRegistrations(1, 100)
    const registrations = res.data.records || []
    myRegistration.value = registrations.find(r => r.activityId === Number(route.params.id))
    if (myRegistration.value) {
      hasCheckedIn.value = myRegistration.value.status === 'ATTENDED'
    }
  } catch (err) {
    console.error('获取报名状态失败', err)
  }
}

async function handleRegister() {
  try {
    await ElMessageBox.confirm('确定要报名参加这个活动吗？', '确认报名', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await registerActivity(route.params.id)
    ElMessage.success('报名成功')
    await fetchDetail()
    await checkMyRegistration()
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error(err.message || '报名失败')
    }
  }
}

function handleCheckIn() {
  checkInDialogVisible.value = true
}

async function confirmCheckIn() {
  if (!checkInCode.value.trim()) {
    ElMessage.warning('请输入签到码')
    return
  }
  
  isCheckingIn.value = true
  try {
    await checkIn(route.params.id, checkInCode.value)
    ElMessage.success('签到成功')
    checkInDialogVisible.value = false
    hasCheckedIn.value = true
    checkInCode.value = ''
    await checkMyRegistration()
  } catch (err) {
    ElMessage.error(err.message || '签到失败，签到码错误')
  } finally {
    isCheckingIn.value = false
  }
}

onMounted(() => {
  fetchDetail()
  checkMyRegistration()
})
</script>

<style scoped>
.detail-container {
  min-height: 100vh;
  background: #f5f5f7;
}

.detail-content {
  max-width: 1000px;
  margin: 0 auto;
  padding: 30px 20px;
}

.detail-header {
  margin-bottom: 20px;
}

.detail-wrapper {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
}

.detail-main {
  display: flex;
  flex-direction: column;
}

.cover-section {
  width: 100%;
  height: 300px;
  border-radius: 12px 12px 0 0;
  overflow: hidden;
  background: #f5f5f7;
  position: relative;
  cursor: pointer;
  transition: transform 0.3s ease;
}

.cover-section:hover {
  transform: scale(1.02);
}

.cover-section img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: opacity 0.3s ease;
}

.image-placeholder {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #34c759 0%, #00c7be 100%);
  color: white;
  border-radius: 12px 12px 0 0;
  display: none;
}

.placeholder-icon {
  font-size: 64px;
  margin-bottom: 12px;
}

.placeholder-text {
  font-size: 16px;
  font-weight: 500;
}

.images-gallery {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 12px;
  padding: 16px 30px;
  border-bottom: 1px solid #f5f5f7;
}

.gallery-item {
  width: 100%;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s ease;
  border: 1px solid #e5e5e5;
}

.gallery-item:hover {
  transform: scale(1.05);
}

.gallery-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.info-section {
  padding: 30px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.activity-title {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: #1d1d1f;
  line-height: 1.2;
}

.activity-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.activity-description h3 {
  margin: 0 0 12px;
  font-size: 16px;
  font-weight: 600;
  color: #1d1d1f;
}

.activity-description p {
  margin: 0;
  font-size: 15px;
  color: #86868b;
  line-height: 1.6;
}

.activity-meta {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  padding: 20px;
  background: #f5f5f7;
  border-radius: 12px;
}

.meta-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.meta-label {
  color: #86868b;
  font-size: 13px;
}

.meta-value {
  color: #1d1d1f;
  font-size: 15px;
  font-weight: 500;
}

.action-buttons {
  display: flex;
  gap: 12px;
  margin-top: auto;
}

@media (max-width: 768px) {
  .cover-section {
    height: 200px;
  }
  
  .info-section {
    padding: 20px;
  }
  
  .activity-title {
    font-size: 22px;
  }
  
  .activity-meta {
    grid-template-columns: 1fr;
  }
}
</style>