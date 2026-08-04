<template>
  <div class="my-contacts-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <h2>联系消息</h2>
          <el-radio-group v-model="tab" size="default">
            <el-radio-button label="sent">我发出的</el-radio-button>
            <el-radio-button label="received">我收到的</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <div v-loading="loading">
        <el-empty v-if="!loading && contacts.length === 0" :description="tab === 'sent' ? '暂无发出的联系' : '暂无收到的联系'" />

        <div v-else class="contact-list">
          <el-card
            v-for="item in contacts"
            :key="item.contact.id"
            shadow="hover"
            class="contact-item"
          >
            <div class="contact-header">
              <div class="contact-info">
                <span class="item-name">{{ item.post?.itemName || '未知物品' }}</span>
                <el-tag :type="item.post?.type === 'FOUND' ? 'success' : 'danger'" size="small">
                  {{ item.post?.type === 'FOUND' ? '拾物' : '失物' }}
                </el-tag>
                <el-tag :type="getStatusType(item.contact.status)" size="small">
                  {{ getStatusText(item.contact.status) }}
                </el-tag>
              </div>
              <span class="contact-time">{{ formatTime(item.contact.createdAt) }}</span>
            </div>

            <div class="contact-body">
              <div class="contact-row" v-if="tab === 'sent'">
                <span class="label">拾物者：</span>
                <span class="value">{{ item.ownerName }}</span>
              </div>
              <div class="contact-row" v-if="tab === 'received'">
                <span class="label">失物者：</span>
                <span class="value">{{ item.requesterName }}</span>
              </div>
              <div class="contact-row">
                <span class="label">{{ tab === 'sent' ? '我的留言' : '失物者留言' }}：</span>
                <span class="value">{{ item.contact.message }}</span>
              </div>
              <div class="contact-row" v-if="item.contact.itemDescription">
                <span class="label">物品特征：</span>
                <span class="value">{{ item.contact.itemDescription }}</span>
              </div>
            </div>

            <div class="contact-actions">
              <template v-if="tab === 'sent' && item.contact.status === 'ACCEPTED'">
                <div class="accepted-info">
                  <el-icon><SuccessFilled /></el-icon>
                  <span>拾物者已同意联系</span>
                  <div class="contact-detail">
                    <div class="detail-row">
                      <span class="label">我的联系方式：</span>
                      <span class="value highlight">{{ item.contact.contactInfo }}</span>
                    </div>
                    <div class="detail-row">
                      <span class="label">拾物者联系方式：</span>
                      <span class="value highlight">{{ item.ownerContact || item.post?.publisherContact || item.post?.contact || '暂无' }}</span>
                    </div>
                  </div>
                </div>
              </template>

              <template v-if="tab === 'sent' && item.contact.status === 'PENDING'">
                <div class="pending-info">
                  <el-icon><CircleCloseFilled /></el-icon>
                  <span>等待拾物者处理中...</span>
                </div>
              </template>

              <template v-if="tab === 'sent' && item.contact.status === 'REJECTED'">
                <div class="rejected-info">
                  <el-icon><CircleCloseFilled /></el-icon>
                  <span>拾物者拒绝了您的联系请求</span>
                  <div v-if="item.contact.rejectReason" class="reject-reason">
                    原因：{{ item.contact.rejectReason }}
                  </div>
                </div>
              </template>

              <template v-if="tab === 'received' && item.contact.status === 'PENDING'">
                <el-button type="success" size="small" @click="handleReview(item, 'ACCEPTED')">
                  同意联系
                </el-button>
                <el-button type="danger" size="small" @click="openRejectDialog(item)">
                  拒绝
                </el-button>
                <div class="requester-info">
                  <span class="label">失物者留言：</span>
                  <span class="value">{{ item.contact.message }}</span>
                  <div class="contact-info-box">
                    <span class="label">失物者联系方式：</span>
                    <span class="value highlight">{{ item.contact.contactInfo }}</span>
                  </div>
                </div>
              </template>

              <template v-if="tab === 'received' && item.contact.status === 'ACCEPTED'">
                <div class="accepted-info">
                  <el-icon><SuccessFilled /></el-icon>
                  <span>已同意失物者联系</span>
                  <div class="contact-detail">
                    <div class="detail-row">
                      <span class="label">失物者联系方式：</span>
                      <span class="value highlight">{{ item.contact.contactInfo }}</span>
                    </div>
                  </div>
                </div>
              </template>

              <template v-if="tab === 'received' && item.contact.status === 'REJECTED'">
                <div class="rejected-info">
                  <el-icon><CircleCloseFilled /></el-icon>
                  <span>已拒绝失物者的联系请求</span>
                </div>
              </template>
            </div>

            <div class="contact-post-link">
              <router-link :to="`/posts/${item.contact.postId}`">
                <el-button link type="primary" size="small">查看物品详情</el-button>
              </router-link>
            </div>
          </el-card>
        </div>
      </div>

      <div class="back-link">
        <router-link to="/profile">
          <el-button text type="primary">返回个人中心</el-button>
        </router-link>
      </div>
    </el-card>

    <!-- 拒绝原因对话框 -->
    <el-dialog v-model="showRejectDialog" title="拒绝联系请求" width="400px">
      <el-form :model="rejectForm" label-position="top">
        <el-form-item label="拒绝原因（可选）">
          <el-input
            v-model="rejectForm.reason"
            type="textarea"
            :rows="3"
            placeholder="请输入拒绝原因，帮助失物者了解情况"
            maxlength="200"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRejectDialog = false">取消</el-button>
        <el-button type="danger" :loading="reviewLoading" @click="confirmReject">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { SuccessFilled, CircleCloseFilled } from '@element-plus/icons-vue'
