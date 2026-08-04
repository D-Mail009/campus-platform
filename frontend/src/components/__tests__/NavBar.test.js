import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { createRouter, createWebHistory } from 'vue-router'
import ElementPlus from 'element-plus'
import NavBar from '../NavBar.vue'
import { useUserStore } from '../../stores/user'
import { useNotificationStore } from '../../stores/notification'

// Mock the notification API at module level
const mockGetUnreadCount = vi.fn().mockResolvedValue({ data: 0 })
const mockGetNotifications = vi.fn().mockResolvedValue({ data: [] })
const mockMarkAsRead = vi.fn().mockResolvedValue({})

vi.mock('../../api/notification', () => ({
    getUnreadCount: (...args) => mockGetUnreadCount(...args),
    getNotifications: (...args) => mockGetNotifications(...args),
    markAsRead: (...args) => mockMarkAsRead(...args)
}))

vi.mock('../../api/auth', () => ({
    login: vi.fn(),
    register: vi.fn()
}))

vi.mock('../../api/user', () => ({
    getProfile: vi.fn(),
    updateProfile: vi.fn()
}))

const routes = [
    { path: '/', name: 'Home', component: { template: '<div>Home</div>' } },
    { path: '/login', name: 'Login', component: { template: '<div>Login</div>' } },
    { path: '/register', name: 'Register', component: { template: '<div>Register</div>' } },
    { path: '/publish', name: 'Publish', component: { template: '<div>Publish</div>' } },
    { path: '/profile', name: 'Profile', component: { template: '<div>Profile</div>' } },
    { path: '/my-posts', name: 'MyPosts', component: { template: '<div>MyPosts</div>' } },
    { path: '/my-comments', name: 'MyComments', component: { template: '<div>MyComments</div>' } },
    { path: '/my-notifications', name: 'MyNotifications', component: { template: '<div>Notifications</div>' } },
    { path: '/admin/pending', name: 'AdminPending', component: { template: '<div>Admin</div>' } }
]

function createTestRouter() {
    return createRouter({
        history: createWebHistory(),
        routes
    })
}

