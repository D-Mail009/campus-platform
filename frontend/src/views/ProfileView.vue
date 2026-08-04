<template>
  <div class="profile-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <h2>个人中心</h2>
          <el-button v-if="!editing" type="primary" @click="startEdit">编辑资料</el-button>
          <div v-else>
            <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
            <el-button @click="cancelEdit">取消</el-button>
          </div>
        </div>
      </template>

      <div v-loading="loading">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="学号/工号">
            {{ profile.studentId }}
            <el-tag size="small" type="info" style="margin-left: 8px">不可修改</el-tag>
          </el-descriptions-item>

          <el-descriptions-item label="姓名">
            <template v-if="editing">
              <el-input v-model="editForm.name" placeholder="请输入姓名" />
            </template>
            <template v-else>{{ profile.name }}</template>
          </el-descriptions-item>

          <el-descriptions-item label="院系/单位">
            <template v-if="editing">
              <el-input v-model="editForm.department" placeholder="请输入院系/单位" />
            </template>
            <template v-else>{{ profile.department }}</template>
          </el-descriptions-item>

          <el-descriptions-item label="联系方式">
            <template v-if="editing">
              <el-input v-model="editForm.contact" placeholder="请输入联系方式" />
            </template>
            <template v-else>{{ profile.contact }}</template>
          </el-descriptions-item>

          <el-descriptions-item label="邮箱">
            {{ profile.email || '未设置' }}
          </el-descriptions-item>

          <el-descriptions-item label="信用积分">
            <span class="credit-score">{{ profile.creditScore }}</span>
          </el-descriptions-item>

          <el-descriptions-item label="信用等级">
            <el-tag :type="creditLevelTagType">{{ profile.creditLevel }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <div class="profile-links">
          <router-link to="/my-posts">
            <el-button text type="primary">我的发布</el-button>
          </router-link>
          <router-link to="/my-comments">
            <el-button text type="primary">我的留言</el-button>
          </router-link>
          <router-link to="/my-favorites">
            <el-button text type="primary">我的收藏</el-button>
          </router-link>
          <router-link to="/my-contacts">
            <el-button text type="primary">联系消息</el-button>
          </router-link>
          <router-link to="/my-notifications">
            <el-button text type="primary">我的通知</el-button>
          </router-link>
          <router-link to="/credit-appeal">
            <el-button text type="primary">信用申诉</el-button>
          </router-link>
        </div>
      </div>
    </el-card>

    <el-card shadow="hover" class="stats-card">
      <template #header>
        <div class="card-header">
          <h3>失物统计</h3>
        </div>
      </template>

      <div v-loading="statsLoading">
        <el-alert
          v-if="lostStats.reminder"
          :title="lostStats.reminder"
          type="warning"
          show-icon
          :closable="false"
          class="reminder-alert"
        />

        <el-descriptions :column="1" border>
          <el-descriptions-item label="失物次数">
            <span class="lost-count">{{ lostStats.lostCount || 0 }}</span> 次
          </el-descriptions-item>

          <el-descriptions-item label="频繁丢失地点">
            {{ lostStats.frequentLocations || '暂无' }}
          </el-descriptions-item>

          <el-descriptions-item label="时间模式">
            {{ lostStats.timePattern || '暂无' }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-card>

    <el-card shadow="hover" class="matching-card">
      <template #header>
        <div class="card-header">
          <h3>智能匹配</h3>
          <el-button text type="primary" @click="fetchMyMatches" :loading="matchesLoading">
            刷新
          </el-button>
        </div>
      </template>

      <div v-loading="matchesLoading">
        <div v-if="myMatches.length > 0" class="matching-list">
          <div v-for="matchGroup in myMatches" :key="matchGroup.userPost.id" class="matching-group">
            <div class="matching-group-header">
              <h4 class="matching-title">
                <el-tag :type="matchGroup.userPost.type === 'LOST' ? 'danger' : 'success'" size="small" style="margin-right: 8px;">
                  {{ matchGroup.userPost.type === 'LOST' ? '失物' : '拾物' }}
                </el-tag>
                {{ matchGroup.userPost.itemName }}
              </h4>
            </div>
            <div class="matching-items">
              <el-card
                v-for="match in matchGroup.matches"
                :key="match.item.id"
                shadow="hover"
                class="matching-item"
                @click="viewPost(match.item.id)"
              >
                <div class="matching-item-header">
                  <span class="matching-item-title">{{ match.item.itemName }}</span>
                  <el-tag :type="getMatchTagType(match.score)" size="small">
                    {{ match.score }}% 匹配
                  </el-tag>
                </div>
                <p class="matching-item-desc">{{ match.item.description }}</p>
                <div class="matching-item-meta">
                  <span>📍 {{ match.item.location }}</span>
                  <span>🕐 {{ formatTime(match.item.eventTime) }}</span>
                </div>
              </el-card>
            </div>
          </div>
        </div>
        <div v-else class="no-matching">
          <el-empty description="暂无匹配结果" />
        </div>
      </div>
    </el-card>

    <el-card shadow="hover" class="recommendation-card">
      <template #header>
        <div class="card-header">
          <h3>智能推荐</h3>
          <el-button text type="primary" @click="fetchRecommendedItems" :loading="recommendedLoading">
            刷新
          </el-button>
        </div>
      </template>

      <div v-loading="recommendedLoading">
        <div v-if="recommendedItems.length > 0" class="recommendation-list">
          <el-card
            v-for="item in recommendedItems"
            :key="item.id"
            shadow="hover"
            class="recommendation-item"
            @click="viewRecommendedItem(item.id)"
          >
            <div class="recommendation-header">
              <h4 class="recommendation-title">{{ item.itemName }}</h4>
              <el-tag :type="item.type === 'FOUND' ? 'success' : 'danger'" size="small">
                {{ item.type === 'FOUND' ? '拾物' : '失物' }}
              </el-tag>
            </div>
            <p class="recommendation-desc">{{ item.description }}</p>
            <div class="recommendation-meta">
              <span>📍 {{ item.location }}</span>
              <span>🕐 {{ formatTime(item.eventTime) }}</span>
            </div>
          </el-card>
        </div>
        <div v-else class="no-recommendation">
          <el-empty description="暂无推荐内容" />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { getLostStats, getRecommendedItems, getMyMatches } from '../api/user'

const router = useRouter()

const userStore = useUserStore()
const loading = ref(false)
const saving = ref(false)
const editing = ref(false)
const statsLoading = ref(false)
const recommendedLoading = ref(false)
const matchesLoading = ref(false)
const recommendedItems = ref([])
const myMatches = ref([])

const profile = ref({
  studentId: '',
  name: '',
  department: '',
  contact: '',
  email: '',
  creditScore: 0,
  creditLevel: ''
})

const lostStats = ref({
  lostCount: 0,
  frequentLocations: '',
  timePattern: '',
  reminder: ''
})

const editForm = reactive({
  name: '',
  department: '',
  contact: ''
})

const creditLevelTagType = computed(() => {
  const level = profile.value.creditLevel
  if (level === '卓越') return 'success'
  if (level === '优秀') return 'success'
  if (level === '良好') return ''
  if (level === '一般') return 'warning'
  return 'danger'
})

function startEdit() {
  editForm.name = profile.value.name
  editForm.department = profile.value.department
  editForm.contact = profile.value.contact
  editing.value = true
}

function cancelEdit() {
  editing.value = false
}

async function handleSave() {
  if (!editForm.name || !editForm.department || !editForm.contact) {
    ElMessage.warning('姓名、院系和联系方式不能为空')
    return
  }
  saving.value = true
  try {
    const updated = await userStore.updateProfile({
      name: editForm.name,
      department: editForm.department,
      contact: editForm.contact
    })
    profile.value = { ...profile.value, ...updated }
    editing.value = false
    ElMessage.success('资料更新成功')
  } catch (err) {
    // handled by interceptor
  } finally {
    saving.value = false
  }
}

async function fetchProfile() {
  loading.value = true
  try {
    const data = await userStore.fetchProfile()
    profile.value = data
  } catch (err) {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

async function fetchLostStats() {
  statsLoading.value = true
  try {
    const res = await getLostStats()
    if (res.data) {
      lostStats.value = res.data
    }
  } catch (err) {
    console.error('获取失物统计失败:', err)
  } finally {
    statsLoading.value = false
  }
}

async function fetchRecommendedItems() {
  recommendedLoading.value = true
  try {
    const res = await getRecommendedItems()
    if (res.data) {
      recommendedItems.value = res.data
    }
  } catch (err) {
    console.error('获取推荐物品失败:', err)
  } finally {
    recommendedLoading.value = false
  }
}

async function fetchMyMatches() {
  matchesLoading.value = true
  try {
    const res = await getMyMatches()
    if (res.data) {
      myMatches.value = res.data
    }
  } catch (err) {
    console.error('获取匹配结果失败:', err)
  } finally {
    matchesLoading.value = false
  }
}

onMounted(() => {
  fetchProfile()
  fetchLostStats()
  fetchRecommendedItems()
  fetchMyMatches()
})

function viewRecommendedItem(id) {
  router.push(`/posts/${id}`)
}

function viewPost(id) {
  router.push(`/posts/${id}`)
}

function getMatchTagType(score) {
  if (score >= 80) return 'success'
  if (score >= 60) return 'warning'
  return 'info'
}

function formatTime(time) {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}
</script>

<style scoped>
.profile-container {
  max-width: 680px;
  margin: 20px auto;
  padding: 0 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  color: var(--text-title, #1D1D1F);
  letter-spacing: -0.02em;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-title, #1D1D1F);
}

.credit-score {
  font-weight: 600;
  font-size: 17px;
  color: var(--primary-500, #0071E3);
}

.profile-links {
  margin-top: 28px;
  display: flex;
  gap: 16px;
  justify-content: center;
}

.stats-card {
  margin-top: 20px;
}

.lost-count {
  font-weight: 600;
  font-size: 17px;
  color: var(--danger-500, #FF3B30);
}

.reminder-alert {
  margin-bottom: 16px;
}

.recommendation-card {
  margin-top: 20px;
}

.recommendation-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.recommendation-item {
  cursor: pointer;
  transition: all 0.2s;
}

.recommendation-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.recommendation-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.recommendation-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-title, #1D1D1F);
}

.recommendation-desc {
  margin: 0 0 10px;
  color: var(--text-primary, #424245);
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.recommendation-meta {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: var(--text-secondary, #6E6E73);
}

.no-recommendation {
  padding: 20px 0;
}

.matching-card {
  margin-top: 20px;
}

.matching-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.matching-group {
  border: 1px solid #eee;
  border-radius: 8px;
  overflow: hidden;
}

.matching-group-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 12px 16px;
}

.matching-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: white;
}

.matching-items {
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.matching-item {
  cursor: pointer;
  transition: all 0.2s;
}

.matching-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.matching-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.matching-item-title {
  font-weight: 600;
  font-size: 15px;
  color: var(--text-title, #1D1D1F);
}

.matching-item-desc {
  margin: 0 0 10px;
  color: var(--text-primary, #424245);
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  font-size: 14px;
}

.matching-item-meta {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: var(--text-secondary, #6E6E73);
}

.no-matching {
  padding: 20px 0;
}
</style>
