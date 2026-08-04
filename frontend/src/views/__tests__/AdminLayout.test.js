import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import AdminLayout from '../admin/AdminLayout.vue'
import ElementPlus from 'element-plus'

vi.mock('vue-router', () => ({
    useRoute: () => ({ path: '/admin/pending' }),
    useRouter: () => ({ push: vi.fn() }),
    RouterLink: {
        template: '<a><slot /></a>',
        props: ['to']
    },
    RouterView: {
        template: '<div class="router-view-stub" />'
    }
}))

describe('AdminLayout', () => {
    beforeEach(() => {
        setActivePinia(createPinia())
        vi.clearAllMocks()
    })

    function createWrapper() {
        return mount(AdminLayout, {
            global: {
                plugins: [createPinia(), ElementPlus],
                stubs: {
                    RouterLink: {
                        template: '<a><slot /></a>',
                        props: ['to']
                    },
                    RouterView: {
                        template: '<div class="router-view-stub" />'
                    }
                }
            }
        })
    }

    it('renders the admin title', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('管理后台')
    })

    it('shows sidebar navigation items', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('待审核信息')
        expect(wrapper.text()).toContain('用户管理')
        expect(wrapper.text()).toContain('发布公告')
    })

    it('shows back to home link', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('返回首页')
    })

    it('renders router-view for child routes', () => {
        const wrapper = createWrapper()
        expect(wrapper.find('.router-view-stub').exists()).toBe(true)
    })
})