describe('NavBar', () => {
    let pinia
    let router

    beforeEach(() => {
        vi.useFakeTimers()
        pinia = createPinia()
        setActivePinia(pinia)
        router = createTestRouter()
        localStorage.clear()
        mockGetUnreadCount.mockResolvedValue({ data: 0 })
    })

    afterEach(() => {
        vi.useRealTimers()
        vi.restoreAllMocks()
    })

    function mountNavBar() {
        return mount(NavBar, {
            global: {
                plugins: [pinia, router, ElementPlus]
            },
            attachTo: document.body
        })
    }

    function loginUser(overrides = {}) {
        const userStore = useUserStore()
        const userData = { name: '张三', role: 'USER', studentId: '2021001', ...overrides }
        userStore.token = 'test-token'
        userStore.user = userData
        localStorage.setItem('token', 'test-token')
        localStorage.setItem('user', JSON.stringify(userData))
    }

    it('renders app title linking to home', () => {
        const wrapper = mountNavBar()
        expect(wrapper.find('.app-title').text()).toBe('校园失物招领')
        wrapper.unmount()
    })

    it('shows login and register links when not logged in', () => {
        const wrapper = mountNavBar()
        const text = wrapper.text()
        expect(text).toContain('登录')
        expect(text).toContain('注册')
        wrapper.unmount()
    })

    it('does not show logout when not logged in', () => {
        const wrapper = mountNavBar()
        // Sub-menu doesn't exist at all when not logged in
        const subMenu = wrapper.findComponent({ name: 'ElSubMenu' })
        expect(subMenu.exists()).toBe(false)
        wrapper.unmount()
    })

    it('shows user name when logged in', () => {
        loginUser()
        const wrapper = mountNavBar()
        expect(wrapper.find('.user-name').text()).toBe('张三')
        wrapper.unmount()
    })

    it('shows notification bell when logged in', () => {
        loginUser()
        const wrapper = mountNavBar()
        expect(wrapper.find('.notification-badge').exists()).toBe(true)
        wrapper.unmount()
    })

    it('shows 发布信息 navigation link', () => {
        const wrapper = mountNavBar()
        expect(wrapper.text()).toContain('发布信息')
        wrapper.unmount()
    })

    it('renders sub-menu for logged in user', () => {
        loginUser()
        const wrapper = mountNavBar()
        const subMenu = wrapper.findComponent({ name: 'ElSubMenu' })
        expect(subMenu.exists()).toBe(true)
        wrapper.unmount()
    })

    it('renders admin menu item for admin users (in DOM)', () => {
        loginUser({ role: 'ADMIN' })
        const wrapper = mountNavBar()
        // The admin menu item is rendered inside the sub-menu popup (teleported to body)
        const adminItems = document.querySelectorAll('.el-menu-item')
        const adminItem = Array.from(adminItems).find(el => el.textContent.includes('管理后台'))
        expect(adminItem).toBeTruthy()
        wrapper.unmount()
    })

    it('does not render admin menu item for regular users', () => {
        loginUser({ role: 'USER' })
        const wrapper = mountNavBar()
        const allItems = document.querySelectorAll('.el-menu-item')
        const adminItem = Array.from(allItems).find(el => el.textContent.includes('管理后台'))
        expect(adminItem).toBeFalsy()
        wrapper.unmount()
    })

    it('displays unread notification count badge', async () => {
        loginUser()
        const notificationStore = useNotificationStore()
        notificationStore.unreadCount = 5
        const wrapper = mountNavBar()
        await wrapper.vm.$nextTick()
        const badge = wrapper.findComponent({ name: 'ElBadge' })
        expect(badge.exists()).toBe(true)
        expect(badge.props('value')).toBe(5)
        expect(badge.props('hidden')).toBe(false)
        wrapper.unmount()
    })

    it('hides badge when unread count is 0', async () => {
        loginUser()
        const notificationStore = useNotificationStore()
        notificationStore.unreadCount = 0
        const wrapper = mountNavBar()
        await wrapper.vm.$nextTick()
        const badge = wrapper.findComponent({ name: 'ElBadge' })
        expect(badge.exists()).toBe(true)
        expect(badge.props('hidden')).toBe(true)
        wrapper.unmount()
    })

    it('starts polling for unread count on mount when logged in', () => {
        loginUser()
        const notificationStore = useNotificationStore()
        const fetchSpy = vi.spyOn(notificationStore, 'fetchUnreadCount')
        const wrapper = mountNavBar()
        expect(fetchSpy).toHaveBeenCalledTimes(1)
        wrapper.unmount()
    })

    it('polls periodically for unread count', async () => {
        loginUser()
        const notificationStore = useNotificationStore()
        const fetchSpy = vi.spyOn(notificationStore, 'fetchUnreadCount')
        const wrapper = mountNavBar()
        expect(fetchSpy).toHaveBeenCalledTimes(1)

        await vi.advanceTimersByTime(30000)
        expect(fetchSpy).toHaveBeenCalledTimes(2)

        await vi.advanceTimersByTime(30000)
        expect(fetchSpy).toHaveBeenCalledTimes(3)
        wrapper.unmount()
    })

    it('does not poll when not logged in', () => {
        const notificationStore = useNotificationStore()
        const fetchSpy = vi.spyOn(notificationStore, 'fetchUnreadCount')
        const wrapper = mountNavBar()
        expect(fetchSpy).not.toHaveBeenCalled()

        vi.advanceTimersByTime(60000)
        expect(fetchSpy).not.toHaveBeenCalled()
        wrapper.unmount()
    })

    it('stops polling on unmount', async () => {
        loginUser()
        const notificationStore = useNotificationStore()
        const fetchSpy = vi.spyOn(notificationStore, 'fetchUnreadCount')
        const wrapper = mountNavBar()
        expect(fetchSpy).toHaveBeenCalledTimes(1)

        wrapper.unmount()
        await vi.advanceTimersByTime(60000)
        expect(fetchSpy).toHaveBeenCalledTimes(1)
    })

    it('clears auth and resets notification store on logout', async () => {
        loginUser()
        const userStore = useUserStore()
        const notificationStore = useNotificationStore()
        notificationStore.unreadCount = 3

        const wrapper = mountNavBar()
        await router.isReady()

        // Find logout in the teleported sub-menu popup
        const allItems = document.querySelectorAll('.el-menu-item')
        const logoutItem = Array.from(allItems).find(el => el.textContent.includes('退出登录'))
        expect(logoutItem).toBeTruthy()
        logoutItem.click()

        // Wait for async logout
        await vi.runAllTimersAsync()
        await wrapper.vm.$nextTick()

        expect(userStore.isLoggedIn).toBe(false)
        expect(userStore.token).toBe('')
        expect(userStore.user).toBeNull()
        expect(notificationStore.unreadCount).toBe(0)
        wrapper.unmount()
    })
})
