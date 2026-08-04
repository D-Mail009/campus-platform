import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import CommentSection from '../CommentSection.vue'
import ElementPlus from 'element-plus'

const mockCreateComment = vi.fn()
const mockGetComments = vi.fn()

vi.mock('../../api/comment', () => ({
    createComment: (...args) => mockCreateComment(...args),
    getComments: (...args) => mockGetComments(...args)
}))

vi.mock('../../stores/user', () => ({
    useUserStore: () => ({
        isLoggedIn: true,
        token: 'test-token',
        user: { id: 1, name: 'TestUser' }
    })
}))

describe('CommentSection', () => {
    const sampleComments = [
        {
            id: 1,
            postId: 10,
            userId: 2,
            parentId: null,
            content: '这是我的钱包！',
            userName: '张三',
            createdAt: '2024-01-15T10:30:00'
        },
        {
            id: 2,
            postId: 10,
            userId: 3,
            parentId: 1,
            content: '请联系失主',
            userName: '李四',
            createdAt: '2024-01-15T11:00:00'
        }
    ]

    beforeEach(() => {
        setActivePinia(createPinia())
        vi.clearAllMocks()
        mockGetComments.mockResolvedValue({ data: sampleComments })
        mockCreateComment.mockResolvedValue({ data: { id: 3, content: '新评论' } })
    })

    function createWrapper() {
        return mount(CommentSection, {
            props: { postId: 10 },
            global: { plugins: [createPinia(), ElementPlus] }
        })
    }

    it('loads and displays comments on mount', async () => {
        const wrapper = createWrapper()
        await flushPromises()

        expect(mockGetComments).toHaveBeenCalledWith(10)
        expect(wrapper.text()).toContain('这是我的钱包！')
        expect(wrapper.text()).toContain('请联系失主')
        expect(wrapper.text()).toContain('张三')
        expect(wrapper.text()).toContain('李四')
    })

    it('shows comment count in header', async () => {
        const wrapper = createWrapper()
        await flushPromises()

        expect(wrapper.text()).toContain('评论区 (2)')
    })

    it('shows comment input for logged-in users', async () => {
        const wrapper = createWrapper()
        await flushPromises()

        expect(wrapper.find('textarea').exists()).toBe(true)
        expect(wrapper.text()).toContain('发表评论')
    })

    it('shows reply label for reply comments', async () => {
        const wrapper = createWrapper()
        await flushPromises()

        expect(wrapper.text()).toContain('回复')
    })

    it('submits a new comment', async () => {
        const wrapper = createWrapper()
        await flushPromises()

        const textarea = wrapper.find('textarea')
        await textarea.setValue('测试评论内容')

        // Find the main submit button (not reply buttons)
        const buttons = wrapper.findAll('button')
        const submitBtn = buttons.find(b => b.text() === '发表评论')
        await submitBtn.trigger('click')
        await flushPromises()

        expect(mockCreateComment).toHaveBeenCalledWith(10, { content: '测试评论内容' })
    })

    it('does not submit empty comment', async () => {
        const wrapper = createWrapper()
        await flushPromises()

        // The submit button should be disabled when textarea is empty
        const buttons = wrapper.findAll('button')
        const submitBtn = buttons.find(b => b.text() === '发表评论')
        expect(submitBtn.attributes('disabled')).toBeDefined()
    })

    it('shows reply input when reply button is clicked', async () => {
        const wrapper = createWrapper()
        await flushPromises()

        // Click the first reply button
        const replyButtons = wrapper.findAll('.comment-actions .el-button')
        await replyButtons[0].trigger('click')
        await flushPromises()

        expect(wrapper.find('.reply-input').exists()).toBe(true)
    })

    it('cancels reply', async () => {
        const wrapper = createWrapper()
        await flushPromises()

        // Start reply
        const replyButtons = wrapper.findAll('.comment-actions .el-button')
        await replyButtons[0].trigger('click')
        await flushPromises()

        expect(wrapper.find('.reply-input').exists()).toBe(true)

        // Cancel reply
        const cancelBtn = wrapper.findAll('.reply-input button').find(b => b.text() === '取消')
        await cancelBtn.trigger('click')
        await flushPromises()

        expect(wrapper.find('.reply-input').exists()).toBe(false)
    })

    it('shows empty state when no comments', async () => {
        mockGetComments.mockResolvedValue({ data: [] })
        const wrapper = createWrapper()
        await flushPromises()

        expect(wrapper.text()).toContain('暂无评论')
    })
})
