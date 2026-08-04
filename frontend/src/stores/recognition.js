import { defineStore } from 'pinia'

export const useRecognitionStore = defineStore('recognition', {
    state: () => ({
        lastRecognitionResult: null,
        lastImageBase64: null
    }),

    getters: {
        hasResult: (state) => !!state.lastRecognitionResult,

        extractedItemName: (state) => {
            if (!state.lastRecognitionResult) return ''
            if (state.lastRecognitionResult.objectResult?.items?.length > 0) {
                return state.lastRecognitionResult.objectResult.items[0].keyword || ''
            }
            return ''
        },

        extractedCategory: (state) => {
            if (!state.lastRecognitionResult) return ''
            if (state.lastRecognitionResult.suggestions?.category) {
                return state.lastRecognitionResult.suggestions.category
            }
            if (state.lastRecognitionResult.objectResult?.items?.length > 0) {
                return state.lastRecognitionResult.objectResult.items[0].category || '其他'
            }
            return ''
        },

        extractedDescription: (state) => {
            if (!state.lastRecognitionResult) return ''
            const parts = []
            if (state.lastRecognitionResult.objectResult?.items?.length > 0) {
                const items = state.lastRecognitionResult.objectResult.items
                    .slice(0, 3)
                    .map(item => item.keyword)
                    .join('、')
                if (items) parts.push(items)
            }
            if (state.lastRecognitionResult.ocrResult?.words?.length > 0) {
                const words = state.lastRecognitionResult.ocrResult.words.slice(0, 10).join(' ')
                if (words) parts.push(`识别文字: ${words}`)
            }
            return parts.join('; ')
        },

        extractedColor: (state) => {
            if (!state.lastRecognitionResult) return ''
            if (state.lastRecognitionResult.imageFeature?.color) {
                return state.lastRecognitionResult.imageFeature.color
            }
            const text = state.lastRecognitionResult.objectResult?.items
                ?.map(item => item.keyword)
                ?.join(' ') || ''
            const colors = ['黑色', '白色', '红色', '蓝色', '金色', '银色', '灰色', '绿色', '紫色', '粉色']
            for (const color of colors) {
                if (text.includes(color)) {
                    return color
                }
            }
            return ''
        },

        extractedShape: (state) => {
            if (!state.lastRecognitionResult) return ''
            if (state.lastRecognitionResult.imageFeature?.shape) {
                return state.lastRecognitionResult.imageFeature.shape
            }
            return ''
        }
    },

    actions: {
        setRecognitionResult(result, imageBase64 = null) {
            this.lastRecognitionResult = result
            this.lastImageBase64 = imageBase64
        },

        clearRecognitionResult() {
            this.lastRecognitionResult = null
            this.lastImageBase64 = null
        },

        getAutoFillData() {
            return {
                itemName: this.extractedItemName,
                category: this.extractedCategory,
                description: this.extractedDescription,
                color: this.extractedColor,
                shape: this.extractedShape,
                imageBase64: this.lastImageBase64
            }
        }
    }
})