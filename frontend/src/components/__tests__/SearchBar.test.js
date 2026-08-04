import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import SearchBar from '../SearchBar.vue'
import ElementPlus from 'element-plus'

describe('SearchBar', () => {
    function createWrapper() {
        return mount(SearchBar, {
            global: {
                plugins: [ElementPlus]
            }
        })
    }

    it('renders search input and buttons', () => {
        const wrapper = createWrapper()
        expect(wrapper.find('.search-input').exists()).toBe(true)
        expect(wrapper.text()).toContain('搜索')
        expect(wrapper.text()).toContain('高级筛选')
    })

    it('toggles advanced filters on button click', async () => {
        const wrapper = createWrapper()
        expect(wrapper.find('.advanced-filters').exists()).toBe(false)

        const toggleBtn = wrapper.findAll('button').find(b => b.text() === '高级筛选')
        await toggleBtn.trigger('click')
        expect(wrapper.find('.advanced-filters').exists()).toBe(true)
        expect(wrapper.text()).toContain('收起筛选')

        const collapseBtn = wrapper.findAll('button').find(b => b.text() === '收起筛选')
        await collapseBtn.trigger('click')
        expect(wrapper.find('.advanced-filters').exists()).toBe(false)
    })

    it('emits search event with keyword on search button click', async () => {
        const wrapper = createWrapper()
        const input = wrapper.find('.search-input input')
        await input.setValue('钱包')

        const searchBtn = wrapper.findAll('button').find(b => b.text() === '搜索')
        await searchBtn.trigger('click')

        expect(wrapper.emitted('search')).toBeTruthy()
        expect(wrapper.emitted('search')[0][0]).toEqual({ keyword: '钱包' })
    })

    it('emits search event with empty params on reset', async () => {
        const wrapper = createWrapper()
        // Open advanced filters
        const toggleBtn = wrapper.findAll('button').find(b => b.text() === '高级筛选')
        await toggleBtn.trigger('click')

        const resetBtn = wrapper.findAll('button').find(b => b.text() === '重置')
        await resetBtn.trigger('click')

        expect(wrapper.emitted('search')).toBeTruthy()
        const lastEmit = wrapper.emitted('search').at(-1)
        expect(lastEmit[0]).toEqual({})
    })

    it('shows category, location, and date range filters in advanced mode', async () => {
        const wrapper = createWrapper()
        const toggleBtn = wrapper.findAll('button').find(b => b.text() === '高级筛选')
        await toggleBtn.trigger('click')

        expect(wrapper.text()).toContain('信息类型')
        expect(wrapper.text()).toContain('物品类别')
        expect(wrapper.text()).toContain('地点')
        expect(wrapper.text()).toContain('时间范围')
    })
})
