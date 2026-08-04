<template>
  <div class="second-hand-container">
    <section class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">二手市场</h1>
        <p class="hero-subtitle">校园闲置物品交易平台，让每一件物品都能找到新主人。</p>
        <div class="hero-actions">
          <el-button type="primary" size="large" @click="$router.push('/second-hand/publish')">
            发布物品
          </el-button>
        </div>
      </div>
    </section>

    <div class="content-section">
      <div class="filter-bar">
        <el-select v-model="filters.category" placeholder="分类" clearable style="width: 140px" @change="handleFilterChange">
          <el-option label="全部" value="" />
          <el-option label="电子产品" value="电子产品" />
          <el-option label="书籍资料" value="书籍资料" />
          <el-option label="生活用品" value="生活用品" />
          <el-option label="运动器材" value="运动器材" />
          <el-option label="其他" value="其他" />
        </el-select>
        <el-select v-model="filters.condition" placeholder="成色" clearable style="width: 120px" @change="handleFilterChange">
          <el-option label="全部" value="" />
          <el-option label="全新" value="全新" />
          <el-option label="几乎全新" value="几乎全新" />
          <el-option label="轻微使用" value="轻微使用" />
          <el-option label="明显使用" value="明显使用" />
          <el-option label="较旧" value="较旧" />
        </el-select>
        <el-select v-model="filters.sortBy" placeholder="排序" style="width: 120px" @change="handleFilterChange">
          <el-option label="最新发布" value="createdAt" />
          <el-option label="价格从低到高" value="priceAsc" />
          <el-option label="价格从高到低" value="priceDesc" />
        </el-select>
        <div class="filter-spacer" />
        <el-input
          v-model="searchKeyword"
          placeholder="搜索物品..."
          style="width: 240px"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch" />
          </template>
        </el-input>
      </div>

      <div v-loading="loading" class="item-list">
        <el-empty
          v-if="!loading && items.length === 0"
          description="暂无二手物品"
        />

        <div v-else class="item-grid">
          <div
            v-for="item in items"
            :key="item.id"
            class="item-card"
            @click="$router.push(`/second-hand/${item.id}`)"
          >
            <div class="item-image">
              <img 
                v-if="item.images?.split(',')[0]" 
                :src="getImageUrl(item.images.split(',')[0])" 
                :alt="item.title"
                @error="(e) => handleImageError(e, $event)"
              />
              <div v-else class="item-placeholder">
                <div class="placeholder-icon">🛒</div>
                <div class="placeholder-text">{{ item.category || '二手物品' }}</div>
              </div>
              <div v-if="item.status === 'SOLD'" class="sold-tag">已售出</div>
              <div class="favorite-btn-wrapper" @click.stop>
                <el-button
                  :type="favoriteIds.includes(item.id) ? 'danger' : 'info'"
                  :icon="favoriteIds.includes(item.id) ? StarFilled : Star"
                  size="small"
                  circle
                  :loading="togglingIds.includes(item.id)"
                  @click="handleToggleFavorite(item, $event)"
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
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search, Star, StarFilled } from '@element-plus/icons-vue'
import { getSecondHandList, searchItems, getUserFavorites, addFavorite, removeFavorite } from '../api/secondHand'
import { ElMessage } from 'element-plus'
import { getImageUrl } from '../utils/format'

const loading = ref(false)
const items = ref([])
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const searchKeyword = ref('')
const filters = ref({
  category: '',
  condition: '',
  sortBy: 'createdAt'
})
const favoriteIds = ref([])
const togglingIds = ref([])

