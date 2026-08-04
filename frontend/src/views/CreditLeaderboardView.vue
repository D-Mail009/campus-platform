<template>
    <div class="leaderboard-page">
        <el-card class="header-card">
            <div class="header-content">
                <div class="title-section">
                    <h2>🏆 信用积分排行榜</h2>
                    <p class="subtitle">积极帮助他人，提升信用等级</p>
                </div>
                <div class="current-rank" v-if="currentUserRank">
                    <span class="label">我的排名</span>
                    <span class="rank-number">#{{ currentUserRank }}</span>
                </div>
            </div>
        </el-card>

        <el-card>
            <template #header>
                <el-tabs v-model="activeTab" @tab-change="handleTabChange">
                    <el-tab-pane label="周榜" name="weekly">
                        <template #label>
                            <span class="tab-label">
                                <el-icon><Calendar /></el-icon>
                                本周排行
                            </span>
                        </template>
                    </el-tab-pane>
                    <el-tab-pane label="月榜" name="monthly">
                        <template #label>
                            <span class="tab-label">
                                <el-icon><Calendar /></el-icon>
                                本月排行
                            </span>
                        </template>
                    </el-tab-pane>
                    <el-tab-pane label="总榜" name="alltime">
                        <template #label>
                            <span class="tab-label">
                                <el-icon><Trophy /></el-icon>
                                总积分榜
                            </span>
                        </template>
                    </el-tab-pane>
                </el-tabs>
            </template>

            <div v-loading="loading">
                <div v-if="leaderboardList.length > 0">
                    <div class="top-three" v-if="activeTab !== 'alltime' || leaderboardList.length >= 3">
                        <div
                            v-for="(user, index) in topThree"
                            :key="user.userId"
                            class="top-item"
                            :class="'rank-' + (index + 1)"
                        >
                            <div class="crown" v-if="index < 3">👑</div>
                            <div class="avatar-wrapper">
                                <el-avatar :size="60" :src="user.avatar">
                                    {{ user.name?.charAt(0) }}
                                </el-avatar>
                                <div class="rank-badge">{{ user.rank }}</div>
                            </div>
                            <div class="user-info">
                                <div class="name">{{ user.name }}</div>
                                <div class="level" v-if="user.levelName">{{ user.levelName }}</div>
                            </div>
                            <div class="credit-change" v-if="activeTab !== 'alltime'">
                                +{{ user.change }}
                            </div>
                            <div class="credit-total" v-else>
                                {{ user.credit }}
                            </div>
                        </div>
                    </div>

                    <el-divider v-if="leaderboardList.length > 3">
                        <el-icon><More /></el-icon>
                    </el-divider>

                    <div class="rank-list">
                        <el-card
                            v-for="user in restList"
                            :key="user.userId"
                            shadow="hover"
                            class="rank-item"
                            :class="{ 'is-me': user.userId === currentUserId }"
                        >
                            <div class="item-rank">{{ user.rank }}</div>
                            <el-avatar :size="40" :src="user.avatar">
                                {{ user.name?.charAt(0) }}
                            </el-avatar>
                            <div class="item-info">
                                <div class="item-name">
                                    {{ user.name }}
                                    <el-tag v-if="user.levelName" size="small" type="warning">
                                        {{ user.levelName }}
                                    </el-tag>
                                </div>
                            </div>
                            <div class="item-credit">
                                <span v-if="activeTab !== 'alltime'" class="change">+{{ user.change }}</span>
                                <span v-else class="total">{{ user.credit }}</span>
                            </div>
                        </el-card>
                    </div>
                </div>

                <el-empty v-else description="暂无排行数据" />
            </div>
        </el-card>

        <el-card class="rules-card">
            <template #header>
                <h3>📖 积分规则</h3>
            </template>
            <el-descriptions :column="1" border>
                <el-descriptions-item label="发布失物">
                    <el-tag size="small" type="success">+5 积分</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="物品被认领">
                    <el-tag size="small" type="success">+20 积分</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="每日签到">
                    <el-tag size="small" type="success">+2~20 积分</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="申诉成功">
                    <el-tag size="small" type="success">+20 积分</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="违规被投诉">
                    <el-tag size="small" type="danger">-10~50 积分</el-tag>
                </el-descriptions-item>
            </el-descriptions>

            <el-divider />

            <h4>🏅 等级权益</h4>
            <el-row :gutter="20" class="level-grid">
                <el-col :span="8">
                    <div class="level-item">
                        <span class="level-name">普通用户</span>
                        <span class="level-range">0-20分</span>
                    </div>
                </el-col>
                <el-col :span="8">
                    <div class="level-item">
                        <span class="level-name">铜牌用户</span>
                        <span class="level-range">21-50分</span>
                    </div>
                </el-col>
                <el-col :span="8">
                    <div class="level-item">
                        <span class="level-name">银牌用户</span>
                        <span class="level-range">51-100分</span>
                    </div>
                </el-col>
                <el-col :span="12">
                    <div class="level-item highlight">
                        <span class="level-name">金牌用户</span>
                        <span class="level-range">101-200分 · 无需审核</span>
                    </div>
                </el-col>
                <el-col :span="12">
                    <div class="level-item highlight diamond">
                        <span class="level-name">钻石用户</span>
                        <span class="level-range">201+分 · 置顶特权</span>
                    </div>
                </el-col>
            </el-row>
        </el-card>
    </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Calendar, Trophy, More } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getWeeklyLeaderboard, getMonthlyLeaderboard, getAllTimeLeaderboard } from '@/api/credit'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const activeTab = ref('weekly')
