import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import ProfileView from '../ProfileView.vue'
import ElementPlus from 'element-plus'

vi.mock('vue-router', () => ({
    useRouter: () => ({ push: vi.fn() }),
    RouterLink: {
        template: '<a><slot /></a>',
        props: ['to']
    }
}))

vi.mock('../../api/user', () => ({
    getProfile: vi.fn().mockResolvedValue({
        data: {
            id: 1,
            studentId: 'S20230001',
            name: '张三',
            department: '计算机学院',
            contact: '13800138000',
            email: 'zhangsan@test.com',
            creditScore: 100,
            creditLevel: '卓越',
            role: 'USER',
            status: 'ACTIVE'
        }
    }),
    updateProfile: vi.fn().mockResolvedValue({
        data: {
            id: 1,
            studentId: 'S20230001',
            name: '李四',
            department: '计算机学院',
            contact: '13800138000',
            email: 'zhangsan@test.com',
            creditScore: 100,
            creditLevel: '卓越',
            role: 'USER',
            status: 'ACTIVE'
        }
    })
}))

vi.mock('../../api/auth', () => ({
    login: vi.fn(),
    register: vi.fn()
}))

describe('ProfileView', () => {
    beforeEach(() => {
        setActivePinia(createPinia())
        localStorage.clear()
        vi.clearAllMocks()
    })

    function createWrapper() {
        return mount(ProfileView, {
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

    it('renders the profile page title', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('个人中心')
    })

    it('displays profile data after loading', async () => {
        const wrapper = createWrapper()
        await flushPromises()
        expect(wrapper.text()).toContain('S20230001')
        expect(wrapper.text()).toContain('张三')
        expect(wrapper.text()).toContain('计算机学院')
        expect(wrapper.text()).toContain('13800138000')
        expect(wrapper.text()).toContain('100')
        expect(wrapper.text()).toContain('卓越')
    })

    it('shows student ID as read-only with tag', async () => {
        const wrapper = createWrapper()
        await flushPromises()
        expect(wrapper.text()).toContain('不可修改')
    })

    it('shows edit button and navigation links', async () => {
        const wrapper = createWrapper()
        await flushPromises()
        expect(wrapper.text()).toContain('编辑资料')
        expect(wrapper.text()).toContain('我的发布')
        expect(wrapper.text()).toContain('我的留言')
        expect(wrapper.text()).toContain('我的通知')
    })

    it('enters edit mode when edit button is clicked', async () => {
        const wrapper = createWrapper()
        await flushPromises()
        const editBtn = wrapper.findAll('button').find(b => b.text() === '编辑资料')
        await editBtn.trigger('click')
        expect(wrapper.text()).toContain('保存')
        expect(wrapper.text()).toContain('取消')
    })
})
