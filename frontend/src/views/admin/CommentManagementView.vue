<template>
  <div class="comment-mgmt-container">
    <el-card shadow="hover">
      <template #header><h2>评论管理</h2></template>

      <el-row :gutter="16" style="margin-bottom: 16px;">
        <el-col :span="8">
          <el-input v-model="keyword" placeholder="搜索评论内容" clearable @clear="fetchComments" />
        </el-col>
        <el-col :span="3">
          <el-button type="primary" @click="fetchComments">搜索</el-button>
        </el-col>
      </el-row>

      <div v-loading="loading">
        <el-empty v-if="!loading && comments.length === 0" description="暂无评论" />
        <el-table v-else :data="comments" stripe style="width: 100%">
          <el-table-column prop="userName" label="评论者" width="100" />
          <el-table-column prop="studentId" label="学号" width="120" />
          <el-table-column prop="postTitle" label="关联信息" min-width="120" />
          <el-table-column prop="content" label="评论内容" min-width="200" show-overflow-tooltip />
          <el-table-column label="时间" width="170">
            <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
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
import { getAllComments, deleteComment } from '../../api/admin'

const loading = ref(false)
const comments = ref([])
const keyword = ref('')

function formatTime(d) { return d ? new Date(d).toLocaleString('zh-CN') : '' }

async function fetchComments() {
  loading.value = true
  try {
    const res = await getAllComments({ keyword: keyword.value || undefined })
    comments.value = res.data || []
  } finally { loading.value = false }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该评论吗？', '确认', { type: 'warning' })
    await deleteComment(row.id)
    comments.value = comments.value.filter(c => c.id !== row.id)
    ElMessage.success('已删除')
  } catch (e) { if (e !== 'cancel') { /* interceptor */ } }
}

onMounted(fetchComments)
</script>

<style scoped>
.comment-mgmt-container h2 { margin: 0; font-size: 20px; }
</style>
