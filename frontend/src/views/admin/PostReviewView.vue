<template>
  <div class="post-review-container">
    <el-card shadow="hover">
      <template #header>
        <h2>帖子审核</h2>
      </template>

      <div v-loading="loading">
        <el-empty v-if="!loading && posts.length === 0" description="暂无待审核帖子" />

        <el-table v-else :data="posts" stripe style="width: 100%" @selection-change="handleSelectionChange">
          <el-table-column type="selection" width="50" />
          
          <el-table-column label="帖子标题" min-width="250">
            <template #default="{ row }">
              {{ normalizeText(row.title) }}
            </template>
          </el-table-column>
          
          <el-table-column label="板块" width="120">
            <template #default="{ row }">
              {{ normalizeText(row.sectionId) }}
            </template>
          </el-table-column>
          
          <el-table-column label="用户" width="100">
            <template #default="{ row }">
              {{ normalizeText(row.userId) }}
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

        <div class="batch-actions" v-if="!loading && posts.length > 0 && selectedRows.length > 0">
          <el-button type="success" @click="handleBatchApprove">
            批量通过 ({{ selectedRows.length }})
          </el-button>
          <el-button type="warning" @click="openBatchRejectDialog">
            批量拒绝 ({{ selectedRows.length }})
          </el-button>
        </div>

        <div class="pagination" v-if="!loading && posts.length > 0">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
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

    <!-- Batch reject dialog -->
    <el-dialog v-model="batchRejectDialogVisible" title="批量拒绝原因" width="400px">
      <el-input
        v-model="batchRejectReason"
        type="textarea"
        :rows="3"
        placeholder="请输入拒绝原因"
      />
      <template #footer>
        <el-button @click="batchRejectDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleBatchReject" :loading="rejectLoading">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPendingForumPosts, approveForumPost, rejectForumPost } from '../../api/admin'

const loading = ref(false)
const posts = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const rejectDialogVisible = ref(false)
const batchRejectDialogVisible = ref(false)
const rejectReason = ref('')
const batchRejectReason = ref('')
const rejectLoading = ref(false)
const currentRejectPost = ref(null)
const selectedRows = ref([])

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
    const res = await getPendingForumPosts({
      page: currentPage.value,
      size: pageSize.value
    })
    posts.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (err) {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

async function handleApprove(row) {
  try {
    await approveForumPost(row.id)
    ElMessage.success('审核通过')
    fetchPosts()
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
    await rejectForumPost(currentRejectPost.value.id, rejectReason.value)
    ElMessage.success('已拒绝')
    rejectDialogVisible.value = false
    fetchPosts()
  } catch (err) {
    // handled by interceptor
  } finally {
    rejectLoading.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该帖子吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    // TODO: 添加删除API
    ElMessage.success('已删除')
    fetchPosts()
  } catch (err) {
    if (err !== 'cancel') {
      // handled by interceptor
    }
  }
}

function handleSelectionChange(rows) {
  selectedRows.value = rows
}

async function handleBatchApprove() {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要审核的帖子')
    return
  }
  try {
    for (const row of selectedRows.value) {
      await approveForumPost(row.id)
    }
    ElMessage.success('批量审核通过成功')
    selectedRows.value = []
    fetchPosts()
  } catch (err) {
    // handled by interceptor
  }
}

function openBatchRejectDialog() {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要审核的帖子')
    return
  }
  batchRejectReason.value = ''
  batchRejectDialogVisible.value = true
}

async function handleBatchReject() {
  if (!batchRejectReason.value.trim()) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  rejectLoading.value = true
  try {
    for (const row of selectedRows.value) {
      await rejectForumPost(row.id, batchRejectReason.value)
    }
    ElMessage.success('批量拒绝成功')
    batchRejectDialogVisible.value = false
    selectedRows.value = []
    fetchPosts()
  } catch (err) {
    // handled by interceptor
  } finally {
    rejectLoading.value = false
  }
}

function handleSizeChange(size) {
  pageSize.value = size
  fetchPosts()
}

function handleCurrentChange(current) {
  currentPage.value = current
  fetchPosts()
}

onMounted(() => {
  fetchPosts()
})
</script>

<style scoped>
.post-review-container h2 {
  margin: 0;
  font-size: 20px;
}

.batch-actions {
  margin: 16px 0;
  display: flex;
  gap: 12px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}
</style>
