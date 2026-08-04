<template>
  <nav class="navbar">
    <div class="navbar-left">
      <router-link to="/" class="nav-item app-title">
        <svg class="apple-icon" viewBox="0 0 24 24" width="18" height="18" fill="currentColor">
          <path d="M12 2L2 7l10 5 10-5-10-5zM2 17l10 5 10-5M2 12l10 5 10-5"/>
        </svg>
        校园生活服务系统
      </router-link>
      
      <router-link to="/" class="nav-item">失物招领</router-link>
      <router-link to="/recognition" class="nav-item">智能识别</router-link>
      <router-link to="/hotspot" class="nav-item">热点统计</router-link>
      <router-link to="/second-hand" class="nav-item">二手市场</router-link>
      <router-link to="/activity" class="nav-item">活动管理</router-link>
      <router-link to="/forum" class="nav-item">校园论坛</router-link>
    </div>

    <div class="navbar-right">
      <template v-if="userStore.isLoggedIn">
        <router-link to="/my-notifications" class="nav-item notification-item">
          <el-badge :value="notificationStore.unreadCount" :hidden="notificationStore.unreadCount === 0">
            <el-icon :size="18"><Bell /></el-icon>
          </el-badge>
        </router-link>

        <el-dropdown trigger="click">
          <span class="nav-item user-item">
            {{ userStore.user?.name || '用户' }}
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="$router.push('/profile')">个人中心</el-dropdown-item>
              <el-dropdown-item @click="$router.push('/my-posts')">我的发布</el-dropdown-item>
              <el-dropdown-item @click="$router.push('/my-comments')">我的留言</el-dropdown-item>
              <el-dropdown-item v-if="userStore.isAdmin" @click="$router.push('/admin/pending')">管理后台</el-dropdown-item>
              <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </template>

      <template v-else>
        <router-link to="/login" class="nav-item">登录</router-link>
        <router-link to="/register" class="nav-item">注册</router-link>
      </template>
    </div>
  </nav>
</template>

<script setup>
import { onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { Bell } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { useNotificationStore } from '../stores/notification'

const router = useRouter()
const userStore = useUserStore()
const notificationStore = useNotificationStore()

const POLL_INTERVAL = 30000
let pollTimer = null

function startPolling() {
  stopPolling()
  if (userStore.isLoggedIn) {
    notificationStore.fetchUnreadCount()
    pollTimer = setInterval(() => {
      if (userStore.isLoggedIn) {
        notificationStore.fetchUnreadCount()
      }
    }, POLL_INTERVAL)
  }
}

function stopPolling() {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
}

async function handleLogout() {
  stopPolling()
  notificationStore.$reset()
  await userStore.logout()
  router.push('/login')
}

onMounted(() => {
  startPolling()
})

onUnmounted(() => {
  stopPolling()
})
</script>

<style scoped>
.navbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 22px;
  height: 48px;
  background: rgba(29, 29, 31, 0.9);
  backdrop-filter: saturate(180%) blur(20px);
  -webkit-backdrop-filter: saturate(180%) blur(20px);
  border-bottom: none;
  position: sticky;
  top: 0;
  z-index: 1000;
}

.navbar-left,
.navbar-right {
  display: flex;
  align-items: center;
  gap: 4px;
}

.nav-item {
  color: rgba(255, 255, 255, 0.8);
  text-decoration: none;
  font-size: 14px;
  letter-spacing: 0.01em;
  height: 48px;
  line-height: 48px;
  padding: 0 16px;
  transition: color 0.3s cubic-bezier(0.25, 0.1, 0.25, 1);
  cursor: pointer;
}

.nav-item:hover {
  color: #fff;
}

.nav-item.router-link-active {
  color: #fff;
  font-weight: 500;
}

.app-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #f5f5f7;
  letter-spacing: -0.01em;
  padding-right: 20px;
}

.apple-icon {
  opacity: 0.9;
}

.user-item {
  margin-left: 4px;
}

.notification-item {
  display: flex;
  align-items: center;
}
</style>