const loading = ref(false)
const leaderboardData = ref([])
const currentUserId = ref(null)

const currentUserRank = computed(() => {
    const list = leaderboardData.value
    const user = list.find(u => u.userId === currentUserId.value)
    return user?.rank
})

const topThree = computed(() => {
    return leaderboardData.value.slice(0, 3)
})

const restList = computed(() => {
    return leaderboardData.value.slice(3)
})

const leaderboardList = computed(() => leaderboardData.value)

async function loadLeaderboard() {
    loading.value = true
    try {
        let res
        switch (activeTab.value) {
            case 'weekly':
                res = await getWeeklyLeaderboard()
                break
            case 'monthly':
                res = await getMonthlyLeaderboard()
                break
            case 'alltime':
                res = await getAllTimeLeaderboard()
                break
        }
        if (res.data && res.data.list) {
            leaderboardData.value = res.data.list
        }
    } catch (err) {
        ElMessage.error('加载排行榜失败')
    } finally {
        loading.value = false
    }
}

function handleTabChange() {
    loadLeaderboard()
}

onMounted(() => {
    currentUserId.value = userStore.userId
    loadLeaderboard()
})
</script>

<style scoped>
.leaderboard-page {
    padding: 20px;
    max-width: 800px;
    margin: 0 auto;
}

.header-card {
    margin-bottom: 20px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
}

.header-content {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.title-section h2 {
    margin: 0 0 8px;
    font-size: 24px;
}

.subtitle {
    margin: 0;
    opacity: 0.9;
    font-size: 14px;
}

.current-rank {
    text-align: center;
}

.current-rank .label {
    display: block;
    font-size: 12px;
    opacity: 0.8;
}

.current-rank .rank-number {
    display: block;
    font-size: 28px;
    font-weight: bold;
}

.tab-label {
    display: flex;
    align-items: center;
    gap: 6px;
}

.top-three {
    display: flex;
    justify-content: center;
    gap: 20px;
    padding: 20px 0;
}

.top-item {
    text-align: center;
    position: relative;
    padding: 15px;
    border-radius: 12px;
    background: #f8f9fa;
    min-width: 140px;
}

.top-item.rank-1 {
    background: linear-gradient(135deg, #ffd700 0%, #ffb347 100%);
    order: 2;
}

.top-item.rank-2 {
    background: linear-gradient(135deg, #c0c0c0 0%, #a0a0a0 100%);
    order: 1;
}

.top-item.rank-3 {
    background: linear-gradient(135deg, #cd7f32 0%, #a0522d 100%);
    order: 3;
}

.crown {
    font-size: 24px;
    position: absolute;
    top: -12px;
    left: 50%;
    transform: translateX(-50%);
}

.avatar-wrapper {
    position: relative;
    display: inline-block;
}

.rank-badge {
    position: absolute;
    bottom: -5px;
    right: -5px;
    background: #333;
    color: white;
    width: 24px;
    height: 24px;
    border-radius: 50%;
    font-size: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-weight: bold;
}

.user-info {
    margin-top: 10px;
}

.user-info .name {
    font-weight: 600;
    font-size: 14px;
}

.user-info .level {
    font-size: 12px;
    color: #666;
    margin-top: 4px;
}

.credit-change,
.credit-total {
    margin-top: 8px;
    font-size: 18px;
    font-weight: bold;
    color: #333;
}

.rank-list {
    display: flex;
    flex-direction: column;
    gap: 10px;
}

.rank-item {
    display: flex;
    align-items: center;
    padding: 12px;
    transition: all 0.2s;
}

.rank-item:hover {
    transform: translateX(4px);
}

.rank-item.is-me {
    background: #ecf5ff;
    border: 1px solid #409eff;
}

.item-rank {
    width: 30px;
    font-size: 16px;
    font-weight: bold;
    color: #666;
    text-align: center;
}

.item-info {
    flex: 1;
    margin-left: 12px;
}

.item-name {
    font-weight: 500;
    display: flex;
    align-items: center;
    gap: 8px;
}

.item-credit {
    text-align: right;
    font-weight: bold;
}

.item-credit .change {
    color: #67c23a;
    font-size: 16px;
}

.item-credit .total {
    color: #333;
    font-size: 16px;
}

.rules-card {
    margin-top: 20px;
}

.level-grid {
    margin-top: 16px;
}

.level-item {
    padding: 12px;
    background: #f5f7fa;
    border-radius: 8px;
    text-align: center;
}

.level-item.highlight {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
}

.level-item.highlight.diamond {
    background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.level-name {
    display: block;
    font-weight: 600;
    margin-bottom: 4px;
}

.level-range {
    font-size: 12px;
    opacity: 0.8;
}
</style>
