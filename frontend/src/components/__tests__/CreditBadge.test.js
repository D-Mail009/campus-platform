import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import CreditBadge from '../CreditBadge.vue'
import ElementPlus from 'element-plus'

describe('CreditBadge', () => {
    function createWrapper(level) {
        return mount(CreditBadge, {
            props: { level },
            global: { plugins: [ElementPlus] }
        })
    }

    it('displays danger tag for 差 level', () => {
        const wrapper = createWrapper('差')
        expect(wrapper.text()).toContain('⚠️ 低信用')
        expect(wrapper.find('.el-tag--danger').exists()).toBe(true)
    })

    it('displays warning tag for 一般 level', () => {
        const wrapper = createWrapper('一般')
        expect(wrapper.text()).toContain('普通')
        expect(wrapper.find('.el-tag--warning').exists()).toBe(true)
    })

    it('displays default tag for 良好 level', () => {
        const wrapper = createWrapper('良好')
        expect(wrapper.text()).toContain('⭐')
        // default type has no type modifier class
        const tag = wrapper.find('.el-tag')
        expect(tag.exists()).toBe(true)
        expect(tag.classes()).not.toContain('el-tag--danger')
        expect(tag.classes()).not.toContain('el-tag--warning')
        expect(tag.classes()).not.toContain('el-tag--success')
    })

    it('displays success tag for 优秀 level', () => {
        const wrapper = createWrapper('优秀')
        expect(wrapper.text()).toContain('⭐⭐')
        expect(wrapper.find('.el-tag--success').exists()).toBe(true)
    })

    it('displays success tag for 卓越 level', () => {
        const wrapper = createWrapper('卓越')
        expect(wrapper.text()).toContain('⭐⭐⭐')
        expect(wrapper.find('.el-tag--success').exists()).toBe(true)
    })

    it('displays fallback for unknown level', () => {
        const wrapper = createWrapper('未知等级')
        expect(wrapper.text()).toContain('未知等级')
    })

    it('displays 未知 for empty level', () => {
        const wrapper = createWrapper('')
        expect(wrapper.text()).toContain('未知')
    })
})
