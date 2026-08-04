<template>
  <div class="my-favorites-container">
    <section class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">我的收藏</h1>
        <p class="hero-subtitle">查看您收藏的二手商品</p>
      </div>
    </section>

    <div class="content-section">
      <div v-loading="loading" class="item-list">
        <el-empty
          v-if="!loading && items.length === 0"
          description="暂无收藏的商品"
        />

        <div v-else class="item-grid">
          <div
            v-for="item in items"
            :key="item.id"
            class="item-card"
            @click="handleItemClick(item.id)"
          >
            <div class="item-image">
              <img v-if="item.images?.split(',')[0]" :src="item.images.split(',')[0]" :alt="item.title" />
              <div v-else class="item-placeholder">
                <div class="placeholder-icon">🛒</div>
                <div class="placeholder-text">{{ item.category || '二手物品' }}</div>
              </div>
              <div v-if="item.status === 'SOLD'" class="sold-tag">已售出</div>
              <div class="favorite-btn-wrapper" @click.stop>
                <el-button
                  type="danger"
                  :icon="RemoveFilled"
                  size="small"
                  circle
                  :loading="removingId === item.id"
                  @click="handleRemoveFavorite(item)"
                />
              </div>
            </div>
            <div class="item-info">
              <h3 class="item-title">{{ item.title }}</h3>
              <p class="item-desc">{{ item.description }}</p>
              <div class="item-meta">
                <span class="item-price">¥{{ item.price }}</span>
                <span class="item-condition">{{ item.condition }}</span>
              </div>
              <div class="item-footer">
                <span class="item-location">{{ item.location }}</span>
                <span class="item-views">{{ item.viewCount }}次浏览</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-if="total > 0" class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next, total"
          @current-change="handlePageChange"
        />
      </div>

      <div class="back-link">
        <router-link to="/profile">
          <el-button text type="primary">返回个人中心</el-button>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { RemoveFilled } from '@element-plus/icons-vue'
import { getFavoriteItems, removeFavorite } from '../api/secondHand'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const items = ref([])
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const removingId = ref(null)

async function fetchFavoriteItems() {
  loading.value = true
  try {
    const res = await getFavoriteItems({
      page: currentPage.value,
      size: pageSize.value
    })
    
    const data = res.data
    if (data && data.records) {
      items.value = data.records
      total.value = data.total || 0
    } else if (Array.isArray(data)) {
      items.value = data
      total.value = data.length
    } else {
      items.value = []
      total.value = 0
    }
  } catch (err) {
    items.value = []
    total.value = 0
    ElMessage.error('获取收藏列表失败')
  } finally {
    loading.value = false
  }
}

function handleItemClick(id) {
  router.push(`/second-hand/${id}`)
}

async function handleRemoveFavorite(item) {
  try {
    await ElMessageBox.confirm(
      '确定要取消收藏这个商品吗？',
      '取消收藏',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    removingId.value = item.id
    await removeFavorite(item.id)
    ElMessage.success('已取消收藏')
    await fetchFavoriteItems()
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error(err.message || '操作失败')
    }
  } finally {
    removingId.value = null
  }
}

function handlePageChange(page) {
  currentPage.value = page
  fetchFavoriteItems()
}

onMounted(() => {
  fetchFavoriteItems()
})
</script>

<style scoped>
.my-favorites-container {
  min-height: 100vh;
  background-color: var(--bg-secondary, #F5F7FA);
}

.hero-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 60px 20px;
  text-align: center;
  color: white;
}

.hero-content {
  max-width: 800px;
  margin: 0 auto;
}

.hero-title {
  font-size: 36px;
  font-weight: 700;
  margin: 0 0 12px;
  letter-spacing: -0.02em;
}

.hero-subtitle {
  font-size: 18px;
  margin: 0;
  opacity: 0.9;
}

.content-section {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
}

.item-list {
  min-height: 200px;
}

.item-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.item-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s;
  cursor: pointer;
}

.item-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.item-image {
  position: relative;
  width: 100%;
  height: 200px;
  background-color: #f5f7fa;
  overflow: hidden;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #34c759 0%, #00c7be 100%);
  color: white;
}

.placeholder-icon {
  font-size: 48px;
  margin-bottom: 8px;
}

.placeholder-text {
  font-size: 14px;
  font-weight: 500;
}

.sold-tag {
  position: absolute;
  top: 12px;
  left: 12px;
  background: linear-gradient(135deg, #ff3b30 0%, #ff6b6b 100%);
  color: white;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.favorite-btn-wrapper {
  position: absolute;
  top: 12px;
  right: 12px;
  z-index: 10;
}

.item-info {
  padding: 16px;
}

.item-title {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 8px;
  color: var(--text-title, #1D1D1F);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-desc {
  font-size: 14px;
  color: var(--text-body, #374151);
  margin: 0 0 12px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.item-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.item-price {
  font-size: 20px;
  font-weight: 700;
  color: var(--primary-500, #0071E3);
}

.item-condition {
  font-size: 12px;
  padding: 2px 8px;
  background-color: var(--primary-light, #EBF1FF);
  color: var(--primary-500, #0071E3);
  border-radius: 12px;
}

.item-footer {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: var(--text-secondary, #6B7280);
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}

.back-link {
  margin-top: 32px;
  text-align: center;
}
</style>
