<template>
    <div class="claim-admin-page">
        <el-card>
            <template #header>
                <div class="card-header">
                    <span>物品认领审核</span>
                    <el-select v-model="filterStatus" placeholder="筛选状态" clearable style="width: 150px" @change="loadClaims">
                        <el-option label="全部" value="" />
                        <el-option label="待审核" value="PENDING" />
                        <el-option label="已通过" value="APPROVED" />
                        <el-option label="已拒绝" value="REJECTED" />
                    </el-select>
                </div>
            </template>

            <el-table :data="claims" v-loading="loading">
                <el-table-column prop="claim.id" label="ID" width="80" />
                <el-table-column prop="post.itemName" label="物品名称" show-overflow-tooltip />
                <el-table-column prop="claim.requesterId" label="申请人ID" width="100" />
                <el-table-column prop="claim.reason" label="认领原因" show-overflow-tooltip />
                <el-table-column prop="claim.status" label="状态" width="120">
                    <template #default="{ row }">
                        <el-tag :type="getStatusType(row.claim.status)">
                            {{ getStatusText(row.claim.status) }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="claim.createdAt" label="申请时间" width="180">
                    <template #default="{ row }">
                        {{ formatTime(row.claim.createdAt) }}
                    </template>
                </el-table-column>
                <el-table-column label="操作" width="180">
                    <template #default="{ row }">
                        <el-button type="primary" link @click="viewDetail(row)">查看</el-button>
                        <el-button
                            v-if="row.claim.status === 'PENDING'"
                            type="success"
                            link
                            @click="handleApprove(row)"
                        >
                            通过
                        </el-button>
                        <el-button
                            v-if="row.claim.status === 'PENDING'"
                            type="danger"
                            link
                            @click="handleReject(row)"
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
                @current-change="loadClaims"
                style="margin-top: 20px; justify-content: center"
            />

            <el-empty v-if="claims.length === 0 && !loading" description="暂无认领申请" />
        </el-card>

        <el-dialog v-model="showDetailDialog" title="认领详情" width="600px">
            <div v-if="currentClaim">
                <el-descriptions :column="2" border>
                    <el-descriptions-item label="申请ID">
                        {{ currentClaim.claim?.id }}
                    </el-descriptions-item>
                    <el-descriptions-item label="申请人ID">
                        {{ currentClaim.claim?.requesterId }}
                    </el-descriptions-item>
                    <el-descriptions-item label="物品名称">
                        {{ currentClaim.post?.itemName }}
                    </el-descriptions-item>
                    <el-descriptions-item label="物品类型">
                        {{ currentClaim.post?.type }}
                    </el-descriptions-item>
                    <el-descriptions-item label="拾获地点">
                        {{ currentClaim.post?.location }}
                    </el-descriptions-item>
                    <el-descriptions-item label="物品状态">
                        <el-tag :type="getPostStatusType(currentClaim.post?.status)" size="small">
                            {{ getPostStatusText(currentClaim.post?.status) }}
                        </el-tag>
                    </el-descriptions-item>
                    <el-descriptions-item label="认领原因" :span="2">
                        {{ currentClaim.claim?.reason }}
                    </el-descriptions-item>
                    <el-descriptions-item label="联系方式" :span="2">
                        {{ currentClaim.claim?.contactMethod || '无' }}
                    </el-descriptions-item>
                    <el-descriptions-item label="身份证件" :span="2">
                        {{ currentClaim.claim?.idCardImage || '无' }}
                    </el-descriptions-item>
                    <el-descriptions-item label="状态">
                        <el-tag :type="getStatusType(currentClaim.claim?.status)">
                            {{ getStatusText(currentClaim.claim?.status) }}
                        </el-tag>
                    </el-descriptions-item>
                    <el-descriptions-item label="申请时间">
                        {{ formatTime(currentClaim.claim?.createdAt) }}
                    </el-descriptions-item>
                    <el-descriptions-item label="审核意见" :span="2">
                        {{ currentClaim.claim?.reviewComment || '暂无' }}
                    </el-descriptions-item>
                    <el-descriptions-item label="审核时间">
                        {{ currentClaim.claim?.reviewedAt ? formatTime(currentClaim.claim?.reviewedAt) : '-' }}
                    </el-descriptions-item>
                </el-descriptions>

                <div v-if="currentClaim.claim?.status === 'PENDING'" class="review-section">
                    <el-divider content-position="left">审核操作</el-divider>
                    <el-form :model="reviewForm" label-width="80px">
                        <el-form-item label="审核意见">
                            <el-input
                                v-model="reviewForm.comment"
                                type="textarea"
                                :rows="3"
                                placeholder="请输入审核意见（选填）"
                                maxlength="500"
                                show-word-limit
                            />
                        </el-form-item>
                        <el-form-item>
                            <el-button type="success" @click="submitReview('APPROVED')" :loading="submitting">
                                审核通过
                            </el-button>
                            <el-button type="danger" @click="submitReview('REJECTED')" :loading="submitting">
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
import { getAllClaimsWithDetail, reviewClaim } from '@/api/claim'

const claims = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const filterStatus = ref('')
const showDetailDialog = ref(false)
const currentClaim = ref(null)
const submitting = ref(false)

const reviewForm = ref({
    comment: ''
})

async function loadClaims() {
    loading.value = true
    try {
        const params = {
            page: currentPage.value,
            pageSize: pageSize.value
        }
        if (filterStatus.value) {
            params.status = filterStatus.value
        }
        const res = await getAllClaimsWithDetail(params)
        if (res.data) {
            claims.value = res.data.records || []
            total.value = res.data.total || 0
        }
    } catch (err) {
        ElMessage.error('加载认领申请失败')
    } finally {
        loading.value = false
    }
}

function viewDetail(row) {
    currentClaim.value = { ...row }
    reviewForm.value = { comment: '' }
    showDetailDialog.value = true
}

function handleApprove(row) {
    currentClaim.value = { ...row }
    reviewForm.value = { comment: '审核通过' }
    submitReview('APPROVED')
}

function handleReject(row) {
    ElMessageBox.prompt('请输入拒绝原因', '审核拒绝', {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        inputPattern: /.+/,
        inputErrorMessage: '请输入拒绝原因'
    }).then(({ value }) => {
        currentClaim.value = { ...row }
        reviewForm.value = { comment: value }
        submitReview('REJECTED')
    }).catch(() => {})
}

async function submitReview(status) {
    if (!currentClaim.value) return

    submitting.value = true
    try {
        await reviewClaim(currentClaim.value.claim.id, {
            status,
            comment: reviewForm.value.comment
        })
        ElMessage.success(status === 'APPROVED' ? '审核通过，已通知用户' : '审核已拒绝')
        showDetailDialog.value = false
        await loadClaims()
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

function getPostStatusType(status) {
    const map = {
        PENDING: 'info',
        PUBLISHED: 'success',
        RESOLVED: 'warning',
        REJECTED: 'danger'
    }
    return map[status] || 'info'
}

function getPostStatusText(status) {
    const map = {
        PENDING: '待审核',
        PUBLISHED: '已发布',
        RESOLVED: '已认领',
        REJECTED: '已拒绝'
    }
    return map[status] || status
}

function formatTime(time) {
    if (!time) return ''
    return new Date(time).toLocaleString('zh-CN')
}

onMounted(() => {
    loadClaims()
})
</script>

<style scoped>
.claim-admin-page {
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
