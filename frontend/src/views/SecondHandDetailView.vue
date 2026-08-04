<template>
  <div class="detail-container">
    <div v-loading="loading" class="detail-content">
      <el-empty v-if="!loading && error" :description="error" />
      <div v-else-if="item" class="detail-wrapper">
        <div class="detail-header">
          <el-button :icon="ArrowLeft" text @click="$router.back()">返回</el-button>
        </div>
        
        <div class="detail-main">
          <div class="image-section">
            <div class="main-image" @click="showImageViewer = true">
              <img 
                :src="getImageUrl(item.images?.split(',')[0])" 
                :alt="item.title"
                @error="handleImageError"
                class="product-image"
              />
              <div v-if="!item.images" class="image-placeholder">
                <div class="placeholder-icon">🛒</div>
                <div class="placeholder-text">{{ item.category || '二手物品' }}</div>
              </div>
            </div>
            
            <el-image-viewer
              v-if="showImageViewer"
              :url-list="imageList"
              @close="showImageViewer = false"
            />
          </div>
          
          <div class="info-section">
            <h1 class="item-title">{{ item.title }}</h1>
            <div class="item-price">¥{{ item.price }}</div>
            <div class="item-tags">
              <el-tag size="small">{{ item.category }}</el-tag>
              <el-tag size="small" type="success">{{ item.condition }}</el-tag>
              <el-tag size="small" type="info">{{ item.tradeMode }}</el-tag>
            </div>
            
            <div class="item-description">
              <h3>物品描述</h3>
              <p>{{ item.description }}</p>
            </div>
            
            <div class="item-meta">
              <div class="meta-item">
                <span class="meta-label">位置</span>
                <span class="meta-value">{{ item.location }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">浏览次数</span>
                <span class="meta-value">{{ item.viewCount }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">发布时间</span>
                <span class="meta-value">{{ item.createdAt }}</span>
              </div>
            </div>
            
            <div class="action-buttons">
              <el-button 
                v-if="!isOwner"
                type="primary" 
                size="large" 
                style="flex: 1" 
                :loading="contacting"
                :disabled="hasContacted"
                @click="handleContact">
                {{ hasContacted ? '已发送' : '联系卖家' }}
              </el-button>
              <el-button 
                v-if="!isOwner"
                size="large" 
                :type="isFavorited ? 'danger' : 'default'" 
                :loading="favoriting"
                @click="handleFavorite">
                {{ isFavorited ? '已收藏' : '收藏' }}
              </el-button>
              <el-button 
                v-if="isOwner"
                type="danger" 
                size="large" 
                style="flex: 1" 
                :loading="deleting"
                @click="handleDelete">
                删除物品
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getSecondHandDetail, addFavorite, removeFavorite, isFavorited as checkIsFavorited, contactSeller, deleteSecondHand } from '../api/secondHand'
import { ElMessage, ElMessageBox, ElImageViewer } from 'element-plus'
import { getImageUrl } from '../utils/format'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const error = ref('')
const item = ref(null)
const isFavorited = ref(false)
const hasContacted = ref(false)
const contacting = ref(false)
const favoriting = ref(false)
const deleting = ref(false)
const showImageViewer = ref(false)

// 获取当前登录用户
function getCurrentUser() {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    try {
      return JSON.parse(userStr)
    } catch {
      return null
    }
  }
  return null
}

// 判断是否是自己的物品
const isOwner = computed(() => {
  if (!item.value || !item.value.userId) {
    return false
  }
  const currentUser = getCurrentUser()
  return currentUser && currentUser.id === item.value.userId
})

const imageList = computed(() => {
  if (item.value?.images) {
    return item.value.images.split(',').filter(img => img).map(img => getImageUrl(img))
  }
  return []
})

