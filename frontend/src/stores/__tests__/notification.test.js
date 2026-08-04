import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useNotificationStore } from '../notification'

vi.mock('../../api/notification', () => ({
    getNotifications: vi.fn(),
    markAsRead: vi.fn(),
    getUnreadCount: vi.fn()
}))

import * as notificationApi from '../../api/notification'

describe('useNotificationStore', () => {
    beforeEach(() => {
        setActivePinia(createPinia())
        vi.clearAllMocks()
    })

    it('initializes with zero unread count and empty notifications', () => {
        const store = useNotificationStore()
        expect(store.unreadCount).toBe(0)
        expect(store.notifications).toEqual([])
    })

    it('fetchUnreadCount updates unreadCount', async () => {
        notificationApi.getUnreadCount.mockResolvedValue({ data: 5 })
        const store = useNotificationStore()
        const count = await store.fetchUnreadCount()
        expect(count).toBe(5)
        expect(store.unreadCount).toBe(5)
    })

    it('fetchNotifications updates notifications list', async () => {
        const mockNotifications = [
            { id: 1, title: 'Test', isRead: false },
            { id: 2, title: 'Test2', isRead: true }
        ]
        notificationApi.getNotifications.mockResolvedValue({ data: mockNotifications })
        const store = useNotificationStore()
        const result = await store.fetchNotifications()
        expect(result).toEqual(mockNotifications)
        expect(store.notifications).toHaveLength(2)
    })

    it('markAsRead updates local state and decrements unread count', async () => {
        notificationApi.markAsRead.mockResolvedValue({})
        const store = useNotificationStore()
        store.unreadCount = 3
        store.notifications = [
            { id: 1, title: 'N1', isRead: false },
            { id: 2, title: 'N2', isRead: false }
        ]

        await store.markAsRead(1)
        expect(notificationApi.markAsRead).toHaveBeenCalledWith(1)
        expect(store.notifications[0].isRead).toBe(true)
        expect(store.unreadCount).toBe(2)
    })

    it('markAsRead does not decrement if already read', async () => {
        notificationApi.markAsRead.mockResolvedValue({})
        const store = useNotificationStore()
        store.unreadCount = 2
        store.notifications = [{ id: 1, title: 'N1', isRead: true }]

        await store.markAsRead(1)
        expect(store.unreadCount).toBe(2)
    })

    it('markAsRead does not go below zero', async () => {
        notificationApi.markAsRead.mockResolvedValue({})
        const store = useNotificationStore()
        store.unreadCount = 0
        store.notifications = [{ id: 1, title: 'N1', isRead: false }]

        await store.markAsRead(1)
        expect(store.unreadCount).toBe(0)
    })

    it('$reset clears all state', () => {
        const store = useNotificationStore()
        store.unreadCount = 5
        store.notifications = [{ id: 1 }]
        store.$reset()
        expect(store.unreadCount).toBe(0)
        expect(store.notifications).toEqual([])
    })
})
