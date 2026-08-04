import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import HomeView from '../HomeView.vue'
import ElementPlus from 'element-plus'

const mockPush = vi.fn()
vi.mock('vue-router', () => ({
    useRouter: () => ({ push: mockPush }),
    RouterLink: {
        template: '<a><slot /></a>',
        props: ['to']
    }
}))

const mockListPosts = vi.fn()
const mockSearchPosts = vi.fn()

vi.mock('../../api/post', () => ({
    listPosts: (...args) => mockListPosts(...args),
    searchPosts: (...args) => mockSearchPosts(...args)
}))

describe('HomeView', () => {
    beforeEach(() => {
        setActivePinia(createPinia())
        vi.clearAllMocks()
        mockListPosts.mockResolvedValue({
            data: {
                records: [
                    {
                        id: 1,
                        type: 'LOST',
                        category: '电子产品',
                        itemName: '黑色钱包',
                        description: '在图书馆丢失',
                        location: '图书馆',
                        reward: 50,
                        status: 'PUBLISHED',
                        createdAt: '2024-01-15T10:30:00'
                    },
                    {
                        id: 2,
                        type: 'FOUND',
                        category: '证件',
                        itemName: '校园卡',
                        description: '在食堂捡到',
                        location: '食堂',
                        reward: null,
                        status: 'PUBLISHED',
                        createdAt: '2024-01-16T14:00:00'
                    }
                ],
                total: 2
            }
        })
    })

    function createWrapper() {
        return mount(HomeView, {
            global: {
                plugins: [createPinia(), ElementPlus]
            }
        })
    }

    it('renders the page title', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('校园失物招领')
    })

    it('renders the search bar component', () => {
        const wrapper = createWrapper()
        expect(wrapper.findComponent({ name: 'SearchBar' }).exists()).toBe(true)
    })

    it('loads and displays posts on mount', async () => {
        const wrapper = createWrapper()
        await flushPromises()

        expect(mockListPosts).toHaveBeenCalledWith(1, 10)
        expect(wrapper.text()).toContain('黑色钱包')
        expect(wrapper.text()).toContain('校园卡')
    })

    it('shows empty state when no posts found', async () => {
        mockListPosts.mockResolvedValue({
            data: { records: [], total: 0 }
        })

        const wrapper = createWrapper()
        await flushPromises()

        expect(wrapper.text()).toContain('未找到匹配的信息')
    })

    it('calls searchPosts when search event is emitted with params', async () => {
        mockSearchPosts.mockResolvedValue({
            data: {
                records: [
                    {
                        id: 1,
                        type: 'LOST',
                        category: '电子产品',
                        itemName: '黑色钱包',
                        description: '在图书馆丢失',
                        location: '图书馆',
                        reward: 50,
                        status: 'PUBLISHED',
                        createdAt: '2024-01-15T10:30:00'
                    }
                ],
                total: 1
            }
        })

        const wrapper = createWrapper()
        await flushPromises()

        const searchBar = wrapper.findComponent({ name: 'SearchBar' })
        await searchBar.vm.$emit('search', { keyword: '钱包' })
        await flushPromises()

        expect(mockSearchPosts).toHaveBeenCalledWith({
            keyword: '钱包',
            page: 1,
            size: 10
        })
    })

    it('calls listPosts when search event is emitted with empty params', async () => {
        const wrapper = createWrapper()
        await flushPromises()
        mockListPosts.mockClear()

        const searchBar = wrapper.findComponent({ name: 'SearchBar' })
        await searchBar.vm.$emit('search', {})
        await flushPromises()

        expect(mockListPosts).toHaveBeenCalledWith(1, 10)
    })

    it('shows pagination when there are results', async () => {
        mockListPosts.mockResolvedValue({
            data: {
                records: Array.from({ length: 10 }, (_, i) => ({
                    id: i + 1,
                    type: 'LOST',
                    category: '电子产品',
                    itemName: `物品${i + 1}`,
                    description: '描述',
                    location: '地点',
                    status: 'PUBLISHED',
                    createdAt: '2024-01-15T10:30:00'
                })),
                total: 25
            }
        })

        const wrapper = createWrapper()
        await flushPromises()

        expect(wrapper.find('.pagination-wrapper').exists()).toBe(true)
    })

    it('does not show pagination when total is 0', async () => {
        mockListPosts.mockResolvedValue({
            data: { records: [], total: 0 }
        })

        const wrapper = createWrapper()
        await flushPromises()

        expect(wrapper.find('.pagination-wrapper').exists()).toBe(false)
    })
})
