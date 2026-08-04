import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import PostCard from '../PostCard.vue'
import ElementPlus from 'element-plus'

const mockPush = vi.fn()
vi.mock('vue-router', () => ({
    useRouter: () => ({ push: mockPush })
}))

describe('PostCard', () => {
    const lostPost = {
        id: 1,
        type: 'LOST',
        category: '电子产品',
        itemName: '黑色钱包',
        description: '在图书馆二楼丢失了一个黑色钱包，里面有身份证和校园卡',
        location: '图书馆',
        reward: 50,
        status: 'PUBLISHED',
        createdAt: '2024-01-15T10:30:00'
    }

    const foundPost = {
        id: 2,
        type: 'FOUND',
        category: '证件',
        itemName: '校园卡',
        description: '在食堂门口捡到一张校园卡',
        location: '食堂',
        reward: null,
        status: 'RESOLVED',
        createdAt: '2024-01-16T14:00:00'
    }

    beforeEach(() => {
        mockPush.mockClear()
    })

    function createWrapper(post) {
        return mount(PostCard, {
            props: { post },
            global: {
                plugins: [ElementPlus]
            }
        })
    }

    it('displays lost post with correct type tag', () => {
        const wrapper = createWrapper(lostPost)
        expect(wrapper.text()).toContain('失物')
        expect(wrapper.text()).toContain('电子产品')
    })

    it('displays found post with correct type tag', () => {
        const wrapper = createWrapper(foundPost)
        expect(wrapper.text()).toContain('拾物')
        expect(wrapper.text()).toContain('证件')
    })

    it('displays post title and description', () => {
        const wrapper = createWrapper(lostPost)
        expect(wrapper.text()).toContain('黑色钱包')
        expect(wrapper.text()).toContain('图书馆二楼')
    })

    it('displays location and time', () => {
        const wrapper = createWrapper(lostPost)
        expect(wrapper.text()).toContain('图书馆')
    })

    it('shows reward badge when reward is set', () => {
        const wrapper = createWrapper(lostPost)
        expect(wrapper.text()).toContain('悬赏')
        expect(wrapper.text()).toContain('50')
    })

    it('does not show reward badge when reward is null', () => {
        const wrapper = createWrapper(foundPost)
        expect(wrapper.text()).not.toContain('悬赏')
    })

    it('shows resolved tag for resolved posts', () => {
        const wrapper = createWrapper(foundPost)
        expect(wrapper.text()).toContain('已解决')
    })

    it('navigates to detail page on click', async () => {
        const wrapper = createWrapper(lostPost)
        await wrapper.find('.post-card').trigger('click')
        expect(mockPush).toHaveBeenCalledWith('/posts/1')
    })
})
