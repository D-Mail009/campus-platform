import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import MyCommentsView from '../MyCommentsView.vue'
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
    getMyPosts: vi.fn(),
    getMyComments: vi.fn().mockResolvedValue({
        data: [
            {
                id: 1,
                postId: 10,
                content: '我在图书馆看到过类似的物品',
                createdAt: '2024-01-15T10:30:00'
            },
            {
                id: 2,
                postId: 20,
                content: '请问是什么颜色的？',
                createdAt: '2024-01-16T14:00:00'
            }
        ]
    }),
    getMyNotifications: vi.fn()
}))

describe('MyCommentsView', () => {
    beforeEach(() => {
        setActivePinia(createPinia())
        localStorage.clear()
        vi.clearAllMocks()
    })

    function createWrapper() {
        return mount(MyCommentsView, {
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
        expect(wrapper.text()).toContain('我的留言')
    })

    it('displays comments after loading', async () => {
        const wrapper = createWrapper()
        await flushPromises()
        expect(wrapper.text()).toContain('我在图书馆看到过类似的物品')
        expect(wrapper.text()).toContain('请问是什么颜色的？')
    })

    it('shows link to view associated post', async () => {
        const wrapper = createWrapper()
        await flushPromises()
        expect(wrapper.text()).toContain('查看帖子')
    })

    it('shows back link to profile', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('返回个人中心')
    })
})
