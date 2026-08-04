<template>
  <div class="home-container">
    <section class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">校园生活服务系统</h1>
        <p class="hero-subtitle">发布和查找失物招领信息，让每一件物品都能找到归属。</p>
        <div class="hero-actions">
          <el-button 
            type="primary" 
            size="large" 
            class="publish-btn"
            @click="goToPublish"
          >
            <el-icon><Plus /></el-icon>
            发布信息
          </el-button>
        </div>
        <div class="hero-metrics">
          <div class="metric-card">
            <span class="metric-value">{{ total }}</span>
            <span class="metric-label">当前线索</span>
          </div>
          <div class="metric-card">
            <span class="metric-value">{{ posts.length }}</span>
            <span class="metric-label">本页展示</span>
          </div>
          <div class="metric-card">
            <span class="metric-value">{{ activeFilterCount }}</span>
            <span class="metric-label">筛选条件</span>
          </div>
        </div>
      </div>
    </section>

    <div class="content-section">
      <SearchBar @search="handleSearch" />

      <div v-loading="loading" class="post-list">
        <el-empty
          v-if="!loading && posts.length === 0"
          description="未找到匹配的信息"
        />

        <div v-else class="post-grid">
          <PostCard
            v-for="post in posts"
            :key="post.id"
            :post="post"
            @open-contact="handleOpenContact"
          />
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

    <el-dialog v-model="showContactDialog" title="联系拾物者" width="500px" destroy-on-close>
      <el-form :model="contactForm" label-position="top">
        <el-form-item label="物品名称">
          <span>{{ currentContactItem?.itemName }}</span>
        </el-form-item>
        <el-form-item label="认领说明" required>
          <el-input
            v-model="contactForm.message"
            type="textarea"
            :rows="3"
            placeholder="请描述您的失物情况，证明您是失主"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="联系方式" required>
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
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { listPosts, searchPosts } from '../api/post'
import { createContact } from '../api/contact'
import SearchBar from '../components/SearchBar.vue'
import PostCard from '../components/PostCard.vue'

const router = useRouter()

const loading = ref(false)
const posts = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchParams = ref({})
const showContactDialog = ref(false)
const currentContactItem = ref(null)
const contactLoading = ref(false)
const contactForm = ref({
  message: '',
  contactInfo: '',
  itemDescription: ''
})

const activeFilterCount = computed(() =>
  Object.values(searchParams.value).filter(value =>
    value !== undefined && value !== null && `${value}`.trim() !== ''
  ).length
)

async function fetchPosts() {
  loading.value = true
  try {
    const hasFilters = Object.keys(searchParams.value).length > 0
    let res

    if (hasFilters) {
      res = await searchPosts({
        ...searchParams.value,
        page: currentPage.value,
        size: pageSize.value
      })
    } else {
      res = await listPosts(currentPage.value, pageSize.value)
    }

    const data = res.data
    if (data && data.records) {
      posts.value = data.records
      total.value = data.total || 0
    } else if (Array.isArray(data)) {
      posts.value = data
      total.value = data.length
    } else {
      posts.value = []
      total.value = 0
    }
  } catch (err) {
    posts.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleSearch(params) {
  searchParams.value = params
  currentPage.value = 1
  fetchPosts()
}

function handlePageChange(page) {
  currentPage.value = page
  fetchPosts()
}

function goToPublish() {
  router.push('/publish')
}

function handleOpenContact(post) {
  currentContactItem.value = post
  contactForm.value = {
    message: '',
    contactInfo: '',
    itemDescription: ''
  }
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
      postId: currentContactItem.value.id,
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
  fetchPosts()
})
</script>

<style scoped>
.home-container {
  margin: 0;
  padding: 0;
}

.hero-section {
  position: relative;
  padding: 86px 20px 70px;
  margin: -24px -20px 0;
  background:
    radial-gradient(circle at 14% 12%, rgba(0, 113, 227, 0.48), transparent 42%),
    radial-gradient(circle at 88% 2%, rgba(90, 200, 250, 0.32), transparent 34%),
    linear-gradient(170deg, #081122 0%, #102a4c 46%, #0c1a2d 100%);
  text-align: center;
  overflow: hidden;
}

.hero-section::before {
  content: '';
  position: absolute;
  width: 260px;
  height: 260px;
  right: -70px;
  bottom: -110px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
  filter: blur(2px);
}

.hero-section::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
}

.hero-content {
  position: relative;
  z-index: 1;
  max-width: 760px;
  margin: 0 auto;
}

.hero-title {
  margin: 0;
  font-size: clamp(34px, 4.4vw, 52px);
  font-weight: 700;
  color: #f5f5f7;
  letter-spacing: -0.03em;
  line-height: 1.1;
  text-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
}

.hero-subtitle {
  margin: 18px auto 0;
  max-width: 620px;
  font-size: clamp(16px, 2vw, 20px);
  color: #dbe9ff;
  font-weight: 400;
  letter-spacing: 0.01em;
  line-height: 1.6;
}

.hero-actions {
  margin-top: 26px;
  display: flex;
  justify-content: center;
}

.publish-btn {
  height: 48px;
  padding: 0 28px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.hero-metrics {
  margin-top: 30px;
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.metric-card {
  padding: 12px 14px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(8px);
}

.metric-value {
  display: block;
  font-size: 25px;
  font-weight: 700;
  color: #ffffff;
  line-height: 1.2;
}

.metric-label {
  display: block;
  margin-top: 2px;
  font-size: 13px;
  color: #d2e6ff;
  letter-spacing: 0.02em;
}

.content-section {
  max-width: 980px;
  margin: 0 auto;
  padding: 40px 20px 40px;
}

.post-list {
  min-height: 200px;
}

.post-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(290px, 1fr));
  gap: 22px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 42px;
}

@media (max-width: 900px) {
  .hero-metrics {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 680px) {
  .hero-section {
    padding: 64px 16px 56px;
    margin: -24px -16px 0;
  }

  .publish-btn {
    height: 44px;
    padding: 0 22px;
    font-size: 15px;
  }

  .hero-metrics {
    grid-template-columns: 1fr;
    gap: 10px;
  }

  .metric-card {
    padding: 11px 12px;
  }

  .content-section {
    padding: 30px 16px 34px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .hero-title,
  .hero-subtitle,
  .metric-card {
    transition: none !important;
  }
}
</style>