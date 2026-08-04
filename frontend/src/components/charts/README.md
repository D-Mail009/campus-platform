# 图表组件库

基于 ECharts 封装的 Vue 3 图表组件，提供简单易用的数据可视化功能。

## 组件列表

### LineChart - 折线图

用于展示趋势数据。

```vue
<template>
  <LineChart :data="chartData" height="400px" />
</template>

<script setup>
import LineChart from '@/components/charts/LineChart.vue'

const chartData = {
  xAxis: ['1/1', '1/2', '1/3', '1/4', '1/5'],
  series: [
    {
      name: '失物信息',
      data: [10, 15, 13, 20, 18],
      color: '#F59E0B',
      area: true  // 显示面积图
    },
    {
      name: '拾物信息',
      data: [8, 12, 15, 14, 16],
      color: '#10B981',
      area: true
    }
  ]
}
</script>
```

### BarChart - 柱状图

用于展示对比数据。

```vue
<template>
  <BarChart :data="chartData" height="350px" />
</template>

<script setup>
import BarChart from '@/components/charts/BarChart.vue'

const chartData = {
  xAxis: ['失物信息', '拾物信息'],
  data: [120, 95],
  colors: ['#F59E0B', '#10B981'],
  barWidth: '50%',
  showLabel: true
}
</script>
```

### PieChart - 饼图

用于展示占比数据。

```vue
<template>
  <PieChart :data="chartData" height="350px" />
</template>

<script setup>
import PieChart from '@/components/charts/PieChart.vue'

const chartData = {
  data: [
    { name: '电子产品', value: 45, color: '#2F6BFF' },
    { name: '证件卡类', value: 30, color: '#F59E0B' },
    { name: '生活用品', value: 25, color: '#10B981' }
  ],
  radius: ['40%', '70%'],  // 环形图
  center: ['50%', '50%']
}
</script>
```

## Props

### 通用 Props

所有图表组件都支持以下 props：

- `data` (Object, required): 图表数据
- `width` (String, default: '100%'): 图表宽度
- `height` (String, default: '400px'): 图表高度

## 特性

- 响应式设计，自动适配容器大小
- 支持窗口 resize 事件
- 自动清理资源，防止内存泄漏
- 数据变化自动更新图表

## 使用示例

完整示例请参考 `views/admin/StatisticsView.vue`
