<template>
    <div class="my-claims-page">
        <el-card class="claim-card">
            <template #header>
                <div class="card-header">
                    <span>我的认领申请</span>
                    <el-button type="primary" @click="showHistory = !showHistory">
                        {{ showHistory ? '查看申请中' : '查看历史' }}
                    </el-button>
                </div>
            </template>

            <el-table :data="claims" v-loading="loading">
                <el-table-column prop="post.itemName" label="物品名称" show-overflow-tooltip />
                <el-table-column prop="post.location" label="拾获地点" width="120" />
                <el-table-column prop="reason" label="认领原因" show-overflow-tooltip />
                <el-table-column prop="status" label="状态" width="120">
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
                <el-table-column label="操作" width="100">
                    <template #default="{ row }">
                        <el-button type="primary" link @click="viewDetail(row)">
                            查看
                        </el-button>
                    </template>
                </el-table-column>
            </el-table>

            <el-empty v-if="claims.length === 0 && !loading" description="暂无认领申请" />
        </el-card>

        <el-dialog v-model="showDetailDialog" title="认领详情" width="600px">
            <div v-if="currentClaim">
                <el-descriptions :column="2" border>
                    <el-descriptions-item label="物品名称">
                        {{ currentClaim.post?.itemName }}
                    </el-descriptions-item>
                    <el-descriptions-item label="物品类型">
                        <el-tag :type="currentClaim.post?.type === 'FOUND' ? 'success' : 'danger'" size="small">
                            {{ currentClaim.post?.type === 'FOUND' ? '拾物' : '失物' }}
                        </el-tag>
                    </el-descriptions-item>
                    <el-descriptions-item label="拾获地点">
                        {{ currentClaim.post?.location }}
                    </el-descriptions-item>
                    <el-descriptions-item label="申请时间">
                        {{ formatTime(currentClaim.claim?.createdAt) }}
                    </el-descriptions-item>
                    <el-descriptions-item label="认领原因" :span="2">
                        {{ currentClaim.claim?.reason }}
                    </el-descriptions-item>
                    <el-descriptions-item label="状态">
                        <el-tag :type="getStatusType(currentClaim.claim?.status)">
                            {{ getStatusText(currentClaim.claim?.status) }}
                        </el-tag>
                    </el-descriptions-item>
                    <el-descriptions-item label="审核时间">
                        {{ currentClaim.claim?.reviewedAt ? formatTime(currentClaim.claim?.reviewedAt) : '-' }}
                    </el-descriptions-item>
                    <el-descriptions-item label="审核意见" :span="2">
                        {{ currentClaim.claim?.reviewComment || '暂无' }}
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
import { ElMessage } from 'element-plus'
import { getMyClaimsWithDetail } from '@/api/claim'

const claims = ref([])
const loading = ref(false)
const showDetailDialog = ref(false)
const showHistory = ref(false)
const currentClaim = ref(null)

async function loadClaims() {
    loading.value = true
    try {
        const res = await getMyClaimsWithDetail()
        if (res.data) {
            if (showHistory.value) {
                claims.value = res.data
            } else {
                claims.value = res.data.filter(item => item.claim.status === 'PENDING')
            }
        }
    } catch (err) {
        ElMessage.error('加载认领申请失败')
    } finally {
        loading.value = false
    }
}

function viewDetail(row) {
    currentClaim.value = row
    showDetailDialog.value = true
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
    loadClaims()
})
</script>

<style scoped>
.my-claims-page {
    padding: 20px;
}

.claim-card {
    margin-bottom: 20px;
}

.card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: 600;
}
</style>
