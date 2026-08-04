<template>
  <div class="section-container">
    <div class="section-header">
      <el-button :icon="ArrowLeft" text @click="$router.back()">返回</el-button>
      <h1>{{ sectionName }}</h1>
    </div>
    
    <div class="content-section">
      <div class="posts-section">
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
      
      <div class="fab-button">
        <el-button type="primary" circle size="large" @click="$router.push('/forum/post/create')">
          <el-icon><Plus /></el-icon>
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowLeft, View, ChatDotRound, Star, Plus } from '@element-plus/icons-vue'
import { getSectionPosts } from '../api/forum'
import { formatDateTime } from '../utils/format'

const route = useRoute()
const loading = ref(false)
const posts = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const sectionName = computed(() => {
  const sectionMap = {
    '1': '学习交流',
    '2': '生活分享',
    '3': '情感树洞',
    '4': '兴趣爱好',
    '5': '求职招聘'
  }
  return sectionMap[route.params.sectionId] || '板块'
})

async function fetchPosts() {
  loading.value = true
  try {
    const res = await getSectionPosts(route.params.sectionId, currentPage.value, pageSize.value)
    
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
  fetchPosts()
})
</script>

<style scoped>
.section-container {
  min-height: 100vh;
  background: #f5f5f7;
}

.section-header {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px 20px 0;
  display: flex;
  align-items: center;
  gap: 16px;
}

.section-header h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  color: #1d1d1f;
}

.content-section {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px 20px 40px;
  position: relative;
}

.posts-section {
  background: #fff;
  border-radius: 16px;
  padding: 30px;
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

.fab-button {
  position: fixed;
  right: 40px;
  bottom: 40px;
  z-index: 100;
}

@media (max-width: 768px) {
  .content-section {
    padding: 20px 16px 34px;
  }

  .posts-section {
    padding: 20px;
  }
  
  .fab-button {
    right: 20px;
    bottom: 20px;
  }
}
</style>
