import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import PostDetailView from '../PostDetailView.vue'
import ElementPlus from 'element-plus'

const mockBack = vi.fn()
vi.mock('vue-router', () => ({
    useRoute: () => ({ params: { id: '1' } }),
    useRouter: () => ({ back: mockBack, push: vi.fn() })
}))

const mockGetPostDetail = vi.fn()
vi.mock('../../api/post', () => ({
    getPostDetail: (...args) => mockGetPostDetail(...args)
}))

const mockGetComments = vi.fn()
const mockCreateComment = vi.fn()
vi.mock('../../api/comment', () => ({
    getComments: (...args) => mockGetComments(...args),
    createComment: (...args) => mockCreateComment(...args)
}))

vi.mock('../../stores/user', () => ({
    useUserStore: () => ({
        isLoggedIn: true,
        token: 'test-token',
        user: { id: 1, name: 'TestUser' }
    })
}))

describe('PostDetailView', () => {
    const samplePost = {
        id: 1,
        userId: 2,
        type: 'LOST',
        category: '电子产品',
        itemName: '黑色钱包',
        description: '在图书馆二楼丢失了一个黑色钱包',
        location: '图书馆',
        eventTime: '2024-01-15T10:00:00',
        reward: 50,
        status: 'PUBLISHED',
        createdAt: '2024-01-15T10:30:00',
        images: [
            { id: 1, imageUrl: '/uploads/img1.jpg' },
            { id: 2, imageUrl: '/uploads/img2.jpg' }
        ],
        publisherName: '张三',
        publisherCreditLevel: '优秀',
        comments: []
    }

    beforeEach(() => {
        setActivePinia(createPinia())
        vi.clearAllMocks()
        mockGetPostDetail.mockResolvedValue({ data: samplePost })
        mockGetComments.mockResolvedValue({ data: [] })
    })

    function createWrapper() {
        return mount(PostDetailView, {
            global: { plugins: [createPinia(), ElementPlus] }
        })
    }

    it('loads and displays post detail on mount', async () => {
        const wrapper = createWrapper()
        await flushPromises()

        expect(mockGetPostDetail).toHaveBeenCalledWith('1')
        expect(wrapper.text()).toContain('黑色钱包')
        expect(wrapper.text()).toContain('在图书馆二楼丢失了一个黑色钱包')
    })

    it('displays post type tag', async () => {
        const wrapper = createWrapper()
        await flushPromises()

        expect(wrapper.text()).toContain('失物')
    })

    it('displays category', async () => {
        const wrapper = createWrapper()
        await flushPromises()

        expect(wrapper.text()).toContain('电子产品')
    })

    it('displays reward when set', async () => {
        const wrapper = createWrapper()
        await flushPromises()

        expect(wrapper.text()).toContain('悬赏')
        expect(wrapper.text()).toContain('50')
    })

    it('displays location and time', async () => {
        const wrapper = createWrapper()
        await flushPromises()

        expect(wrapper.text()).toContain('图书馆')
    })

    it('displays publisher name', async () => {
        const wrapper = createWrapper()
        await flushPromises()

        expect(wrapper.text()).toContain('张三')
    })

    it('displays credit badge with publisher credit level', async () => {
        const wrapper = createWrapper()
        await flushPromises()

        // CreditBadge for 优秀 should show ⭐⭐
        expect(wrapper.text()).toContain('⭐⭐')
    })

    it('shows image carousel when multiple images', async () => {
        const wrapper = createWrapper()
        await flushPromises()

        expect(wrapper.find('.el-carousel').exists()).toBe(true)
    })

    it('shows single image without carousel', async () => {
        mockGetPostDetail.mockResolvedValue({
            data: { ...samplePost, images: [{ id: 1, imageUrl: '/uploads/img1.jpg' }] }
        })
        const wrapper = createWrapper()
        await flushPromises()

        expect(wrapper.find('.el-carousel').exists()).toBe(false)
        expect(wrapper.find('.single-image').exists()).toBe(true)
    })

    it('shows no images section when images is empty', async () => {
        mockGetPostDetail.mockResolvedValue({
            data: { ...samplePost, images: [] }
        })
        const wrapper = createWrapper()
        await flushPromises()

        expect(wrapper.find('.image-section').exists()).toBe(false)
    })

    it('shows empty state when post not found', async () => {
        mockGetPostDetail.mockRejectedValue(new Error('Not found'))
        const wrapper = createWrapper()
        await flushPromises()

        expect(wrapper.text()).toContain('信息不存在或已被删除')
    })

    it('includes CommentSection component', async () => {
        const wrapper = createWrapper()
        await flushPromises()

        expect(wrapper.findComponent({ name: 'CommentSection' }).exists()).toBe(true)
    })

    it('shows back button', async () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('返回')
    })

    it('displays resolved tag for resolved posts', async () => {
        mockGetPostDetail.mockResolvedValue({
            data: { ...samplePost, status: 'RESOLVED' }
        })
        const wrapper = createWrapper()
        await flushPromises()

        expect(wrapper.text()).toContain('已解决')
    })
})
