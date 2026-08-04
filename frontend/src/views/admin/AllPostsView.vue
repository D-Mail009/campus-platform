<template>
  <div class="all-posts-container">
    <el-card shadow="hover">
      <template #header><h2>所有信息管理</h2></template>

      <!-- Filters -->
      <el-row :gutter="16" style="margin-bottom: 16px;">
        <el-col :span="5">
          <el-select v-model="filters.type" placeholder="类型" clearable @change="fetchPosts">
            <el-option label="失物" value="LOST" />
            <el-option label="拾物" value="FOUND" />
          </el-select>
        </el-col>
        <el-col :span="5">
          <el-select v-model="filters.status" placeholder="状态" clearable @change="fetchPosts">
            <el-option label="待审核" value="PENDING" />
            <el-option label="已发布" value="PUBLISHED" />
            <el-option label="已解决" value="RESOLVED" />
            <el-option label="已拒绝" value="REJECTED" />
          </el-select>
        </el-col>
        <el-col :span="5">
          <el-input v-model="filters.category" placeholder="类别" clearable @clear="fetchPosts" />
        </el-col>
        <el-col :span="6">
          <el-input v-model="filters.keyword" placeholder="搜索关键词" clearable @clear="fetchPosts" />
        </el-col>
        <el-col :span="3">
          <el-button type="primary" @click="fetchPosts">搜索</el-button>
        </el-col>
      </el-row>

      <div v-loading="loading">
        <el-empty v-if="!loading && posts.length === 0" description="暂无数据" />
        <el-table v-else :data="posts" stripe style="width: 100%">
          <el-table-column label="类型" width="80">
            <template #default="{ row }">
              <el-tag :type="row.type === 'LOST' ? 'danger' : 'success'" size="small">
                {{ row.type === 'LOST' ? '失物' : '拾物' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="itemName" label="物品名称" min-width="120" />
          <el-table-column prop="category" label="类别" width="100" />
          <el-table-column prop="location" label="地点" min-width="120" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="statusTagType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="时间" width="170">
            <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="240" fixed="right">
            <template #default="{ row }">
              <el-dropdown trigger="click" @command="(cmd) => handleStatusChange(row, cmd)">
                <el-button size="small" type="primary">修改状态</el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="PENDING">待审核</el-dropdown-item>
                    <el-dropdown-item command="PUBLISHED">已发布</el-dropdown-item>
                    <el-dropdown-item command="RESOLVED">已解决</el-dropdown-item>
                    <el-dropdown-item command="REJECTED">已拒绝</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
              <el-button size="small" type="danger" @click="handleDelete(row)" style="margin-left: 8px;">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAllPosts, updatePostStatus, deleteLostFoundPost } from '../../api/admin'

const loading = ref(false)
const posts = ref([])
const filters = ref({ type: '', status: '', category: '', keyword: '' })

const statusMap = { PENDING: '待审核', PUBLISHED: '已发布', RESOLVED: '已解决', REJECTED: '已拒绝' }
const statusTagMap = { PENDING: 'warning', PUBLISHED: 'success', RESOLVED: 'info', REJECTED: 'danger' }
function statusLabel(s) { return statusMap[s] || s }
function statusTagType(s) { return statusTagMap[s] || '' }
function formatTime(d) { return d ? new Date(d).toLocaleString('zh-CN') : '' }

async function fetchPosts() {
  loading.value = true
  try {
    const res = await getAllPosts(filters.value)
    posts.value = res.data || []
  } finally { loading.value = false }
}

async function handleStatusChange(row, status) {
  if (row.status === status) return
  try {
    await updatePostStatus(row.id, status)
    row.status = status
    ElMessage.success('状态已更新')
  } catch (e) { /* interceptor */ }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该信息吗？', '确认', { type: 'warning' })
    await deleteLostFoundPost(row.id)
    posts.value = posts.value.filter(p => p.id !== row.id)
    ElMessage.success('已删除')
  } catch (e) { if (e !== 'cancel') { /* interceptor */ } }
}

onMounted(fetchPosts)
</script>

<style scoped>
.all-posts-container h2 { margin: 0; font-size: 20px; }
</style>
