<template>
  <div class="post-card">
    <div class="post-card-inner" @click="goToDetail">
      <div class="post-header">
        <el-tag :type="post.type === 'LOST' ? 'danger' : 'success'" size="small" class="type-tag">
          {{ post.type === 'LOST' ? '失物' : '拾物' }}
        </el-tag>
        <el-tag size="small" type="info" class="category-tag">{{ post.category }}</el-tag>
        <span v-if="post.reward" class="reward-badge">
          ¥{{ post.reward }}
        </span>
      </div>

      <h3 class="post-title">{{ post.itemName }}</h3>

      <p class="post-description">{{ post.description }}</p>

      <div class="post-meta">
        <span class="meta-item">
          <el-icon><Location /></el-icon>
          {{ post.location }}
        </span>
        <span class="meta-item">
          <el-icon><Clock /></el-icon>
          {{ formatTime(post.createdAt) }}
        </span>
      </div>

      <div v-if="post.status === 'RESOLVED'" class="resolved-tag">
        <el-tag type="info" size="small">已解决</el-tag>
      </div>
    </div>

    <div v-if="post.type === 'FOUND' && post.status !== 'RESOLVED'" class="post-footer" @click.stop="openContactDialog">
      <el-button type="primary" size="small" class="contact-btn">
        联系拾物者
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Location, Clock } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { formatTime } from '../utils/format'

const props = defineProps({
  post: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['open-contact'])

const router = useRouter()
const userStore = useUserStore()

function goToDetail() {
  router.push(`/posts/${props.post.id}`)
}

function openContactDialog() {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  emit('open-contact', props.post)
}
</script>

<style scoped>
.post-card {
  cursor: pointer;
  border-radius: var(--apple-radius, 18px);
  background: var(--bg-card, #fff);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: all 0.3s cubic-bezier(0.25, 0.1, 0.25, 1);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.post-card:hover {
  transform: scale(1.02);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.1);
}

.post-card-inner {
  padding: 24px;
  flex: 1;
}

.post-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 14px;
}

.type-tag,
.category-tag {
  font-size: 12px;
  font-weight: 500;
}

.reward-badge {
  margin-left: auto;
  color: var(--warning, #FF9F0A);
  font-size: 15px;
  font-weight: 600;
}

.post-title {
  margin: 0 0 10px;
  font-size: 19px;
  font-weight: 600;
  color: var(--text-title, #1D1D1F);
  letter-spacing: -0.01em;
  line-height: 1.3;
}

.post-description {
  margin: 0 0 16px;
  color: var(--text-secondary, #6E6E73);
  font-size: 14px;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.post-meta {
  display: flex;
  gap: 16px;
  color: var(--text-secondary, #6E6E73);
  font-size: 13px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.resolved-tag {
  margin-top: 12px;
}

.post-footer {
  padding: 0 24px 20px;
  margin-top: auto;
}

.contact-btn {
  width: 100%;
  border-radius: 10px;
}
</style>