async function fetchDetail() {
  loading.value = true
  error.value = ''
  try {
    // 真实API调用
    const res = await getSecondHandDetail(route.params.id)
    if (res.data) {
      item.value = res.data
      // 异步检查收藏状态，不影响主流程
      checkFavorite().catch(err => console.error('检查收藏状态失败:', err))
    } else {
      error.value = '物品不存在'
    }
  } catch (err) {
    console.error('加载失败:', err)
    error.value = '加载失败，请重试'
  } finally {
    loading.value = false
  }
}

async function checkFavorite() {
  try {
    const res = await checkIsFavorited(route.params.id)
    isFavorited.value = res.data
  } catch (err) {
    isFavorited.value = false
  }
}

async function handleFavorite() {
  if (favoriting.value) {
    return
  }
  
  favoriting.value = true
  try {
    if (isFavorited.value) {
      await removeFavorite(route.params.id)
      isFavorited.value = false
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite(route.params.id)
      isFavorited.value = true
      ElMessage.success('收藏成功')
    }
  } catch (err) {
    ElMessage.error(err.message || '操作失败，请稍后重试')
  } finally {
    favoriting.value = false
  }
}

async function handleContact() {
  try {
    await ElMessageBox.confirm(
      '确定要联系卖家吗？卖家将收到您的联系通知。',
      '联系卖家',
      {
        confirmButtonText: '确定联系',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    contacting.value = true
    await contactSeller(route.params.id)
    hasContacted.value = true
    ElMessage.success('已成功发送联系通知给卖家！')
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error(err.message || '发送失败，请稍后重试')
    }
  } finally {
    contacting.value = false
  }
}

async function handleDelete() {
  try {
    await ElMessageBox.confirm(
      '确定要删除这个物品吗？此操作不可撤销。',
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    deleting.value = true
    await deleteSecondHand(route.params.id)
    ElMessage.success('删除成功')
    router.push('/second-hand')
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error(err.message || '删除失败，请稍后重试')
    }
  } finally {
    deleting.value = false
  }
}

function handleImageError(event) {
  event.target.style.display = 'none'
  event.target.nextElementSibling.style.display = 'flex'
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped>
.detail-container {
  min-height: 100vh;
  background: #f5f5f7;
  padding: 20px;
}

.detail-content {
  max-width: 800px;
  margin: 0 auto;
}

.detail-header {
  margin-bottom: 20px;
}

.detail-wrapper {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.detail-main {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 30px;
  padding: 20px;
}

.image-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.main-image {
  width: 100%;
  aspect-ratio: 1;
  border-radius: 8px;
  overflow: hidden;
  background: #f5f5f7;
  position: relative;
}

.main-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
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
  border-radius: 8px;
}

.placeholder-icon {
  font-size: 48px;
  margin-bottom: 8px;
}

.placeholder-text {
  font-size: 14px;
  font-weight: 500;
}

.info-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.item-title {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #333;
  line-height: 1.3;
}

.item-price {
  font-size: 32px;
  font-weight: 700;
  color: #ff4d4f;
  margin: 8px 0;
}

.item-tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
  margin: 8px 0;
}

.item-description {
  margin: 12px 0;
}

.item-description h3 {
  margin: 0 0 8px;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.item-description p {
  margin: 0;
  font-size: 14px;
  color: #666;
  line-height: 1.5;
}

.item-meta {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 12px;
  background: #f9f9f9;
  border-radius: 8px;
  margin: 12px 0;
}

.meta-item {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
}

.meta-label {
  color: #999;
}

.meta-value {
  color: #333;
  font-weight: 500;
}

.action-buttons {
  display: flex;
  gap: 10px;
  margin-top: 16px;
}

.action-buttons .el-button {
  flex: 1;
  height: 40px;
  font-size: 14px;
}

@media (max-width: 768px) {
  .detail-main {
    grid-template-columns: 1fr;
    gap: 20px;
    padding: 16px;
  }
  
  .item-title {
    font-size: 20px;
  }
  
  .item-price {
    font-size: 28px;
  }
  
  .action-buttons {
    flex-direction: column;
  }
  
  .action-buttons .el-button {
    width: 100%;
  }
}
</style>
