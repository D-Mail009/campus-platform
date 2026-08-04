<template>
  <div class="comment-section">
    <h3>评论区 ({{ comments.length }})</h3>

    <!-- Comment input -->
    <div v-if="isLoggedIn" class="comment-input">
      <el-input
        v-model="newComment"
        type="textarea"
        :rows="3"
        placeholder="发表评论..."
        maxlength="500"
        show-word-limit
      />
      <el-button
        type="primary"
        :loading="submitting"
        :disabled="!newComment.trim()"
        @click="submitComment()"
        style="margin-top: 8px"
      >
        发表评论
      </el-button>
    </div>
    <el-alert v-else title="请登录后发表评论" type="info" :closable="false" show-icon />

    <!-- Comment list -->
    <div class="comment-list">
      <el-empty v-if="comments.length === 0" description="暂无评论" />

      <div v-for="comment in comments" :key="comment.id" class="comment-item">
        <div class="comment-header">
          <span class="comment-author">{{ comment.userName || '用户' + comment.userId }}</span>
          <span v-if="comment.parentId" class="reply-label">回复</span>
          <span class="comment-time">{{ formatTime(comment.createdAt) }}</span>
        </div>
        <div class="comment-content">{{ comment.content }}</div>
        <div v-if="isLoggedIn" class="comment-actions">
          <el-button type="primary" link size="small" @click="startReply(comment)">回复</el-button>
        </div>

        <!-- Reply input -->
        <div v-if="replyingTo === comment.id" class="reply-input">
          <el-input
            v-model="replyContent"
            type="textarea"
            :rows="2"
            :placeholder="'回复 ' + (comment.userName || '用户' + comment.userId) + '...'"
            maxlength="500"
          />
          <div style="margin-top: 8px; display: flex; gap: 8px;">
            <el-button
              type="primary"
              size="small"
              :loading="submitting"
              :disabled="!replyContent.trim()"
              @click="submitComment(comment.id)"
            >
              回复
            </el-button>
            <el-button size="small" @click="cancelReply">取消</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { createComment, getComments } from '../api/comment'

const props = defineProps({
  postId: {
    type: [Number, String],
    required: true
  }
})

const userStore = useUserStore()
const isLoggedIn = computed(() => userStore.isLoggedIn)

const comments = ref([])
const newComment = ref('')
const replyContent = ref('')
const replyingTo = ref(null)
const submitting = ref(false)

function formatTime(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN')
}

function startReply(comment) {
  replyingTo.value = comment.id
  replyContent.value = ''
}

function cancelReply() {
  replyingTo.value = null
  replyContent.value = ''
}

async function submitComment(parentId = null) {
  const content = parentId ? replyContent.value : newComment.value
  if (!content.trim()) {
    ElMessage.warning('评论内容不能为空')
    return
  }

  submitting.value = true
  try {
    const data = { content: content.trim() }
    if (parentId) {
      data.parentId = parentId
    }
    await createComment(props.postId, data)
    ElMessage.success('评论发表成功')

    // Reset inputs
    if (parentId) {
      cancelReply()
    } else {
      newComment.value = ''
    }

    // Refresh comments
    await fetchComments()
  } catch (err) {
    // Error handled by axios interceptor
  } finally {
    submitting.value = false
  }
}

async function fetchComments() {
  try {
    const res = await getComments(props.postId)
    comments.value = res.data || []
  } catch (err) {
    comments.value = []
  }
}

// Expose for parent to call
defineExpose({ fetchComments, comments })

// Initial load
fetchComments()
</script>

<style scoped>
.comment-section {
  margin-top: 32px;
}

.comment-section h3 {
  margin: 0 0 16px;
  font-size: 18px;
  color: var(--text-title, #1F2937);
}

.comment-input {
  margin-bottom: 24px;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.comment-item {
  padding: 12px;
  border-bottom: 1px solid #ebeef5;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.comment-author {
  font-weight: 600;
  color: var(--text-title, #1F2937);
  font-size: 14px;
}

.reply-label {
  color: var(--text-secondary, #6B7280);
  font-size: 12px;
}

.comment-time {
  color: var(--text-secondary, #6B7280);
  font-size: 12px;
  margin-left: auto;
}

.comment-content {
  color: var(--text-body, #374151);
  font-size: 14px;
  line-height: 1.6;
}

.comment-actions {
  margin-top: 4px;
}

.reply-input {
  margin-top: 12px;
  padding-left: 16px;
  border-left: 2px solid var(--primary-500, #2F6BFF);
}
</style>
