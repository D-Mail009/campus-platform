<template>
  <el-tag :type="tagType" size="small" :class="['credit-badge', level === '卓越' ? 'outstanding' : '']">
    {{ label }}
  </el-tag>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  level: {
    type: String,
    default: ''
  }
})

const levelMap = {
  '差': { label: '⚠️ 低信用', type: 'danger' },
  '一般': { label: '普通', type: 'info' },
  '良好': { label: '⭐ 良好', type: '' },
  '优秀': { label: '⭐⭐ 优秀', type: 'success' },
  '卓越': { label: '⭐⭐⭐ 卓越', type: '' }
}

const config = computed(() => levelMap[props.level] || { label: props.level || '未知', type: 'info' })
const label = computed(() => config.value.label)
const tagType = computed(() => config.value.type)
</script>

<style scoped>
.credit-badge {
  margin-left: 8px;
}

.credit-badge.outstanding {
  --el-tag-bg-color: #F3EAFF;
  --el-tag-border-color: #C4B5FD;
  --el-tag-text-color: #7C3AED;
}
</style>
