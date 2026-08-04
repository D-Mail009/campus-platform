<template>
  <div class="my-notifications-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <h2>我的通知</h2>
        </div>
      </template>

      <div v-loading="loading">
        <el-empty v-if="!loading && notifications.length === 0" description="暂无通知" />

        <div v-else class="notification-list">
          <div
            v-for="item in notifications"
            :key="item.id"
            class="notification-item"
            :class="{ unread: !item.isRead }"
            @click="handleRead(item)"
          >
            <div class="notification-header">
              <div class="notification-title">
                <el-badge v-if="!item.isRead" is-dot class="unread-dot">
                  <span>{{ item.title }}</span>
                </el-badge>
                <span v-else>{{ item.title }}</span>
              </div>
              <el-tag :type="typeTagType(item.type)" size="small">
                {{ typeLabel(item.type) }}
              </el-tag>
            </div>
            <div class="notification-content">{{ item.content }}</div>
            <div class="notification-time">{{ formatTime(item.createdAt) }}</div>
          </div>
        </div>
      </div>

      <div class="back-link">
        <router-link to="/profile">
          <el-button text type="primary">返回个人中心</el-button>
        </router-link>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useNotificationStore } from '../stores/notification'

const notificationStore = useNotificationStore()
const loading = ref(false)
const notifications = ref([])

function typeTagType(type) {
  const map = {
    COMMENT: '',
    REPLY: 'success',
    SYSTEM: 'warning',
    CREDIT: 'danger',
    SECOND_HAND_CONTACT: 'primary',
    LOST_REMINDER: 'warning',
    ITEM_MATCH: 'primary',
    HIGH_MATCH: 'danger',
    MATCH: 'success',
    CONTACT_REQUEST: 'warning',
    CONTACT_ACCEPTED: 'success',
    CONTACT_REJECTED: 'danger'
  }
  return map[type] || 'info'
}

function typeLabel(type) {
  const map = {
    COMMENT: '评论',
    REPLY: '回复',
    SYSTEM: '系统',
    CREDIT: '积分',
    SECOND_HAND_CONTACT: '商品',
    LOST_REMINDER: '失物提醒',
    ITEM_MATCH: '物品匹配',
    HIGH_MATCH: '高匹配度',
    MATCH: '智能匹配',
    CONTACT_REQUEST: '联系请求',
    CONTACT_ACCEPTED: '联系通过',
    CONTACT_REJECTED: '联系拒绝'
  }
  return map[type] || type
}

function formatTime(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return d.toLocaleString('zh-CN')
}

async function handleRead(item) {
  if (!item.isRead) {
    try {
      await notificationStore.markAsRead(item.id)
      item.isRead = true
    } catch (err) {
      // handled by interceptor
    }
  }
}

async function fetchNotifications() {
  loading.value = true
  try {
    const data = await notificationStore.fetchNotifications()
    notifications.value = data || []
  } catch (err) {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchNotifications()
})
</script>

<style scoped>
.my-notifications-container {
  max-width: 800px;
  margin: 40px auto;
  padding: 0 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 20px;
}

.notification-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notification-item {
  padding: 12px 16px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.notification-item:hover {
  background-color: #f5f7fa;
}

.notification-item.unread {
  background-color: var(--primary-light, #EBF1FF);
  border-color: #97C0FF;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.notification-title {
  font-weight: 500;
  font-size: 15px;
}

.notification-content {
  color: var(--text-body, #374151);
  font-size: 14px;
  margin-bottom: 6px;
}

.notification-time {
  color: var(--text-secondary, #6B7280);
  font-size: 12px;
}

.back-link {
  margin-top: 16px;
  text-align: center;
}
</style>