async function fetchItems() {
  loading.value = true
  try {
    const res = await getSecondHandList({
      page: currentPage.value,
      size: pageSize.value,
      category: filters.value.category || undefined,
      keyword: searchKeyword.value || undefined,
      sortBy: filters.value.sortBy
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
    console.error('获取二手物品列表失败:', err)
    items.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

async function fetchFavorites() {
  try {
    const res = await getUserFavorites()
    favoriteIds.value = res.data || []
  } catch (err) {
    console.error('获取收藏列表失败:', err)
    favoriteIds.value = []
  }
}

async function handleToggleFavorite(item, event) {
  event.stopPropagation()
  const itemId = item.id
  const isFavorited = favoriteIds.value.includes(itemId)
  
  if (togglingIds.value.includes(itemId)) {
    return
  }
  
  togglingIds.value.push(itemId)
  
  try {
    if (isFavorited) {
      await removeFavorite(itemId)
      favoriteIds.value = favoriteIds.value.filter(id => id !== itemId)
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite(itemId)
      favoriteIds.value.push(itemId)
      ElMessage.success('收藏成功')
    }
  } catch (err) {
    ElMessage.error(err.message || '操作失败')
  } finally {
    togglingIds.value = togglingIds.value.filter(id => id !== itemId)
  }
}

function handleFilterChange() {
  currentPage.value = 1
  fetchItems()
}

function handleSearch() {
  currentPage.value = 1
  fetchItems()
}

function handlePageChange(page) {
  currentPage.value = page
  fetchItems()
}

function handleImageError(event) {
  const img = event.target
  img.style.display = 'none'
  const placeholder = img.nextElementSibling
  if (placeholder && placeholder.classList.contains('item-placeholder')) {
    placeholder.style.display = 'flex'
  }
}

onMounted(() => {
  fetchItems()
  fetchFavorites()
})
</script>

<style scoped>
.second-hand-container {
  margin: 0;
  padding: 0;
}

.hero-section {
  position: relative;
  padding: 70px 20px 56px;
  margin: -24px -20px 0;
  background:
    radial-gradient(circle at 14% 12%, rgba(52, 199, 89, 0.48), transparent 42%),
    radial-gradient(circle at 88% 2%, rgba(48, 176, 199, 0.32), transparent 34%),
    linear-gradient(170deg, #082014 0%, #0f3d2a 46%, #0a291d 100%);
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
  color: #c9f0d8;
  font-weight: 400;
  letter-spacing: 0.01em;
  line-height: 1.6;
}

.hero-actions {
  margin-top: 24px;
}

.content-section {
  max-width: 1200px;
  margin: 0 auto;
  padding: 36px 20px 40px;
}

.filter-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 28px;
  padding: 18px 20px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 14px;
  border: 1px solid rgba(0, 0, 0, 0.06);
}

.filter-spacer {
  flex: 1;
}

.item-list {
  min-height: 300px;
}

.item-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(270px, 1fr));
  gap: 20px;
}

.item-card {
  background: #ffffff;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.25s cubic-bezier(0.25, 0.1, 0.25, 1);
  border: 1px solid rgba(0, 0, 0, 0.06);
}

.item-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.12);
}

.item-image {
  position: relative;
  width: 100%;
  height: 200px;
  overflow: hidden;
  background: #f5f5f7;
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
  border-radius: 0;
  cursor: pointer;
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
  right: 12px;
  background: rgba(0, 0, 0, 0.7);
  color: #fff;
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 600;
}

.favorite-btn-wrapper {
  position: absolute;
  top: 12px;
  left: 12px;
  z-index: 10;
}

.item-info {
  padding: 16px;
}

.item-title {
  margin: 0 0 8px;
  font-size: 16px;
  font-weight: 600;
  color: #1d1d1f;
  line-height: 1.3;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-desc {
  margin: 0 0 12px;
  font-size: 14px;
  color: #86868b;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.item-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.item-price {
  font-size: 20px;
  font-weight: 700;
  color: #ff3b30;
}

.item-condition {
  font-size: 12px;
  color: #86868b;
  background: #f5f5f7;
  padding: 4px 10px;
  border-radius: 12px;
}

.item-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #86868b;
  padding-top: 10px;
  border-top: 1px solid #f5f5f7;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}

@media (max-width: 768px) {
  .hero-section {
    padding: 56px 16px 48px;
    margin: -24px -16px 0;
  }

  .content-section {
    padding: 28px 16px 34px;
  }

  .filter-bar {
    flex-wrap: wrap;
    gap: 10px;
  }

  .item-grid {
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
    gap: 12px;
  }

  .item-image {
    height: 140px;
  }
}
</style>