import { getMySentContacts, getMyReceivedContacts, reviewContact } from '@/api/contact'

const loading = ref(false)
const contacts = ref([])
const tab = ref('sent')
const showRejectDialog = ref(false)
const reviewLoading = ref(false)
const currentRejectItem = ref(null)
const rejectForm = ref({ reason: '' })

async function fetchContacts() {
  loading.value = true
  try {
    const res = tab.value === 'sent' ? await getMySentContacts() : await getMyReceivedContacts()
    contacts.value = res.data?.contacts || []
  } catch (err) {
    console.error('获取联系请求失败:', err)
  } finally {
    loading.value = false
  }
}

function getStatusType(status) {
  const map = {
    PENDING: 'warning',
    ACCEPTED: 'success',
    REJECTED: 'danger'
  }
  return map[status] || 'info'
}

function getStatusText(status) {
  const map = {
    PENDING: '待处理',
    ACCEPTED: '已同意',
    REJECTED: '已拒绝'
  }
  return map[status] || status
}

function formatTime(time) {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

function openRejectDialog(item) {
  currentRejectItem.value = item
  rejectForm.value.reason = ''
  showRejectDialog.value = true
}

async function handleReview(item, status) {
  reviewLoading.value = true
  try {
    await reviewContact(item.contact.id, status, null)
    ElMessage.success(status === 'ACCEPTED' ? '已同意联系请求' : '已拒绝联系请求')
    fetchContacts()
  } catch (err) {
    console.error('处理联系请求失败:', err)
  } finally {
    reviewLoading.value = false
  }
}

async function confirmReject() {
  reviewLoading.value = true
  try {
    await reviewContact(currentRejectItem.value.contact.id, 'REJECTED', rejectForm.value.reason)
    ElMessage.success('已拒绝联系请求')
    showRejectDialog.value = false
    fetchContacts()
  } catch (err) {
    console.error('拒绝联系请求失败:', err)
  } finally {
    reviewLoading.value = false
  }
}

watch(tab, () => {
  fetchContacts()
})

onMounted(() => {
  fetchContacts()
})
</script>

<style scoped>
.my-contacts-container {
  max-width: 800px;
  margin: 40px auto;
  padding: 0 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.card-header h2 {
  margin: 0;
  font-size: 20px;
}

.contact-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.contact-item {
  margin-bottom: 0;
}

.contact-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.contact-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.item-name {
  font-weight: 600;
  font-size: 16px;
  color: var(--text-title, #1D1D1F);
}

.contact-time {
  font-size: 13px;
  color: var(--text-secondary, #6E6E73);
}

.contact-body {
  padding: 12px;
  background: var(--bg-page, #F5F5F7);
  border-radius: 8px;
  margin-bottom: 12px;
}

.contact-row {
  display: flex;
  margin-bottom: 8px;
  font-size: 14px;
}

.contact-row:last-child {
  margin-bottom: 0;
}

.contact-row .label {
  color: var(--text-secondary, #6E6E73);
  min-width: 90px;
}

.contact-row .value {
  color: var(--text-body, #1D1D1F);
  flex: 1;
}

.contact-row .value.highlight {
  color: var(--primary-500, #0071E3);
  font-weight: 500;
}

.contact-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.accepted-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
  color: var(--success, #34c759);
  font-size: 14px;
  width: 100%;
}

.accepted-info .el-icon {
  font-size: 16px;
}

.accepted-info .contact-detail {
  margin-top: 8px;
  padding: 12px;
  background: rgba(52, 199, 89, 0.08);
  border-radius: 8px;
  border: 1px solid rgba(52, 199, 89, 0.2);
  width: 100%;
}

.detail-row {
  display: flex;
  margin-bottom: 6px;
  font-size: 14px;
}

.detail-row:last-child {
  margin-bottom: 0;
}

.detail-row .label {
  color: var(--text-secondary, #6E6E73);
  min-width: 110px;
}

.detail-row .value {
  color: var(--text-body, #1D1D1F);
  flex: 1;
}

.detail-row .value.highlight {
  color: var(--primary-500, #0071E3);
  font-weight: 500;
}

.pending-info {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--warning, #FF9F0A);
  font-size: 14px;
}

.pending-info .el-icon {
  font-size: 16px;
}

.rejected-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  color: var(--danger, #FF3B30);
  font-size: 14px;
  flex-wrap: wrap;
}

.rejected-info .el-icon {
  font-size: 16px;
}

.reject-reason {
  width: 100%;
  margin-top: 4px;
  color: var(--text-secondary, #6E6E73);
  font-size: 13px;
}

.requester-info {
  width: 100%;
  margin-top: 12px;
  padding: 12px;
  background: rgba(0, 113, 227, 0.08);
  border-radius: 8px;
  border: 1px solid rgba(0, 113, 227, 0.2);
  font-size: 14px;
}

.contact-info-box {
  margin-top: 8px;
  display: flex;
  font-size: 14px;
}

.contact-info-box .label {
  color: var(--text-secondary, #6E6E73);
  min-width: 110px;
}

.contact-info-box .value {
  color: var(--primary-500, #0071E3);
  font-weight: 500;
}

.contact-post-link {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--border-light, #E5E5EA);
}

.back-link {
  margin-top: 20px;
  text-align: center;
}
</style>
