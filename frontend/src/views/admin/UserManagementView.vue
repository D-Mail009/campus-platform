<template>
  <div class="user-management-container">
    <el-card shadow="hover">
      <template #header>
        <h2>用户管理</h2>
      </template>

      <div v-loading="loading">
        <el-empty v-if="!loading && users.length === 0" description="暂无用户" />

        <el-table v-else :data="users" stripe style="width: 100%">
          <el-table-column prop="studentId" label="学号/工号" width="130" />
          <el-table-column prop="name" label="姓名" width="100" />
          <el-table-column prop="department" label="院系" min-width="120" />
          <el-table-column prop="creditScore" label="信用积分" width="100" />

          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'" size="small">
                {{ row.status === 'ACTIVE' ? '正常' : '已禁用' }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="280" fixed="right">
            <template #default="{ row }">
              <el-button
                v-if="row.status === 'ACTIVE'"
                type="danger"
                size="small"
                @click="handleToggleStatus(row, 'DISABLED')"
              >禁用</el-button>
              <el-button
                v-else
                type="success"
                size="small"
                @click="handleToggleStatus(row, 'ACTIVE')"
              >启用</el-button>
              <el-button type="primary" size="small" @click="openCreditDialog(row)">调整积分</el-button>
              <el-button type="warning" size="small" @click="handleResetPassword(row)">重置密码</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <!-- Credit adjustment dialog -->
    <el-dialog v-model="creditDialogVisible" title="调整信用积分" width="400px">
      <el-form label-width="80px">
        <el-form-item label="用户">
          {{ currentCreditUser?.name }} ({{ currentCreditUser?.studentId }})
        </el-form-item>
        <el-form-item label="当前积分">
          {{ currentCreditUser?.creditScore }}
        </el-form-item>
        <el-form-item label="调整数值">
          <el-input-number v-model="creditDelta" :step="5" />
        </el-form-item>
        <el-form-item label="调整原因">
          <el-input v-model="creditReason" type="textarea" :rows="2" placeholder="请输入调整原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="creditDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAdjustCredit" :loading="creditLoading">确认调整</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserList, updateUserStatus, adjustCredit, resetPassword } from '../../api/admin'

const loading = ref(false)
const users = ref([])
const creditDialogVisible = ref(false)
const creditDelta = ref(0)
const creditReason = ref('')
const creditLoading = ref(false)
const currentCreditUser = ref(null)

async function fetchUsers() {
  loading.value = true
  try {
    const res = await getUserList()
    users.value = res.data || []
  } catch (err) {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

async function handleToggleStatus(row, newStatus) {
  const action = newStatus === 'DISABLED' ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(`确定要${action}用户 ${row.name} 吗？`, `确认${action}`, {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await updateUserStatus(row.id, newStatus)
    ElMessage.success(`已${action}`)
    row.status = newStatus
  } catch (err) {
    if (err !== 'cancel') {
      // handled by interceptor
    }
  }
}

function openCreditDialog(row) {
  currentCreditUser.value = row
  creditDelta.value = 0
  creditReason.value = ''
  creditDialogVisible.value = true
}

async function handleAdjustCredit() {
  if (!creditReason.value.trim()) {
    ElMessage.warning('请输入调整原因')
    return
  }
  if (creditDelta.value === 0) {
    ElMessage.warning('调整数值不能为0')
    return
  }
  creditLoading.value = true
  try {
    await adjustCredit(currentCreditUser.value.id, creditDelta.value, creditReason.value)
    ElMessage.success('积分调整成功')
    currentCreditUser.value.creditScore += creditDelta.value
    creditDialogVisible.value = false
  } catch (err) {
    // handled by interceptor
  } finally {
    creditLoading.value = false
  }
}

async function handleResetPassword(row) {
  try {
    await ElMessageBox.confirm(`确定要重置用户 ${row.name} 的密码吗？`, '确认重置密码', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await resetPassword(row.id)
    ElMessage.success('密码已重置，已通知用户')
  } catch (err) {
    if (err !== 'cancel') {
      // handled by interceptor
    }
  }
}

onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.user-management-container h2 {
  margin: 0;
  font-size: 20px;
}
</style>
