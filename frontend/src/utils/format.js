// 时间格式化工具函数
export function formatTime(dateStr) {
    if (!dateStr) return '-'
    try {
        return new Date(dateStr).toLocaleString('zh-CN')
    } catch (e) {
        console.error('Date format error:', e)
        return '-'
    }
}

export function formatDate(dateStr) {
    if (!dateStr) return '-'
    try {
        return new Date(dateStr).toLocaleDateString('zh-CN')
    } catch (e) {
        console.error('Date format error:', e)
        return '-'
    }
}

export function formatDateTime(dateStr) {
    if (!dateStr) return '-'
    try {
        const date = new Date(dateStr)
        const year = date.getFullYear()
        const month = String(date.getMonth() + 1).padStart(2, '0')
        const day = String(date.getDate()).padStart(2, '0')
        const hours = String(date.getHours()).padStart(2, '0')
        const minutes = String(date.getMinutes()).padStart(2, '0')
        return `${year}-${month}-${day} ${hours}:${minutes}`
    } catch (e) {
        console.error('Date format error:', e)
        return '-'
    }
}

// 状态文本映射
export function getStatusText(status, type = 'default') {
    const statusMaps = {
        default: {
            'PENDING': '待审核',
            'PUBLISHED': '已发布',
            'REJECTED': '已拒绝',
            'CANCELLED': '已取消',
            'ONGOING': '进行中',
            'ENDED': '已结束'
        },
        claim: {
            'PENDING': '待审核',
            'APPROVED': '已通过',
            'REJECTED': '已拒绝',
            'COMPLETED': '已完成'
        },
        registration: {
            'PENDING': '待审核',
            'APPROVED': '已通过',
            'REJECTED': '已拒绝',
            'ATTENDED': '已签到',
            'CANCELLED': '已取消'
        },
        credit: {
            'PENDING': '待审核',
            'APPROVED': '已通过',
            'REJECTED': '已拒绝'
        }
    }
    return statusMaps[type]?.[status] || status
}

export function getStatusType(status, type = 'default') {
    const typeMaps = {
        default: {
            'PENDING': 'warning',
            'PUBLISHED': 'success',
            'REJECTED': 'danger',
            'CANCELLED': 'info',
            'ONGOING': 'primary',
            'ENDED': 'info'
        },
        claim: {
            'PENDING': 'warning',
            'APPROVED': 'success',
            'REJECTED': 'danger',
            'COMPLETED': 'success'
        },
        registration: {
            'PENDING': 'warning',
            'APPROVED': 'success',
            'REJECTED': 'danger',
            'ATTENDED': 'primary',
            'CANCELLED': 'info'
        },
        credit: {
            'PENDING': 'warning',
            'APPROVED': 'success',
            'REJECTED': 'danger'
        }
    }
    return typeMaps[type]?.[status] || 'info'
}

// 字符串处理工具
export function truncateText(text, maxLength = 50) {
    if (!text) return '-'
    return text.length > maxLength ? text.substring(0, maxLength) + '...' : text
}

export function normalizeText(value) {
    const text = (value ?? '').toString()
    return text || '-'
}

// 数字格式化
export function formatNumber(num) {
    if (num === null || num === undefined || isNaN(num)) return '0'
    return num.toString()
}

// 金额格式化
export function formatPrice(price) {
    if (price === null || price === undefined) return '¥0.00'
    return `¥${Number(price).toFixed(2)}`
}

// 数组工具
export function arrayToCommaString(arr) {
    if (!arr || arr.length === 0) return ''
    return arr.join(',')
}

export function commaStringToArray(str) {
    if (!str) return []
    return str.split(',').filter(item => item.trim())
}

// 图片URL处理
export function getImageUrl(url) {
    if (!url) return ''
    if (url.startsWith('http')) return url
    if (url.startsWith('/uploads/')) return url
    if (url.startsWith('/')) return `/uploads${url}`
    return `/uploads/${url}`
}

// 错误处理
export function handleError(err, defaultMessage = '操作失败') {
    console.error('Error:', err)
    const message = err.response?.data?.message || 
                   err.message || 
                   defaultMessage
    return message
}