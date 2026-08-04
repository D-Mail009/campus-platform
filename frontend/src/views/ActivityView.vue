<template>
  <div class="activity-container">
    <section class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">活动管理</h1>
        <p class="hero-subtitle">发现和参与校园精彩活动，丰富你的校园生活。</p>
        <div class="hero-actions">
          <el-button type="primary" size="large" @click="$router.push('/activity/create')">
            创建活动
          </el-button>
        </div>
      </div>
    </section>

    <div class="content-section">
      <div class="filter-bar">
        <el-select v-model="filters.category" placeholder="分类" clearable style="width: 140px" @change="handleFilterChange">
          <el-option label="全部" value="" />
          <el-option label="学术讲座" value="学术讲座" />
          <el-option label="文体活动" value="文体活动" />
          <el-option label="社团活动" value="社团活动" />
          <el-option label="志愿服务" value="志愿服务" />
          <el-option label="其他" value="其他" />
        </el-select>
        <el-select v-model="filters.status" placeholder="状态" clearable style="width: 120px" @change="handleFilterChange">
          <el-option label="全部" value="" />
          <el-option label="报名中" value="PUBLISHED" />
          <el-option label="进行中" value="ONGOING" />
          <el-option label="已结束" value="ENDED" />
        </el-select>
        <div class="filter-spacer" />
        <el-input
          v-model="searchKeyword"
          placeholder="搜索活动..."
          style="width: 240px"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch" />
          </template>
        </el-input>
      </div>

      <div v-loading="loading" class="activity-list">
        <el-empty
          v-if="!loading && activities.length === 0"
          description="暂无活动"
        />

        <div v-else class="activity-grid">
          <div
            v-for="activity in activities"
            :key="activity.id"
            class="activity-card"
            @click="$router.push(`/activity/${activity.id}`)"
          >
            <div class="activity-image">
              <img v-if="activity.images?.split(',')[0]" :src="getImageUrl(activity.images.split(',')[0])" :alt="activity.title" @error="handleImageError($event, activity)" />
              <img v-else-if="activity.coverImage" :src="getImageUrl(activity.coverImage)" :alt="activity.title" @error="handleImageError($event, activity)" />
              <div v-else class="activity-placeholder">
                <div class="placeholder-icon">🎯</div>
                <div class="placeholder-text">{{ activity.category || '校园活动' }}</div>
              </div>
              <div v-if="activity.status === 'ENDED'" class="ended-tag">已结束</div>
              <div v-else-if="activity.status === 'ONGOING'" class="ongoing-tag">进行中</div>
            </div>
            <div class="activity-info">
              <h3 class="activity-title">{{ activity.title }}</h3>
              <p class="activity-desc">{{ activity.description }}</p>
              <div class="activity-meta">
                <span class="activity-time">{{ formatTime(activity.startTime) }}</span>
                <span class="activity-location">{{ activity.location }}</span>
              </div>
              <div class="activity-footer">
                <span class="activity-participants">{{ activity.currentParticipants }}/{{ activity.maxParticipants }}人</span>
                <span class="activity-views">{{ activity.viewCount }}次浏览</span>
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
import { Search } from '@element-plus/icons-vue'
import { getActivityList } from '../api/activity'
import { getImageUrl } from '../utils/format'

const loading = ref(false)
const activities = ref([])
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const searchKeyword = ref('')
const filters = ref({
  category: '',
  status: ''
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

async function fetchActivities() {
  loading.value = true
  try {
    const res = await getActivityList({
      page: currentPage.value,
      size: pageSize.value,
      category: filters.value.category || undefined,
      status: filters.value.status || undefined,
      keyword: searchKeyword.value || undefined
    })
    
    const data = res.data
    if (data && data.records) {
      activities.value = data.records
      total.value = data.total || 0
    } else if (Array.isArray(data)) {
      activities.value = data
      total.value = data.length
    } else {
      activities.value = []
      total.value = 0
    }
  } catch (err) {
    activities.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleFilterChange() {
  currentPage.value = 1
  fetchActivities()
}

function handleSearch() {
  currentPage.value = 1
  fetchActivities()
}

function handlePageChange(page) {
  currentPage.value = page
  fetchActivities()
}

function handleImageError(event, activity) {
  const img = event.target
  img.style.display = 'none'
  if (img.previousElementSibling && img.previousElementSibling.tagName === 'IMG') {
    img.previousElementSibling.style.display = 'block'
  } else {
    const placeholder = img.parentElement.querySelector('.activity-placeholder')
    if (placeholder) {
      placeholder.style.display = 'flex'
    }
  }
}

onMounted(() => {
  fetchActivities()
})
</script>

<style scoped>
.activity-container {
  margin: 0;
  padding: 0;
}

.hero-section {
  position: relative;
  padding: 70px 20px 56px;
  margin: -24px -20px 0;
  background:
    radial-gradient(circle at 14% 12%, rgba(255, 149, 0, 0.48), transparent 42%),
    radial-gradient(circle at 88% 2%, rgba(255, 59, 48, 0.32), transparent 34%),
    linear-gradient(170deg, #201100 0%, #4d2d0a 46%, #2a1807 100%);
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
  color: #ffe7c9;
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

.activity-list {
  min-height: 300px;
}

.activity-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.activity-card {
  background: #ffffff;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.25s cubic-bezier(0.25, 0.1, 0.25, 1);
  border: 1px solid rgba(0, 0, 0, 0.06);
}

.activity-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.12);
}

.activity-image {
  position: relative;
  width: 100%;
  height: 180px;
  overflow: hidden;
  background: #f5f5f7;
}

.activity-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.activity-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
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

.ended-tag,
.ongoing-tag {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 600;
}

.ended-tag {
  background: rgba(0, 0, 0, 0.7);
  color: #fff;
}

.ongoing-tag {
  background: #34c759;
  color: #fff;
}

.activity-info {
  padding: 16px;
}

.activity-title {
  margin: 0 0 8px;
  font-size: 16px;
  font-weight: 600;
  color: #1d1d1f;
  line-height: 1.3;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.activity-desc {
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

.activity-meta {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 10px;
  font-size: 13px;
  color: #86868b;
}

.activity-footer {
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

  .activity-grid {
    grid-template-columns: 1fr;
    gap: 12px;
  }
}
</style>