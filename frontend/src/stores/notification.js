import { defineStore } from 'pinia'
import { ref } from 'vue'
import * as notificationApi from '../api/notification'

export const useNotificationStore = defineStore('notification', () => {
    const unreadCount = ref(0)
    const notifications = ref([])

    async function fetchUnreadCount() {
        const res = await notificationApi.getUnreadCount()
        unreadCount.value = res.data
        return unreadCount.value
    }

    async function fetchNotifications() {
        const res = await notificationApi.getNotifications()
        notifications.value = res.data
        return notifications.value
    }

    async function markAsRead(id) {
        await notificationApi.markAsRead(id)
        const target = notifications.value.find(n => n.id === id)
        if (target && !target.isRead) {
            target.isRead = true
            unreadCount.value = Math.max(0, unreadCount.value - 1)
        }
    }

    function $reset() {
        unreadCount.value = 0
        notifications.value = []
    }

    return {
        unreadCount,
        notifications,
        fetchUnreadCount,
        fetchNotifications,
        markAsRead,
        $reset
    }
})
