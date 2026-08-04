<template>
    <div class="credit-appeal-page">
        <el-card class="appeal-card">
            <template #header>
                <div class="card-header">
                    <span>我的申诉</span>
                    <el-button type="primary" @click="showCreateDialog = true">
                        <el-icon><Plus /></el-icon>
                        发起申诉
                    </el-button>
                </div>
            </template>

            <el-table :data="appeals" v-loading="loading">
                <el-table-column prop="reason" label="申诉原因" show-overflow-tooltip />
                <el-table-column prop="status" label="状态" width="120">
                    <template #default="{ row }">
                        <el-tag :type="getStatusType(row.status)">
                            {{ getStatusText(row.status) }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="reviewComment" label="审核意见" show-overflow-tooltip />
                <el-table-column prop="createdAt" label="提交时间" width="180">
                    <template #default="{ row }">
                        {{ formatTime(row.createdAt) }}
                    </template>
                </el-table-column>
                <el-table-column prop="reviewedAt" label="审核时间" width="180">
                    <template #default="{ row }">
                        {{ row.reviewedAt ? formatTime(row.reviewedAt) : '-' }}
                    </template>
                </el-table-column>
                <el-table-column label="操作" width="100">
                    <template #default="{ row }">
                        <el-button type="primary" link @click="viewDetail(row)">
                            查看
                        </el-button>
                    </template>
                </el-table-column>
            </el-table>

            <el-empty v-if="appeals.length === 0 && !loading" description="暂无申诉记录" />
        </el-card>

        <el-dialog v-model="showCreateDialog" title="发起申诉" width="500px">
            <el-form :model="appealForm" :rules="rules" ref="appealFormRef" label-width="80px">
                <el-form-item label="申诉原因" prop="reason">
                    <el-input
                        v-model="appealForm.reason"
                        type="textarea"
                        :rows="4"
                        placeholder="请详细描述申诉原因（最多500字）"
                        maxlength="500"
                        show-word-limit
                    />
                </el-form-item>
                <el-form-item label="证据材料" prop="evidence">
                    <el-input
                        v-model="appealForm.evidence"
                        type="textarea"
                        :rows="3"
                        placeholder="请提供相关证据材料（选填，最多1000字）"
                        maxlength="1000"
                        show-word-limit
                    />
                </el-form-item>
            </el-form>
            <template #footer>
                <el-button @click="showCreateDialog = false">取消</el-button>
                <el-button type="primary" @click="submitAppeal" :loading="submitting">
                    提交
                </el-button>
            </template>
        </el-dialog>

        <el-dialog v-model="showDetailDialog" title="申诉详情" width="600px">
            <div v-if="currentAppeal">
                <el-descriptions :column="2" border>
                    <el-descriptions-item label="状态">
                        <el-tag :type="getStatusType(currentAppeal.status)">
                            {{ getStatusText(currentAppeal.status) }}
                        </el-tag>
                    </el-descriptions-item>
                    <el-descriptions-item label="提交时间">
                        {{ formatTime(currentAppeal.createdAt) }}
                    </el-descriptions-item>
                    <el-descriptions-item label="申诉原因" :span="2">
                        {{ currentAppeal.reason }}
                    </el-descriptions-item>
                    <el-descriptions-item label="证据材料" :span="2">
                        {{ currentAppeal.evidence || '无' }}
                    </el-descriptions-item>
                    <el-descriptions-item label="审核意见" :span="2">
                        {{ currentAppeal.reviewComment || '暂无' }}
                    </el-descriptions-item>
                    <el-descriptions-item label="审核时间">
                        {{ currentAppeal.reviewedAt ? formatTime(currentAppeal.reviewedAt) : '-' }}
                    </el-descriptions-item>
                </el-descriptions>
            </div>
            <template #footer>
                <el-button @click="showDetailDialog = false">关闭</el-button>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getMyAppeals, createAppeal } from '@/api/credit'

const appeals = ref([])
const loading = ref(false)
const submitting = ref(false)
const showCreateDialog = ref(false)
const showDetailDialog = ref(false)
const currentAppeal = ref(null)
const appealFormRef = ref(null)

const appealForm = ref({
    reason: '',
    evidence: ''
})

const rules = {
    reason: [
        { required: true, message: '请输入申诉原因', trigger: 'blur' },
        { max: 500, message: '不能超过500字', trigger: 'blur' }
    ],
    evidence: [
        { max: 1000, message: '不能超过1000字', trigger: 'blur' }
    ]
}

async function loadAppeals() {
    loading.value = true
    try {
        const res = await getMyAppeals()
        appeals.value = res.data || []
    } catch (err) {
        ElMessage.error('加载申诉列表失败')
    } finally {
        loading.value = false
    }
}

async function submitAppeal() {
    if (!appealFormRef.value) return
    await appealFormRef.value.validate(async (valid) => {
        if (valid) {
            submitting.value = true
            try {
                await createAppeal(appealForm.value)
                ElMessage.success('申诉提交成功')
                showCreateDialog.value = false
                resetForm()
                await loadAppeals()
            } catch (err) {
                ElMessage.error('申诉提交失败')
            } finally {
                submitting.value = false
            }
        }
    })
}

function viewDetail(row) {
    currentAppeal.value = row
    showDetailDialog.value = true
}

function resetForm() {
    appealForm.value = {
        reason: '',
        evidence: ''
    }
    if (appealFormRef.value) {
        appealFormRef.value.resetFields()
    }
}

function getStatusType(status) {
    const map = {
        PENDING: 'warning',
        APPROVED: 'success',
        REJECTED: 'danger'
    }
    return map[status] || 'info'
}

function getStatusText(status) {
    const map = {
        PENDING: '待审核',
        APPROVED: '已通过',
        REJECTED: '已拒绝'
    }
    return map[status] || status
}

function formatTime(time) {
    if (!time) return ''
    return new Date(time).toLocaleString('zh-CN')
}

onMounted(() => {
    loadAppeals()
})
</script>

<style scoped>
.credit-appeal-page {
    padding: 20px;
}

.appeal-card {
    margin-bottom: 20px;
}

.card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: 600;
}
</style>
