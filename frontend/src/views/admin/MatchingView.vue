<template>
  <div class="matching-container">
    <el-card shadow="hover">
      <template #header><h2>失物招领智能匹配</h2></template>

      <div v-loading="loading">
        <el-empty v-if="!loading && matches.length === 0" description="暂无匹配结果" />

        <div v-for="(match, idx) in matches" :key="idx" class="match-item">
          <el-card shadow="hover">
            <el-row :gutter="20">
              <!-- Lost item -->
              <el-col :span="10">
                <div class="match-post lost">
                  <el-tag type="danger" size="small" style="margin-bottom: 8px;">失物</el-tag>
                  <h4>{{ match.lostPost.itemName }}</h4>
                  <p><span class="label">类别：</span>{{ match.lostPost.category }}</p>
                  <p><span class="label">地点：</span>{{ match.lostPost.location }}</p>
                  <p><span class="label">时间：</span>{{ formatTime(match.lostPost.eventTime) }}</p>
                  <p class="desc">{{ match.lostPost.description }}</p>
                </div>
              </el-col>

              <!-- Match score -->
              <el-col :span="4" class="match-score-col">
                <div class="match-score">
                  <el-progress type="circle" :percentage="match.matchScore" :width="80"
                    :color="match.matchScore >= 70 ? '#10B981' : match.matchScore >= 50 ? '#F59E0B' : '#2F6BFF'" />
                  <div class="match-reasons">
                    <el-tag v-for="r in match.matchReasons" :key="r" size="small" type="info" style="margin: 2px;">{{ r }}</el-tag>
                  </div>
                </div>
              </el-col>

              <!-- Found item -->
              <el-col :span="10">
                <div class="match-post found">
                  <el-tag type="success" size="small" style="margin-bottom: 8px;">拾物</el-tag>
                  <h4>{{ match.foundPost.itemName }}</h4>
                  <p><span class="label">类别：</span>{{ match.foundPost.category }}</p>
                  <p><span class="label">地点：</span>{{ match.foundPost.location }}</p>
                  <p><span class="label">时间：</span>{{ formatTime(match.foundPost.eventTime) }}</p>
                  <p class="desc">{{ match.foundPost.description }}</p>
                </div>
              </el-col>
            </el-row>
          </el-card>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMatchingPosts } from '../../api/admin'

const loading = ref(false)
const matches = ref([])

function formatTime(d) { return d ? new Date(d).toLocaleString('zh-CN') : '' }

async function fetchMatches() {
  loading.value = true
  try {
    const res = await getMatchingPosts()
    matches.value = res.data || []
  } finally { loading.value = false }
}

onMounted(fetchMatches)
</script>

<style scoped>
.matching-container h2 { margin: 0; font-size: 20px; }
.match-item { margin-bottom: 16px; }
.match-post h4 { margin: 0 0 8px; font-size: 16px; }
.match-post p { margin: 4px 0; font-size: 13px; color: #555; }
.match-post .label { color: #999; }
.match-post .desc { margin-top: 8px; color: #777; font-size: 12px; line-height: 1.5; }
.match-score-col { display: flex; align-items: center; justify-content: center; }
.match-score { text-align: center; }
.match-reasons { margin-top: 8px; }
</style>
