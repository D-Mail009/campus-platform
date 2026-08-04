<template>
    <el-switch
        v-model="isDarkMode"
        active-text="深色"
        inactive-text="浅色"
        @change="handleToggle"
    />
</template>

<script setup>
import { computed } from 'vue'
import { useThemeStore } from '../stores/theme'

const themeStore = useThemeStore()

const isDarkMode = computed({
    get: () => themeStore.theme === 'dark',
    set: (val) => themeStore.setTheme(val ? 'dark' : 'light')
})

const handleToggle = (val) => {
    themeStore.setTheme(val ? 'dark' : 'light')
}
</script>
