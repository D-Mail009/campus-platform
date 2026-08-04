<template>
  <div class="activity-management-container">
    <el-card shadow="hover">
      <template #header>
        <div class="header-content">
          <h2>活动管理</h2>
          <div class="header-actions">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索活动标题"
              style="width: 200px; margin-right: 12px;"
              clearable
              @clear="handleSearch"
              @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-select v-model="statusFilter" placeholder="活动状态" style="width: 140px; margin-right: 12px;" clearable @change="handleSearch">
              <el-option label="全部" value="ALL" />
              <el-option label="待审核" value="PENDING" />
              <el-option label="已发布" value="PUBLISHED" />
              <el-option label="进行中" value="ONGOING" />
              <el-option label="已结束" value="ENDED" />
              <el-option label="已取消" value="CANCELLED" />
              <el-option label="已拒绝" value="REJECTED" />
            </el-select>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </div>
        </div>
      </template>

      <div v-loading="loading">
        <el-empty v-if="!loading && activities.length === 0" description="暂无活动数据" />

        <el-table v-else :data="activities" stripe style="width: 100%" @selection-change="handleSelectionChange">
          <el-table-column type="selection" width="50" />

          <el-table-column label="活动标题" min-width="200">
            <template #default="{ row }">
              <span class="activity-title" @click="openDetailDialog(row)">{{ normalizeText(row.title) }}</span>
            </template>
          </el-table-column>

          <el-table-column label="分类" width="120">
            <template #default="{ row }">
              <el-tag size="small">{{ normalizeText(row.category) }}</el-tag>
            </template>
          </el-table-column>

          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>

          <el-table-column label="时间" width="180">
            <template #default="{ row }">
              {{ formatTime(row.startTime) }}
            </template>
          </el-table-column>

          <el-table-column label="地点" min-width="140">
            <template #default="{ row }">
              {{ normalizeText(row.location) }}
            </template>
          </el-table-column>

          <el-table-column label="人数" width="100">
            <template #default="{ row }">
              <span :class="{ 'full-count': row.currentParticipants >= row.maxParticipants }">
                {{ row.currentParticipants }}/{{ row.maxParticipants }}
              </span>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="320" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="openDetailDialog(row)">查看</el-button>
              <el-button v-if="row.status === 'PENDING'" type="success" size="small" @click="handleApprove(row)">通过</el-button>
              <el-button v-if="row.status === 'PENDING'" type="warning" size="small" @click="openRejectDialog(row)">拒绝</el-button>
              <el-button type="info" size="small" @click="openParticipantDialog(row)">人员</el-button>
              <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="batch-actions" v-if="!loading && activities.length > 0 && selectedRows.length > 0">
          <el-button type="success" @click="handleBatchApprove">
            批量通过 ({{ selectedRows.length }})
          </el-button>
          <el-button type="warning" @click="openBatchRejectDialog">
            批量拒绝 ({{ selectedRows.length }})
          </el-button>
        </div>

        <div class="pagination" v-if="!loading && activities.length > 0">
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

    <!-- Activity detail dialog -->
    <el-dialog v-model="detailDialogVisible" title="活动详情" width="600px">
      <div v-if="currentActivity" class="activity-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="活动标题" :span="2">{{ currentActivity.title }}</el-descriptions-item>
          <el-descriptions-item label="分类">{{ currentActivity.category }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(currentActivity.status)">{{ getStatusText(currentActivity.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ formatTime(currentActivity.startTime) }}</el-descriptions-item>
          <el-descriptions-item label="结束时间">{{ formatTime(currentActivity.endTime) }}</el-descriptions-item>
          <el-descriptions-item label="活动地点" :span="2">{{ currentActivity.location }}</el-descriptions-item>
          <el-descriptions-item label="报名人数">{{ currentActivity.currentParticipants }} / {{ currentActivity.maxParticipants }}</el-descriptions-item>
          <el-descriptions-item label="报名截止">{{ formatTime(currentActivity.registrationDeadline) }}</el-descriptions-item>
          <el-descriptions-item label="联系方式" :span="2">{{ currentActivity.contactPhone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="签到码" v-if="currentActivity.checkInCode">
            <el-tag type="warning" size="large">{{ currentActivity.checkInCode }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="活动描述" :span="2">
            <div class="description-text">{{ currentActivity.description }}</div>
          </el-descriptions-item>
        </el-descriptions>
        <div v-if="currentActivity.images" class="activity-images">
          <span class="images-label">活动图片：</span>
          <el-image
            v-for="(img, idx) in currentActivity.images.split(',')"
            :key="idx"
            :src="getImageUrl(img)"
            :preview-src-list="currentActivity.images.split(',').map(getImageUrl)"
            fit="cover"
            class="activity-image"
          />
        </div>
      </div>
      <template #footer v-if="currentActivity && currentActivity.status === 'PENDING'">
        <el-button @click="detailDialogVisible = false">取消</el-button>
        <el-button type="success" @click="handleApprove(currentActivity)">通过</el-button>
        <el-button type="warning" @click="openRejectDialog(currentActivity)">拒绝</el-button>
      </template>
    </el-dialog>

    <!-- Participant management dialog -->
    <el-dialog v-model="participantDialogVisible" title="参与人员管理" width="800px">
      <div v-if="currentActivity" class="participant-section">
        <div class="participant-header">
          <div class="participant-stats">
            <span>活动：{{ currentActivity.title }}</span>
            <span class="stats-divider">|</span>
            <span>已报名：{{ participants.length }} / {{ currentActivity.maxParticipants }}</span>
            <span v-if="currentActivity.checkInCode" class="stats-divider">|</span>
            <span v-if="currentActivity.checkInCode">签到码：<el-tag type="warning">{{ currentActivity.checkInCode }}</el-tag></span>
          </div>
          <el-button type="primary" size="small" @click="openAddParticipantDialog">
            <el-icon><Plus /></el-icon> 添加人员
          </el-button>
        </div>

        <el-table :data="participants" stripe style="width: 100%; margin-top: 16px;" max-height="400">
          <el-table-column prop="studentId" label="学号" width="120" />
          <el-table-column prop="userName" label="姓名" width="100" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getParticipantStatusType(row.status)" size="small">
                {{ getParticipantStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="registrationTime" label="报名时间" width="160">
            <template #default="{ row }">
              {{ formatTime(row.registrationTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="checkInTime" label="签到时间" width="160">
            <template #default="{ row }">
              {{ row.checkInTime ? formatTime(row.checkInTime) : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button
                v-if="row.status === 'PENDING'"
                type="success"
                size="small"
                @click="handleApproveRegistration(row)"
              >
                通过
              </el-button>
              <el-button
                v-if="row.status === 'PENDING'"
                type="warning"
                size="small"
                @click="handleRejectRegistration(row)"
              >
                拒绝
              </el-button>
              <el-button
                type="danger"
                size="small"
                @click="handleRemoveParticipant(row)"
                :disabled="row.status === 'ATTENDED'"
              >
                移除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- Add participant dialog -->
      <el-dialog v-model="addParticipantDialogVisible" title="添加参与人员" width="500px" append-to-body>
        <div class="search-user-section">
          <el-input
            v-model="searchUserKeyword"
            placeholder="搜索学号或姓名"
            clearable
            @keyup.enter="handleSearchUser"
            style="margin-bottom: 16px;"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" @click="handleSearchUser">搜索</el-button>
        </div>

        <el-table :data="searchResults" stripe style="width: 100%;" max-height="300" @selection-change="handleUserSelectionChange">
          <el-table-column type="selection" width="55" />
          <el-table-column prop="studentId" label="学号" width="120" />
          <el-table-column prop="name" label="姓名" />
          <el-table-column prop="email" label="邮箱" />
        </el-table>

        <template #footer>
          <el-button @click="addParticipantDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleConfirmAddParticipant" :disabled="selectedUsers.length === 0">
            确认添加 ({{ selectedUsers.length }})
          </el-button>
        </template>
      </el-dialog>
    </el-dialog>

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
import {
  getActivityList,
  getPendingActivities,
  approveActivity,
  rejectActivity,
  approveBatchActivities,
  rejectBatchActivities,
  getActivityParticipants,
  addActivityParticipant,
  removeActivityParticipant,
  searchUsers,
  approveRegistration,
  rejectRegistration,
  deleteActivity
} from '../../api/admin'
import { getImageUrl } from '../../utils/format'

const loading = ref(false)
const activities = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')
const statusFilter = ref('ALL')

const detailDialogVisible = ref(false)
const participantDialogVisible = ref(false)
const addParticipantDialogVisible = ref(false)
const rejectDialogVisible = ref(false)
const batchRejectDialogVisible = ref(false)
const rejectReason = ref('')
const batchRejectReason = ref('')
const rejectLoading = ref(false)

const currentActivity = ref(null)
const participants = ref([])
const selectedRows = ref([])
const selectedUsers = ref([])

const searchUserKeyword = ref('')
const searchResults = ref([])

function formatTime(dateStr) {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = date.getMonth() + 1
  const day = date.getDate()
  const hours = date.getHours().toString().padStart(2, '0')
  const minutes = date.getMinutes().toString().padStart(2, '0')
  const seconds = date.getSeconds().toString().padStart(2, '0')
  return `${year}/${month}/${day} ${hours}:${minutes}:${seconds}`
}

function normalizeText(value) {
  const text = (value ?? '').toString()
  if (!text) return '-'
  return text
}

function getStatusType(status) {
  const map = {
    'PENDING': 'warning',
    'PUBLISHED': 'success',
    'ONGOING': 'primary',
    'ENDED': 'info',
    'CANCELLED': 'danger',
    'REJECTED': 'danger'
  }
  return map[status] || 'info'
}

function getStatusText(status) {
  const map = {
    'PENDING': '待审核',
    'PUBLISHED': '已发布',
    'ONGOING': '进行中',
    'ENDED': '已结束',
    'CANCELLED': '已取消',
    'REJECTED': '已拒绝'
  }
  return map[status] || status
}

function getParticipantStatusType(status) {
  const map = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger',
    'ATTENDED': 'primary',
    'CANCELLED': 'info'
  }
  return map[status] || 'info'
}

function getParticipantStatusText(status) {
  const map = {
    'PENDING': '待审核',
    'APPROVED': '已通过',
    'REJECTED': '已拒绝',
    'ATTENDED': '已签到',
    'CANCELLED': '已取消'
  }
  return map[status] || status
}

async function fetchActivities() {
  loading.value = true
  try {
    const res = await getActivityList({
      page: currentPage.value,
      size: pageSize.value,
      status: statusFilter.value,
      keyword: searchKeyword.value
    })
    activities.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (err) {
    console.error('获取活动列表失败:', err)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  currentPage.value = 1
  fetchActivities()
}

async function openDetailDialog(row) {
  currentActivity.value = row
  detailDialogVisible.value = true
}

async function openParticipantDialog(row) {
  currentActivity.value = row
  participantDialogVisible.value = true
  await fetchParticipants(row.id)
}

async function fetchParticipants(activityId) {
  try {
    const res = await getActivityParticipants(activityId)
    participants.value = res.data || []
  } catch (err) {
    console.error('获取参与人员失败:', err)
  }
}

function openAddParticipantDialog() {
  searchUserKeyword.value = ''
  searchResults.value = []
  selectedUsers.value = []
  addParticipantDialogVisible.value = true
}

async function handleSearchUser() {
  if (!searchUserKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  try {
    const res = await searchUsers(searchUserKeyword.value)
    searchResults.value = res.data || []
  } catch (err) {
    console.error('搜索用户失败:', err)
  }
}

function handleUserSelectionChange(rows) {
  selectedUsers.value = rows
}

async function handleConfirmAddParticipant() {
  if (selectedUsers.value.length === 0) {
    ElMessage.warning('请选择要添加的人员')
    return
  }
  try {
    for (const user of selectedUsers.value) {
      await addActivityParticipant(currentActivity.value.id, user.id)
    }
    ElMessage.success(`成功添加 ${selectedUsers.value.length} 名人员`)
    addParticipantDialogVisible.value = false
    await fetchParticipants(currentActivity.value.id)
    fetchActivities()
  } catch (err) {
    console.error('添加人员失败:', err)
  }
}

async function handleRemoveParticipant(row) {
  try {
    await ElMessageBox.confirm('确定要移除该参与人员吗？', '确认移除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await removeActivityParticipant(currentActivity.value.id, row.userId)
    ElMessage.success('已移除')
    await fetchParticipants(currentActivity.value.id)
    fetchActivities()
  } catch (err) {
    if (err !== 'cancel') {
      console.error('移除人员失败:', err)
    }
  }
}

async function handleApproveRegistration(row) {
  try {
    await approveRegistration(currentActivity.value.id, row.id)
    ElMessage.success('审核通过')
    await fetchParticipants(currentActivity.value.id)
    fetchActivities()
  } catch (err) {
    ElMessage.error(err.message || '审核失败')
  }
}

async function handleRejectRegistration(row) {
  try {
    const { value: reason } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝报名', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputType: 'textarea',
      inputPlaceholder: '请输入拒绝原因'
    })
    if (!reason.trim()) {
      ElMessage.warning('请输入拒绝原因')
      return
    }
    await rejectRegistration(currentActivity.value.id, row.id, reason)
    ElMessage.success('已拒绝')
    await fetchParticipants(currentActivity.value.id)
    fetchActivities()
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error(err.message || '拒绝失败')
    }
  }
}

async function handleApprove(row) {
  try {
    await approveActivity(row.id)
    ElMessage.success('审核通过')
    detailDialogVisible.value = false
    fetchActivities()
  } catch (err) {
    console.error('审核失败:', err)
  }
}

function openRejectDialog(row) {
  currentActivity.value = row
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
    await rejectActivity(currentActivity.value.id, rejectReason.value)
    ElMessage.success('已拒绝')
    rejectDialogVisible.value = false
    detailDialogVisible.value = false
    fetchActivities()
  } catch (err) {
    console.error('拒绝失败:', err)
  } finally {
    rejectLoading.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该活动吗？删除后无法恢复。', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteActivity(row.id)
    ElMessage.success('删除成功')
    fetchActivities()
  } catch (err) {
    if (err !== 'cancel') {
      console.error('删除失败:', err)
    }
  }
}

function handleSelectionChange(rows) {
  selectedRows.value = rows
}

async function handleBatchApprove() {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要审核的活动')
    return
  }
  try {
    const ids = selectedRows.value.map(row => row.id)
    await approveBatchActivities(ids)
    ElMessage.success('批量审核通过成功')
    selectedRows.value = []
    fetchActivities()
  } catch (err) {
    console.error('批量审核失败:', err)
  }
}

function openBatchRejectDialog() {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要审核的活动')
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
    const ids = selectedRows.value.map(row => row.id)
    await rejectBatchActivities(ids, batchRejectReason.value)
    ElMessage.success('批量拒绝成功')
    batchRejectDialogVisible.value = false
    selectedRows.value = []
    fetchActivities()
  } catch (err) {
    console.error('批量拒绝失败:', err)
  } finally {
    rejectLoading.value = false
  }
}

function handleSizeChange(size) {
  pageSize.value = size
  fetchActivities()
}

function handleCurrentChange(current) {
  currentPage.value = current
  fetchActivities()
}

onMounted(() => {
  fetchActivities()
})
</script>

<style scoped>
.activity-management-container h2 {
  margin: 0;
  font-size: 20px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  align-items: center;
}

.activity-title {
  color: #409eff;
  cursor: pointer;
}

.activity-title:hover {
  text-decoration: underline;
}

.full-count {
  color: #f56c6c;
  font-weight: bold;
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

.activity-detail {
  padding: 0 10px;
}

.description-text {
  white-space: pre-wrap;
  word-break: break-word;
}

.activity-images {
  margin-top: 20px;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
}

.images-label {
  font-weight: bold;
}

.activity-image {
  width: 100px;
  height: 100px;
  border-radius: 4px;
}

.participant-section {
  padding: 0 10px;
}

.participant-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.participant-stats {
  color: #606266;
}

.stats-divider {
  margin: 0 10px;
  color: #dcdfe6;
}

.search-user-section {
  display: flex;
  gap: 10px;
  align-items: center;
}
</style>
