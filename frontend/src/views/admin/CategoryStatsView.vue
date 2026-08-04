<template>
  <div class="category-stats-container">
    <el-card shadow="hover">
      <template #header><h2>分类统计</h2></template>

      <div v-loading="loading">
        <el-empty v-if="!loading && categories.length === 0" description="暂无数据" />
        <el-table v-else :data="categories" stripe style="width: 100%">
          <el-table-column prop="category" label="类别名称" min-width="150" />
          <el-table-column prop="total" label="总数" width="100" sortable />
          <el-table-column prop="lost" label="失物" width="100">
            <template #default="{ row }">
              <el-tag type="danger" size="small">{{ row.lost }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="found" label="拾物" width="100">
            <template #default="{ row }">
              <el-tag type="success" size="small">{{ row.found }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="resolved" label="已解决" width="100">
            <template #default="{ row }">
              <el-tag type="info" size="small">{{ row.resolved }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="解决率" width="200">
            <template #default="{ row }">
              <el-progress
                :percentage="row.total > 0 ? Math.round(row.resolved / row.total * 100) : 0"
                :stroke-width="12"
                :color="row.total > 0 && row.resolved / row.total > 0.5 ? '#10B981' : '#F59E0B'"
              />
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCategoryStats } from '../../api/admin'

const loading = ref(false)
const categories = ref([])

async function fetchCategories() {
  loading.value = true
  try {
    const res = await getCategoryStats()
    categories.value = res.data || []
  } finally { loading.value = false }
}

onMounted(fetchCategories)
</script>

<style scoped>
.category-stats-container h2 { margin: 0; font-size: 20px; }
</style>
