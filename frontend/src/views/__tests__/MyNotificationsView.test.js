import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import MyNotificationsView from '../MyNotificationsView.vue'
import ElementPlus from 'element-plus'

vi.mock('vue-router', () => ({
    useRouter: () => ({ push: vi.fn() }),
    RouterLink: {
        template: '<a><slot /></a>',
        props: ['to']
    }
}))

vi.mock('../../api/notification', () => ({
    getNotifications: vi.fn().mockResolvedValue({
        data: [
            {
                id: 1,
                type: 'COMMENT',
                title: '新评论通知',
                content: '有人评论了你的帖子',
                isRead: false,
                createdAt: '2024-01-16T14:00:00'
            },
            {
                id: 2,
                type: 'SYSTEM',
                title: '系统公告',
                content: '系统将于今晚维护',
                isRead: true,
                createdAt: '2024-01-15T10:30:00'
            },
            {
                id: 3,
                type: 'CREDIT',
                title: '积分变动',
                content: '你的信用积分增加了10分',
                isRead: false,
                createdAt: '2024-01-14T08:00:00'
            }
        ]
    }),
    markAsRead: vi.fn().mockResolvedValue({}),
    getUnreadCount: vi.fn().mockResolvedValue({ data: 2 })
}))

describe('MyNotificationsView', () => {
    beforeEach(() => {
        setActivePinia(createPinia())
        localStorage.clear()
        vi.clearAllMocks()
    })

    function createWrapper() {
        return mount(MyNotificationsView, {
            global: {
                plugins: [createPinia(), ElementPlus],
                stubs: {
                    RouterLink: {
                        template: '<a><slot /></a>',
                        props: ['to']
                    }
                }
            }
        })
    }

    it('renders the page title', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('我的通知')
    })

    it('displays notifications after loading', async () => {
        const wrapper = createWrapper()
        await flushPromises()
        expect(wrapper.text()).toContain('新评论通知')
        expect(wrapper.text()).toContain('有人评论了你的帖子')
        expect(wrapper.text()).toContain('系统公告')
        expect(wrapper.text()).toContain('积分变动')
    })

    it('shows type tags for notifications', async () => {
        const wrapper = createWrapper()
        await flushPromises()
        expect(wrapper.text()).toContain('评论')
        expect(wrapper.text()).toContain('系统')
        expect(wrapper.text()).toContain('积分')
    })

    it('applies unread styling to unread notifications', async () => {
        const wrapper = createWrapper()
        await flushPromises()
        const unreadItems = wrapper.findAll('.notification-item.unread')
        expect(unreadItems.length).toBe(2)
    })

    it('shows back link to profile', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('返回个人中心')
    })
})
