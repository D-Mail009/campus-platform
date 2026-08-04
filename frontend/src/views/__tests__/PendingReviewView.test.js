import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import PendingReviewView from '../admin/PendingReviewView.vue'
import ElementPlus from 'element-plus'

const mockGetPendingPosts = vi.fn().mockResolvedValue({
    data: [
        {
            id: 1,
            type: 'LOST',
            itemName: '钱包',
            category: '个人物品',
            location: '图书馆',
            publisherName: '张三',
            createdAt: '2024-01-15T10:30:00'
        },
        {
            id: 2,
            type: 'FOUND',
            itemName: '校园卡',
            category: '证件',
            location: '食堂',
            publisherName: '李四',
            createdAt: '2024-01-16T14:00:00'
        }
    ]
})
const mockApprovePost = vi.fn().mockResolvedValue({})
const mockRejectPost = vi.fn().mockResolvedValue({})
const mockDeletePost = vi.fn().mockResolvedValue({})

vi.mock('../../api/admin', () => ({
    getPendingPosts: (...args) => mockGetPendingPosts(...args),
    approvePost: (...args) => mockApprovePost(...args),
    rejectPost: (...args) => mockRejectPost(...args),
    deletePost: (...args) => mockDeletePost(...args)
}))

vi.mock('vue-router', () => ({
    useRouter: () => ({ push: vi.fn() }),
    RouterLink: {
        template: '<a><slot /></a>',
        props: ['to']
    }
}))

describe('PendingReviewView', () => {
    beforeEach(() => {
        setActivePinia(createPinia())
        vi.clearAllMocks()
        mockGetPendingPosts.mockResolvedValue({
            data: [
                {
                    id: 1,
                    type: 'LOST',
                    itemName: '钱包',
                    category: '个人物品',
                    location: '图书馆',
                    publisherName: '张三',
                    createdAt: '2024-01-15T10:30:00'
                },
                {
                    id: 2,
                    type: 'FOUND',
                    itemName: '校园卡',
                    category: '证件',
                    location: '食堂',
                    publisherName: '李四',
                    createdAt: '2024-01-16T14:00:00'
                }
            ]
        })
    })

    function createWrapper() {
        return mount(PendingReviewView, {
            global: {
                plugins: [createPinia(), ElementPlus]
            }
        })
    }

    it('renders the page title', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('待审核信息')
    })

    it('fetches pending posts on mount', async () => {
        createWrapper()
        await flushPromises()
        expect(mockGetPendingPosts).toHaveBeenCalled()
    })

    it('displays pending posts in a table', async () => {
        const wrapper = createWrapper()
        await flushPromises()
        expect(wrapper.text()).toContain('钱包')
        expect(wrapper.text()).toContain('校园卡')
        expect(wrapper.text()).toContain('图书馆')
        expect(wrapper.text()).toContain('食堂')
        expect(wrapper.text()).toContain('张三')
        expect(wrapper.text()).toContain('李四')
    })

    it('shows type tags for posts', async () => {
        const wrapper = createWrapper()
        await flushPromises()
        expect(wrapper.text()).toContain('失物')
        expect(wrapper.text()).toContain('拾物')
    })

    it('shows approve, reject, and delete buttons', async () => {
        const wrapper = createWrapper()
        await flushPromises()
        expect(wrapper.text()).toContain('通过')
        expect(wrapper.text()).toContain('拒绝')
        expect(wrapper.text()).toContain('删除')
    })

    it('calls approvePost API when approve button is clicked', async () => {
        const wrapper = createWrapper()
        await flushPromises()
        const approveButtons = wrapper.findAll('button').filter(b => b.text() === '通过')
        await approveButtons[0].trigger('click')
        await flushPromises()
        expect(mockApprovePost).toHaveBeenCalledWith(1)
    })

    it('shows empty state when no pending posts', async () => {
        mockGetPendingPosts.mockResolvedValue({ data: [] })
        const wrapper = createWrapper()
        await flushPromises()
        expect(wrapper.text()).toContain('暂无待审核信息')
    })
})
