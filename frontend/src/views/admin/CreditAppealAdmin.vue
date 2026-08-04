<template>
    <div class="credit-appeal-admin">
        <el-card>
            <template #header>
                <div class="card-header">
                    <span>信用申诉审核</span>
                    <el-select v-model="filterStatus" placeholder="筛选状态" clearable style="width: 150px" @change="loadAppeals">
                        <el-option label="全部" value="" />
                        <el-option label="待审核" value="PENDING" />
                        <el-option label="已通过" value="APPROVED" />
                        <el-option label="已拒绝" value="REJECTED" />
                    </el-select>
                </div>
            </template>

            <el-table :data="appeals" v-loading="loading">
                <el-table-column prop="id" label="ID" width="80" />
                <el-table-column prop="userId" label="用户ID" width="100" />
                <el-table-column prop="reason" label="申诉原因" show-overflow-tooltip />
                <el-table-column prop="status" label="状态" width="120">
                    <template #default="{ row }">
                        <el-tag :type="getStatusType(row.status)">
                            {{ getStatusText(row.status) }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="createdAt" label="提交时间" width="180">
                    <template #default="{ row }">
                        {{ formatTime(row.createdAt) }}
                    </template>
                </el-table-column>
                <el-table-column label="操作" width="180">
                    <template #default="{ row }">
                        <el-button type="primary" link @click="viewDetail(row)">查看</el-button>
                        <el-button
                            v-if="row.status === 'PENDING'"
                            type="success"
                            link
                            @click="handleReview(row, 'APPROVED')"
                        >
                            通过
                        </el-button>
                        <el-button
                            v-if="row.status === 'PENDING'"
                            type="danger"
                            link
                            @click="handleReview(row, 'REJECTED')"
                        >
                            拒绝
                        </el-button>
                    </template>
                </el-table-column>
            </el-table>

            <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :total="total"
                layout="total, prev, pager, next"
                @current-change="loadAppeals"
                style="margin-top: 20px; justify-content: center"
            />

            <el-empty v-if="appeals.length === 0 && !loading" description="暂无申诉记录" />
        </el-card>

        <el-dialog v-model="showDetailDialog" title="申诉详情" width="600px">
            <div v-if="currentAppeal">
                <el-descriptions :column="2" border>
                    <el-descriptions-item label="申诉ID">
                        {{ currentAppeal.id }}
                    </el-descriptions-item>
                    <el-descriptions-item label="用户ID">
                        {{ currentAppeal.userId }}
                    </el-descriptions-item>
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

                <div v-if="currentAppeal.status === 'PENDING'" class="review-section">
                    <el-divider content-position="left">审核</el-divider>
                    <el-form :model="reviewForm" label-width="80px">
                        <el-form-item label="审核意见">
                            <el-input
                                v-model="reviewForm.comment"
                                type="textarea"
                                :rows="3"
                                placeholder="请输入审核意见（最多500字）"
                                maxlength="500"
                                show-word-limit
                            />
                        </el-form-item>
                        <el-form-item>
                            <el-button type="success" @click="submitReview('APPROVED')">
                                审核通过
                            </el-button>
                            <el-button type="danger" @click="submitReview('REJECTED')">
                                审核拒绝
                            </el-button>
                        </el-form-item>
                    </el-form>
                </div>
            </div>
            <template #footer>
                <el-button @click="showDetailDialog = false">关闭</el-button>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAllAppeals, reviewAppeal } from '@/api/credit'

const appeals = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const filterStatus = ref('')
const showDetailDialog = ref(false)
const currentAppeal = ref(null)
const submitting = ref(false)

const reviewForm = ref({
    comment: ''
})

async function loadAppeals() {
    loading.value = true
    try {
        const params = {
            page: currentPage.value,
            pageSize: pageSize.value
        }
        if (filterStatus.value) {
            params.status = filterStatus.value
        }
        const res = await getAllAppeals(params)
        appeals.value = res.data.records || []
        total.value = res.data.total || 0
    } catch (err) {
        ElMessage.error('加载申诉列表失败')
    } finally {
        loading.value = false
    }
}

function viewDetail(row) {
    currentAppeal.value = { ...row }
    reviewForm.value = { comment: '' }
    showDetailDialog.value = true
}

function handleReview(row, status) {
    currentAppeal.value = { ...row }
    reviewForm.value = { comment: '' }
    showDetailDialog.value = true
}

async function submitReview(status) {
    if (!currentAppeal.value) return

    submitting.value = true
    try {
        await reviewAppeal(currentAppeal.value.id, {
            status,
            comment: reviewForm.value.comment
        })
        ElMessage.success(status === 'APPROVED' ? '审核通过，已补偿20积分' : '审核拒绝')
        showDetailDialog.value = false
        await loadAppeals()
    } catch (err) {
        ElMessage.error('审核失败')
    } finally {
        submitting.value = false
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
.credit-appeal-admin {
    padding: 20px;
}

.card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: 600;
}

.review-section {
    margin-top: 20px;
}
</style>
