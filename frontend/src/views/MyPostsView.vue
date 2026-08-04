<template>
  <div class="my-posts-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <h2>我的发布</h2>
          <el-radio-group v-model="activeType" @change="fetchPosts">
            <el-radio-button label="">全部</el-radio-button>
            <el-radio-button label="LOST">失物</el-radio-button>
            <el-radio-button label="FOUND">拾物</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <div v-loading="loading">
        <el-empty v-if="!loading && posts.length === 0" description="暂无发布记录" />

        <el-table v-else :data="posts" stripe style="width: 100%">
          <el-table-column label="类型" width="80">
            <template #default="{ row }">
              <el-tag :type="row.type === 'LOST' ? 'danger' : 'success'" size="small">
                {{ row.type === 'LOST' ? '失物' : '拾物' }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="itemName" label="物品名称" min-width="120" />
          <el-table-column prop="category" label="类别" width="100" />
          <el-table-column prop="location" label="地点" min-width="120" />

          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="statusTagType(row.status)" size="small">
                {{ statusLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="发布时间" width="170">
            <template #default="{ row }">
              {{ formatTime(row.createdAt) }}
            </template>
          </el-table-column>

          <el-table-column label="操作" width="80">
            <template #default="{ row }">
              <router-link :to="`/posts/${row.id}`">
                <el-button text type="primary" size="small">查看</el-button>
              </router-link>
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
import { getMyPosts } from '../api/user'

const loading = ref(false)
const posts = ref([])
const activeType = ref('')

function statusTagType(status) {
  const map = {
    PENDING: 'warning',
    PUBLISHED: 'success',
    RESOLVED: 'info',
    REJECTED: 'danger'
  }
  return map[status] || 'info'
}

function statusLabel(status) {
  const map = {
    PENDING: '待审核',
    PUBLISHED: '已发布',
    RESOLVED: '已解决',
    REJECTED: '已拒绝'
  }
  return map[status] || status
}

function formatTime(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return d.toLocaleString('zh-CN')
}

async function fetchPosts() {
  loading.value = true
  try {
    const res = await getMyPosts(activeType.value || undefined)
    posts.value = res.data || []
  } catch (err) {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchPosts()
})
</script>

<style scoped>
.my-posts-container {
  max-width: 900px;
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
