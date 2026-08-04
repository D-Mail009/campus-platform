<template>
  <el-container class="admin-layout">
    <el-aside width="200px" class="admin-aside">
      <div class="admin-logo">
        <h3>管理后台</h3>
      </div>
      <el-menu
        :default-active="activeMenu"
        @select="handleMenuClick"
        class="admin-menu"
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><PieChart /></el-icon>
          <span>数据统计</span>
        </el-menu-item>
        <el-menu-item index="/admin/pending">
          <el-icon><Document /></el-icon>
          <span>待审核信息</span>
        </el-menu-item>
        <el-menu-item index="/admin/second-hand-review">
          <el-icon><Goods /></el-icon>
          <span>二手物品审核</span>
        </el-menu-item>
        <el-menu-item index="/admin/activity">
          <el-icon><Calendar /></el-icon>
          <span>活动管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/post-review">
          <el-icon><Document /></el-icon>
          <span>帖子审核</span>
        </el-menu-item>
        <el-menu-item index="/admin/all-posts">
          <el-icon><List /></el-icon>
          <span>所有信息</span>
        </el-menu-item>
        <el-menu-item index="/admin/comments">
          <el-icon><ChatDotRound /></el-icon>
          <span>评论管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/matching">
          <el-icon><Connection /></el-icon>
          <span>智能匹配</span>
        </el-menu-item>
        <el-menu-item index="/admin/categories">
          <el-icon><PieChart /></el-icon>
          <span>分类统计</span>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/announcements">
          <el-icon><Bell /></el-icon>
          <span>发布公告</span>
        </el-menu-item>
      </el-menu>
      <div class="admin-back">
        <router-link to="/">
          <el-button text type="primary">返回首页</el-button>
        </router-link>
      </div>
    </el-aside>
    <el-main class="admin-main">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { PieChart, Document, Goods, Calendar, List, ChatDotRound, Connection, User, Bell } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const activeMenu = computed(() => route.path)

const handleMenuClick = (index) => {
  router.push(index)
}
</script>

<style scoped>
.admin-layout {
  height: 100vh;
}

.admin-aside {
  background-color: rgba(29, 29, 31, 0.98);
  backdrop-filter: saturate(180%) blur(20px);
  display: flex;
  flex-direction: column;
}

.admin-logo {
  padding: 20px;
  text-align: center;
  color: #F5F5F7;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.admin-logo h3 {
  margin: 0;
  font-size: 17px;
  font-weight: 600;
  letter-spacing: -0.01em;
}

.admin-menu {
  border-right: none;
  background-color: transparent;
  flex: 1;
}

.admin-menu .el-menu-item {
  color: rgba(255, 255, 255, 0.6);
  font-size: 14px;
  border-radius: 8px;
  margin: 2px 8px;
  transition: all 0.25s cubic-bezier(0.25, 0.1, 0.25, 1);
}

.admin-menu .el-menu-item:hover {
  background-color: rgba(255, 255, 255, 0.08);
  color: #F5F5F7;
}

.admin-menu .el-menu-item.is-active {
  background-color: rgba(0, 113, 227, 0.25);
  color: #2997FF;
}

.admin-back {
  padding: 16px;
  text-align: center;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
}

.admin-back :deep(.el-button) {
  color: rgba(255, 255, 255, 0.6);
}

.admin-main {
  background-color: var(--bg-page, #F5F5F7);
  padding: 28px;
}
</style>
