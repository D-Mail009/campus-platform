import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import MyPostsView from '../MyPostsView.vue'
import ElementPlus from 'element-plus'

vi.mock('vue-router', () => ({
    useRouter: () => ({ push: vi.fn() }),
    RouterLink: {
        template: '<a><slot /></a>',
        props: ['to']
    }
}))

vi.mock('../../api/user', () => ({
    getProfile: vi.fn(),
    updateProfile: vi.fn(),
    getMyPosts: vi.fn().mockResolvedValue({
        data: [
            {
                id: 1,
                type: 'LOST',
                itemName: '钱包',
                category: '个人物品',
                location: '图书馆',
                status: 'PUBLISHED',
                createdAt: '2024-01-15T10:30:00'
            },
            {
                id: 2,
                type: 'FOUND',
                itemName: '校园卡',
                category: '证件',
                location: '食堂',
                status: 'PENDING',
                createdAt: '2024-01-16T14:00:00'
            }
        ]
    }),
    getMyComments: vi.fn(),
    getMyNotifications: vi.fn()
}))

describe('MyPostsView', () => {
    beforeEach(() => {
        setActivePinia(createPinia())
        localStorage.clear()
        vi.clearAllMocks()
    })

    function createWrapper() {
        return mount(MyPostsView, {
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
        expect(wrapper.text()).toContain('我的发布')
    })

    it('shows type filter radio buttons', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('全部')
        expect(wrapper.text()).toContain('失物')
        expect(wrapper.text()).toContain('拾物')
    })

    it('displays posts in a table after loading', async () => {
        const wrapper = createWrapper()
        await flushPromises()
        expect(wrapper.text()).toContain('钱包')
        expect(wrapper.text()).toContain('校园卡')
        expect(wrapper.text()).toContain('图书馆')
        expect(wrapper.text()).toContain('食堂')
    })

    it('shows status tags for posts', async () => {
        const wrapper = createWrapper()
        await flushPromises()
        expect(wrapper.text()).toContain('已发布')
        expect(wrapper.text()).toContain('待审核')
    })

    it('shows back link to profile', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('返回个人中心')
    })
})
