<template>
  <div class="search-bar">
    <div class="search-row">
      <el-input
        v-model="keyword"
        placeholder="搜索物品名称或描述..."
        clearable
        prefix-icon="Search"
        class="search-input"
        size="large"
        @keyup.enter="handleSearch"
        @clear="handleSearch"
      />
      <el-button type="primary" size="large" @click="handleSearch">搜索</el-button>
      <el-button size="large" @click="toggleAdvanced">
        {{ showAdvanced ? '收起' : '筛选' }}
      </el-button>
    </div>

    <transition name="slide-fade">
      <div v-if="showAdvanced" class="advanced-filters">
        <el-form :model="filters" inline>
          <el-form-item label="信息类型">
            <el-select v-model="filters.type" placeholder="全部" clearable>
              <el-option label="失物" value="LOST" />
              <el-option label="拾物" value="FOUND" />
            </el-select>
          </el-form-item>

          <el-form-item label="物品类别">
            <el-select v-model="filters.category" placeholder="全部" clearable>
              <el-option
                v-for="cat in categories"
                :key="cat"
                :label="cat"
                :value="cat"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="地点">
            <el-input
              v-model="filters.location"
              placeholder="输入地点"
              clearable
            />
          </el-form-item>

          <el-form-item label="时间范围">
            <el-date-picker
              v-model="filters.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="handleSearch">筛选</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'

const emit = defineEmits(['search'])

const keyword = ref('')
const showAdvanced = ref(false)

const categories = [
  '电子产品', '证件', '钥匙', '书籍', '衣物', '个人物品', '其他'
]

const filters = reactive({
  type: '',
  category: '',
  location: '',
  dateRange: null
})

function toggleAdvanced() {
  showAdvanced.value = !showAdvanced.value
}

function handleSearch() {
  const params = {}
  if (keyword.value) params.keyword = keyword.value
  if (filters.type) params.type = filters.type
  if (filters.category) params.category = filters.category
  if (filters.location) params.location = filters.location
  if (filters.dateRange && filters.dateRange.length === 2) {
    params.startDate = filters.dateRange[0]
    params.endDate = filters.dateRange[1]
  }
  emit('search', params)
}

function handleReset() {
  keyword.value = ''
  filters.type = ''
  filters.category = ''
  filters.location = ''
  filters.dateRange = null
  emit('search', {})
}
</script>

<style scoped>
.search-bar {
  margin-bottom: 32px;
}

.search-row {
  display: flex;
  gap: 12px;
  align-items: center;
}

.search-input {
  flex: 1;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 980px !important;
  padding: 4px 20px;
  background: #fff;
}

.advanced-filters {
  margin-top: 20px;
  padding: 24px;
  background: #fff;
  border-radius: var(--apple-radius, 18px);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.slide-fade-enter-active {
  transition: all 0.3s cubic-bezier(0.25, 0.1, 0.25, 1);
}

.slide-fade-leave-active {
  transition: all 0.2s cubic-bezier(0.25, 0.1, 0.25, 1);
}

.slide-fade-enter-from,
.slide-fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>
