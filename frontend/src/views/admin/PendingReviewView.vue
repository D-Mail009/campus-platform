<template>
  <div class="pending-review-container">
    <el-card shadow="hover">
      <template #header>
        <h2>待审核信息</h2>
      </template>

      <div v-loading="loading">
        <el-empty v-if="!loading && posts.length === 0" description="暂无待审核信息" />

        <el-table v-else :data="posts" stripe style="width: 100%">
          <el-table-column label="类型" width="80">
            <template #default="{ row }">
              <el-tag :type="row.type === 'LOST' ? 'danger' : 'success'" size="small">
                {{ row.type === 'LOST' ? '失物' : '拾物' }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="物品名称" min-width="140">
            <template #default="{ row }">
              {{ normalizeText(row.itemName) }}
            </template>
          </el-table-column>
          <el-table-column label="类别" width="140">
            <template #default="{ row }">
              {{ normalizeText(row.category) }}
            </template>
          </el-table-column>
          <el-table-column label="地点" min-width="140">
            <template #default="{ row }">
              {{ normalizeText(row.location) }}
            </template>
          </el-table-column>

          <el-table-column label="发布者" width="100">
            <template #default="{ row }">
              {{ row.publisherName || '-' }}
            </template>
          </el-table-column>

          <el-table-column label="提交时间" width="170">
            <template #default="{ row }">
              {{ formatTime(row.createdAt) }}
            </template>
          </el-table-column>

          <el-table-column label="操作" width="220" fixed="right">
            <template #default="{ row }">
              <el-button type="success" size="small" @click="handleApprove(row)">通过</el-button>
              <el-button type="warning" size="small" @click="openRejectDialog(row)">拒绝</el-button>
              <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <!-- Reject dialog -->
    <el-dialog v-model="rejectDialogVisible" title="拒绝原因" width="400px">
      <el-input
        v-model="rejectReason"
        type="textarea"
        :rows="3"
        placeholder="请输入拒绝原因"
      />
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleReject" :loading="rejectLoading">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPendingLostFoundPosts, approveLostFoundPost, rejectLostFoundPost, deleteLostFoundPost } from '../../api/admin'

const loading = ref(false)
const posts = ref([])
const rejectDialogVisible = ref(false)
const rejectReason = ref('')
const rejectLoading = ref(false)
const currentRejectPost = ref(null)

function formatTime(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN')
}

function normalizeText(value) {
  const text = (value ?? '').toString()
  if (!text) return '-'
  return text
}

async function fetchPosts() {
  loading.value = true
  try {
    const res = await getPendingLostFoundPosts()
    posts.value = res.data || []
  } catch (err) {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

async function handleApprove(row) {
  try {
    await approveLostFoundPost(row.id)
    ElMessage.success('审核通过')
    posts.value = posts.value.filter(p => p.id !== row.id)
  } catch (err) {
    // handled by interceptor
  }
}

function openRejectDialog(row) {
  currentRejectPost.value = row
  rejectReason.value = ''
  rejectDialogVisible.value = true
}

async function handleReject() {
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  rejectLoading.value = true
  try {
    await rejectLostFoundPost(currentRejectPost.value.id, rejectReason.value)
    ElMessage.success('已拒绝')
    posts.value = posts.value.filter(p => p.id !== currentRejectPost.value.id)
    rejectDialogVisible.value = false
  } catch (err) {
    // handled by interceptor
  } finally {
    rejectLoading.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该信息吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteLostFoundPost(row.id)
    ElMessage.success('已删除')
    posts.value = posts.value.filter(p => p.id !== row.id)
  } catch (err) {
    if (err !== 'cancel') {
      // handled by interceptor
    }
  }
}

onMounted(() => {
  fetchPosts()
})
</script>

<style scoped>
.pending-review-container h2 {
  margin: 0;
  font-size: 20px;
}
</style>
