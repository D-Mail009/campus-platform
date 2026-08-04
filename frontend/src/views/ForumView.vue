<template>
  <div class="forum-container">
    <section class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">校园论坛</h1>
        <p class="hero-subtitle">分享你的想法，交流校园生活，结交志同道合的朋友。</p>
        <div class="hero-actions">
          <el-button type="primary" size="large" @click="$router.push('/forum/post/create')">
            发布帖子
          </el-button>
        </div>
      </div>
    </section>

    <div class="content-section">
      <div class="sections-bar">
        <div
          v-for="section in sections"
          :key="section.id"
          class="section-card"
          @click="$router.push(`/forum/section/${section.id}`)"
        >
          <div class="section-icon" :style="{ background: section.color || '#0071e3' }">
            {{ section.icon || '📄' }}
          </div>
          <div class="section-info">
            <h3>{{ section.name }}</h3>
            <p>{{ section.description }}</p>
          </div>
        </div>
      </div>

      <div class="posts-section">
        <h2 class="section-title">最新帖子</h2>
        <div v-loading="loading" class="post-list">
          <el-empty
            v-if="!loading && posts.length === 0"
            description="暂无帖子"
          />

          <div v-else class="post-grid">
            <div
              v-for="post in posts"
              :key="post.id"
              class="post-card"
              @click="$router.push(`/forum/post/${post.id}`)"
            >
              <div class="post-header">
                <h3 class="post-title">
                  <el-tag v-if="post.isTop" size="small" type="danger" style="margin-right: 8px">置顶</el-tag>
                  <el-tag v-if="post.isEssence" size="small" type="warning" style="margin-right: 8px">精华</el-tag>
                  {{ post.title }}
                </h3>
              </div>
              <p class="post-excerpt">{{ post.content }}</p>
              <div class="post-footer">
                <span class="post-author">楼主</span>
                <span class="post-meta">
                  <el-icon><View /></el-icon> {{ post.viewCount }}
                  <el-icon><ChatDotRound /></el-icon> {{ post.replyCount }}
                  <el-icon><Star /></el-icon> {{ post.likeCount }}
                </span>
                <span class="post-time">{{ formatDateTime(post.createdAt) }}</span>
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { View, ChatDotRound, Star } from '@element-plus/icons-vue'
import { getPostList, getForumSections } from '../api/forum'
import { formatDateTime } from '../utils/format'

const loading = ref(false)
const posts = ref([])
const sections = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const DEFAULT_SECTIONS = [
  { id: 1, name: '学习交流', description: '分享学习经验，交流课程资料', postCount: 0, color: '#0071e3', icon: '📚' },
  { id: 2, name: '生活分享', description: '分享校园生活点滴', postCount: 0, color: '#34c759', icon: '🏠' },
  { id: 3, name: '情感树洞', description: '倾诉心声，寻求帮助', postCount: 0, color: '#ff9500', icon: '💬' },
  { id: 4, name: '兴趣爱好', description: '找到志同道合的朋友', postCount: 0, color: '#af52de', icon: '🎮' },
  { id: 5, name: '求职招聘', description: '实习、工作信息分享', postCount: 0, color: '#ff2d55', icon: '💼' }
]

async function fetchSections() {
  try {
    const res = await getForumSections()
    if (Array.isArray(res.data)) {
      sections.value = res.data
    } else {
      sections.value = DEFAULT_SECTIONS
    }
  } catch (err) {
    sections.value = DEFAULT_SECTIONS
  }
}

async function fetchPosts() {
  loading.value = true
  try {
    const res = await getPostList({
      page: currentPage.value,
      size: pageSize.value
    })
    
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

function handlePageChange(page) {
  currentPage.value = page
  fetchPosts()
}

onMounted(() => {
  fetchSections()
  fetchPosts()
})
</script>

<style scoped>
.forum-container {
  margin: 0;
  padding: 0;
}

.hero-section {
  position: relative;
  padding: 70px 20px 56px;
  margin: -24px -20px 0;
  background:
    radial-gradient(circle at 14% 12%, rgba(175, 82, 222, 0.48), transparent 42%),
    radial-gradient(circle at 88% 2%, rgba(90, 200, 250, 0.32), transparent 34%),
    linear-gradient(170deg, #140822 0%, #2d0f4c 46%, #1a0c2d 100%);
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
  color: #e9d8ff;
  font-weight: 400;
  letter-spacing: 0.01em;
  line-height: 1.6;
}

.hero-actions {
  margin-top: 24px;
}

.content-section {
  max-width: 1000px;
  margin: 0 auto;
  padding: 36px 20px 40px;
}

.sections-bar {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
  margin-bottom: 40px;
}

.section-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 18px;
  background: #fff;
  border-radius: 14px;
  cursor: pointer;
  transition: all 0.25s cubic-bezier(0.25, 0.1, 0.25, 1);
  border: 1px solid rgba(0, 0, 0, 0.06);
}

.section-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}

.section-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  flex-shrink: 0;
}

.section-info {
  flex: 1;
  min-width: 0;
}

.section-info h3 {
  margin: 0 0 4px;
  font-size: 16px;
  font-weight: 600;
  color: #1d1d1f;
}

.section-info p {
  margin: 0;
  font-size: 13px;
  color: #86868b;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.posts-section {
  background: #fff;
  border-radius: 16px;
  padding: 30px;
}

.section-title {
  margin: 0 0 20px;
  font-size: 20px;
  font-weight: 600;
  color: #1d1d1f;
}

.post-list {
  min-height: 200px;
}

.post-grid {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.post-card {
  padding: 20px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.25s cubic-bezier(0.25, 0.1, 0.25, 1);
  border: 1px solid rgba(0, 0, 0, 0.06);
}

.post-card:hover {
  background: #f5f5f7;
}

.post-title {
  margin: 0 0 10px;
  font-size: 16px;
  font-weight: 600;
  color: #1d1d1f;
  line-height: 1.4;
  display: flex;
  align-items: center;
}

.post-excerpt {
  margin: 0 0 12px;
  font-size: 14px;
  color: #86868b;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.post-footer {
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: 13px;
  color: #86868b;
}

.post-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.post-meta .el-icon {
  margin-right: 4px;
}

.post-time {
  margin-left: auto;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

@media (max-width: 768px) {
  .hero-section {
    padding: 56px 16px 48px;
    margin: -24px -16px 0;
  }

  .content-section {
    padding: 28px 16px 34px;
  }

  .sections-bar {
    grid-template-columns: 1fr;
  }

  .posts-section {
    padding: 20px;
  }
}
</style>
