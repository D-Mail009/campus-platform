import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({
    baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
    timeout: 15000
})

// Request interceptor: inject Bearer token
request.interceptors.request.use(
    (config) => {
        const isFormData = typeof FormData !== 'undefined' && config.data instanceof FormData

        config.headers = config.headers || {}

        if (isFormData) {
            delete config.headers['Content-Type']
            delete config.headers['content-type']
        } else if (!config.headers['Content-Type'] && !config.headers['content-type']) {
            config.headers['Content-Type'] = 'application/json;charset=UTF-8'
        }

        const token = localStorage.getItem('token')
        if (token) {
            config.headers.Authorization = `Bearer ${token}`
        }
        return config
    },
    (error) => {
        return Promise.reject(error)
    }
)

// Response interceptor: handle errors and 401 redirect
request.interceptors.response.use(
    (response) => {
        return response.data
    },
    (error) => {
        const showError = error.config?.showError !== false
        
        if (error.response) {
            const { status, data } = error.response
            const message = data?.message || '请求失败'

            switch (status) {
                case 401:
                    localStorage.removeItem('token')
                    localStorage.removeItem('user')
                    if (showError) {
                        ElMessage.error('登录已过期，请重新登录')
                        router.push('/login')
                    }
                    break
                case 403:
                    if (showError) {
                        ElMessage.error('权限不足，无法访问')
                    }
                    break
                case 404:
                    if (showError) {
                        ElMessage.error('请求的资源不存在')
                    }
                    break
                case 409:
                    if (showError) {
                        ElMessage.error(message)
                    }
                    break
                case 429:
                    if (showError) {
                        ElMessage.error(message)
                    }
                    break
                default:
                    if (showError) {
                        ElMessage.error(message)
                    }
            }
        } else if (error.code === 'ECONNABORTED') {
            if (showError) {
                ElMessage.error('请求超时，请稍后重试')
            }
        } else if (error.code === 'ERR_NETWORK' || error.message?.includes('Network Error')) {
            if (showError) {
                ElMessage.error('网络连接失败，请检查网络')
            }
        } else {
            console.error('Request error:', error)
        }
        return Promise.reject(error)
    }
)

export default request
