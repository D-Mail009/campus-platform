<template>
  <div class="second-hand-review-container">
    <el-card shadow="hover">
      <template #header>
        <h2>二手物品审核</h2>
      </template>

      <div v-loading="loading">
        <el-empty v-if="!loading && items.length === 0" description="暂无待审核二手物品" />

        <el-table v-else :data="items" stripe style="width: 100%">
          <el-table-column label="物品标题" min-width="180">
            <template #default="{ row }">
              {{ normalizeText(row.title) }}
            </template>
          </el-table-column>
          <el-table-column label="分类" width="120">
            <template #default="{ row }">
              {{ normalizeText(row.category) }}
            </template>
          </el-table-column>
          <el-table-column label="价格" width="100">
            <template #default="{ row }">
              ¥{{ row.price }}
            </template>
          </el-table-column>
          <el-table-column label="成色" width="100">
            <template #default="{ row }">
              {{ normalizeText(row.condition) }}
            </template>
          </el-table-column>
          <el-table-column label="交易方式" width="100">
            <template #default="{ row }">
              {{ normalizeText(row.tradeMode) }}
            </template>
          </el-table-column>
          <el-table-column label="交易地点" min-width="140">
            <template #default="{ row }">
              {{ normalizeText(row.location) }}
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

        <div class="pagination" v-if="!loading && items.length > 0">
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPendingSecondHandItems, approveSecondHandItem, rejectSecondHandItem } from '../../api/admin'

const loading = ref(false)
const items = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const rejectDialogVisible = ref(false)
const rejectReason = ref('')
const rejectLoading = ref(false)
const currentRejectItem = ref(null)

function formatTime(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN')
}

function normalizeText(value) {
  const text = (value ?? '').toString()
  if (!text) return '-'
  return text
}

async function fetchItems() {
  loading.value = true
  try {
    const res = await getPendingSecondHandItems({
      page: currentPage.value,
      size: pageSize.value
    })
    items.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (err) {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

async function handleApprove(row) {
  try {
    await approveSecondHandItem(row.id)
    ElMessage.success('审核通过')
    fetchItems()
  } catch (err) {
    // handled by interceptor
  }
}

function openRejectDialog(row) {
  currentRejectItem.value = row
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
    await rejectSecondHandItem(currentRejectItem.value.id, rejectReason.value)
    ElMessage.success('已拒绝')
    rejectDialogVisible.value = false
    fetchItems()
  } catch (err) {
    // handled by interceptor
  } finally {
    rejectLoading.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该物品吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    // TODO: 添加删除API
    ElMessage.success('已删除')
    fetchItems()
  } catch (err) {
    if (err !== 'cancel') {
      // handled by interceptor
    }
  }
}

function handleSizeChange(size) {
  pageSize.value = size
  fetchItems()
}

function handleCurrentChange(current) {
  currentPage.value = current
  fetchItems()
}

onMounted(() => {
  fetchItems()
})
</script>

<style scoped>
.second-hand-review-container h2 {
  margin: 0;
  font-size: 20px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}
</style>
