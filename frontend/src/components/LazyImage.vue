<template>
    <div class="lazy-image-container" ref="containerRef">
        <img
            v-if="isVisible"
            :src="src"
            :alt="alt"
            class="lazy-image"
            :class="{ loaded: isLoaded }"
            @load="handleLoad"
            @error="handleError"
        />
        <div v-else class="placeholder" :style="placeholderStyle">
            <el-icon class="is-loading"><Loading /></el-icon>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { Loading } from '@element-plus/icons-vue'

const props = defineProps({
    src: String,
    alt: String,
    placeholder: {
        type: String,
        default: ''
    },
    placeholderColor: {
        type: String,
        default: '#667eea'
    }
})

const containerRef = ref(null)
const isVisible = ref(false)
const isLoaded = ref(false)

let observer = null

onMounted(() => {
    observer = new IntersectionObserver(
        (entries) => {
            entries.forEach(entry => {
                if (entry.isIntersecting) {
                    isVisible.value = true
                    observer.disconnect()
                }
            })
        },
        { rootMargin: '100px' }
    )
    if (containerRef.value) {
        observer.observe(containerRef.value)
    }
})

onUnmounted(() => {
    if (observer) {
        observer.disconnect()
    }
})

const handleLoad = () => {
    isLoaded.value = true
}

const handleError = (e) => {
    console.error('图片加载失败:', props.src)
    isLoaded.value = true
}

const placeholderStyle = {
    background: `linear-gradient(135deg, ${props.placeholderColor} 0%, #764ba2 100%)`
}
</script>

<style scoped>
.lazy-image-container {
    width: 100%;
    height: 100%;
    overflow: hidden;
    background: #f5f5f5;
    position: relative;
}

.lazy-image {
    width: 100%;
    height: 100%;
    object-fit: cover;
    opacity: 0;
    transition: opacity 0.3s ease-in-out;
}

.lazy-image.loaded {
    opacity: 1;
}

.placeholder {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
    font-size: 24px;
}

.placeholder .el-icon {
    animation: pulse 1.5s infinite;
}

@keyframes pulse {
    0%, 100% {
        opacity: 0.5;
    }
    50% {
        opacity: 1;
    }
}
</style>
