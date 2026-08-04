<template>
  <div class="my-comments-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <h2>我的留言</h2>
        </div>
      </template>

      <div v-loading="loading">
        <el-empty v-if="!loading && comments.length === 0" description="暂无留言记录" />

        <el-table v-else :data="comments" stripe style="width: 100%">
          <el-table-column prop="content" label="留言内容" min-width="250" show-overflow-tooltip />

          <el-table-column label="关联帖子" width="100">
            <template #default="{ row }">
              <router-link :to="`/posts/${row.postId}`">
                <el-button text type="primary" size="small">查看帖子</el-button>
              </router-link>
            </template>
          </el-table-column>

          <el-table-column label="留言时间" width="170">
            <template #default="{ row }">
              {{ formatTime(row.createdAt) }}
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="back-link">
        <router-link to="/profile">
          <el-button text type="primary">返回个人中心</el-button>
        </router-link>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyComments } from '../api/user'

const loading = ref(false)
const comments = ref([])

function formatTime(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return d.toLocaleString('zh-CN')
}

async function fetchComments() {
  loading.value = true
  try {
    const res = await getMyComments()
    comments.value = res.data || []
  } catch (err) {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchComments()
})
</script>

<style scoped>
.my-comments-container {
  max-width: 800px;
  margin: 40px auto;
  padding: 0 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 20px;
}

.back-link {
  margin-top: 16px;
  text-align: center;
}
</style>
