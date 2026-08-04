<template>
  <div class="detail-container">
    <div v-loading="loading" class="detail-content">
      <el-empty v-if="!loading && !post" description="帖子不存在" />
      <div v-else class="detail-wrapper">
        <div class="detail-header">
          <el-button :icon="ArrowLeft" text @click="$router.back()">返回</el-button>
        </div>
        
        <div class="detail-main">
          <div class="post-content">
            <h1 class="post-title">{{ post.title }}</h1>
            <div class="post-meta-bar">
              <span class="post-author">{{ post.userName || '楼主' }}</span>
              <span class="post-time">{{ formatDateTime(post.createdAt) }}</span>
              <div class="post-stats">
                <el-icon><View /></el-icon> {{ post.viewCount }}
                <el-icon><ChatDotRound /></el-icon> {{ post.replyCount }}
              </div>
            </div>
            
            <div class="post-body">{{ post.content }}</div>
            
            <div class="post-actions">
              <el-button :type="isLiked ? 'primary' : 'default'" @click="handleLike">
                <el-icon><Star /></el-icon> {{ isLiked ? '已点赞' : '点赞' }} ({{ post.likeCount }})
              </el-button>
              <el-button :type="isFavorited ? 'danger' : 'default'" @click="handleFavorite">
                <el-icon><Collection /></el-icon> {{ isFavorited ? '已收藏' : '收藏' }}
              </el-button>
              <el-button>
                <el-icon><Share /></el-icon> 分享
              </el-button>
            </div>
          </div>
          
          <div class="replies-section">
            <h2 class="section-title">回复 ({{ replies.length }})</h2>
            
            <div class="reply-form">
              <el-input
                v-model="replyContent"
                type="textarea"
                :rows="3"
                placeholder="写下你的回复..."
              />
              <el-button type="primary" style="margin-top: 12px" @click="handleReply">发表回复</el-button>
            </div>
            
            <div class="replies-list">
              <div v-for="reply in replies" :key="reply.id" class="reply-item">
                <div class="reply-header">
                  <span class="reply-author">{{ reply.userName || '用户' }}</span>
                  <span class="reply-time">{{ formatDateTime(reply.createdAt) }}</span>
                </div>
                <div class="reply-content">{{ reply.content }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowLeft, Star, Collection, Share, View, ChatDotRound } from '@element-plus/icons-vue'
import { getPostDetail, getReplies, likePost, unlikePost, favoritePost, unfavoritePost, createReply } from '../api/forum'
import { ElMessage } from 'element-plus'
import { formatDateTime } from '../utils/format'

const route = useRoute()
const loading = ref(false)
const post = ref(null)
const replies = ref([])
const replyContent = ref('')
const isLiked = ref(false)
const isFavorited = ref(false)

async function fetchDetail() {
  loading.value = true
  try {
    const [postRes, repliesRes] = await Promise.all([
      getPostDetail(route.params.id),
      getReplies(route.params.id)
    ])
    post.value = postRes.data
    replies.value = Array.isArray(repliesRes.data) ? repliesRes.data : []
  } catch (err) {
    ElMessage.error('获取帖子详情失败')
  } finally {
    loading.value = false
  }
}

async function handleLike() {
  try {
    if (isLiked.value) {
      await unlikePost(route.params.id)
      isLiked.value = false
      post.value.likeCount--
    } else {
      await likePost(route.params.id)
      isLiked.value = true
      post.value.likeCount++
    }
  } catch (err) {
    ElMessage.error('操作失败')
  }
}

async function handleFavorite() {
  try {
    if (isFavorited.value) {
      await unfavoritePost(route.params.id)
      isFavorited.value = false
    } else {
      await favoritePost(route.params.id)
      isFavorited.value = true
    }
    ElMessage.success(isFavorited.value ? '收藏成功' : '已取消收藏')
  } catch (err) {
    ElMessage.error('操作失败')
  }
}

async function handleReply() {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  try {
    await createReply(route.params.id, { content: replyContent.value })
    ElMessage.success('回复成功')
    replyContent.value = ''
    const repliesRes = await getReplies(route.params.id)
    replies.value = Array.isArray(repliesRes.data) ? repliesRes.data : []
    if (post.value) {
      post.value.replyCount = (post.value.replyCount || 0) + 1
    }
  } catch (err) {
    ElMessage.error('回复失败')
  }
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped>
.detail-container {
  min-height: 100vh;
  background: #f5f5f7;
}

.detail-content {
  max-width: 900px;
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
  padding: 30px;
}

.post-content {
  padding-bottom: 30px;
  border-bottom: 1px solid #f5f5f7;
}

.post-title {
  margin: 0 0 16px;
  font-size: 26px;
  font-weight: 700;
  color: #1d1d1f;
  line-height: 1.3;
}

.post-meta-bar {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f5f5f7;
  font-size: 14px;
  color: #86868b;
}

.post-stats {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-left: auto;
}

.post-stats .el-icon {
  margin-right: 4px;
}

.post-body {
  font-size: 16px;
  line-height: 1.8;
  color: #1d1d1f;
  white-space: pre-wrap;
}

.post-actions {
  display: flex;
  gap: 12px;
  margin-top: 24px;
}

.replies-section {
  padding-top: 30px;
}

.section-title {
  margin: 0 0 20px;
  font-size: 18px;
  font-weight: 600;
  color: #1d1d1f;
}

.reply-form {
  margin-bottom: 30px;
}

.replies-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.reply-item {
  padding: 16px;
  background: #f5f5f7;
  border-radius: 12px;
}

.reply-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 10px;
}

.reply-author {
  font-weight: 600;
  color: #1d1d1f;
}

.reply-time {
  font-size: 13px;
  color: #86868b;
}

.reply-content {
  font-size: 15px;
  line-height: 1.6;
  color: #1d1d1f;
}

@media (max-width: 768px) {
  .detail-main {
    padding: 20px;
  }
  
  .post-title {
    font-size: 22px;
  }
  
  .post-meta-bar {
    flex-wrap: wrap;
  }
  
  .post-stats {
    margin-left: 0;
  }
}
</style>
