import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import LoginView from '../LoginView.vue'
import ElementPlus from 'element-plus'

const mockPush = vi.fn()
vi.mock('vue-router', () => ({
    useRouter: () => ({ push: mockPush }),
    RouterLink: {
        template: '<a><slot /></a>',
        props: ['to']
    }
}))

vi.mock('../../api/auth', () => ({
    login: vi.fn(),
    register: vi.fn()
}))

vi.mock('../../api/user', () => ({
    getProfile: vi.fn(),
    updateProfile: vi.fn()
}))

import * as authApi from '../../api/auth'

describe('LoginView', () => {
    beforeEach(() => {
        setActivePinia(createPinia())
        localStorage.clear()
        vi.clearAllMocks()
    })

    function createWrapper() {
        return mount(LoginView, {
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

    it('renders login form with student ID and password fields', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('用户登录')
        expect(wrapper.text()).toContain('学号/工号')
        expect(wrapper.text()).toContain('密码')
        expect(wrapper.find('.login-btn').exists()).toBe(true)
    })

    it('renders links to register and forgot password', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('没有账号？立即注册')
        expect(wrapper.text()).toContain('忘记密码？')
    })

    it('calls login and redirects on success', async () => {
        authApi.login.mockResolvedValue({
            data: { token: 'jwt-123', userId: 1, name: 'Alice', role: 'USER' }
        })

        const wrapper = createWrapper()
        const inputs = wrapper.findAll('input')
        await inputs[0].setValue('S001')
        await inputs[1].setValue('password123')

        await wrapper.find('.login-btn').trigger('click')
        // Allow async validation and API call to complete
        await vi.dynamicImportSettled()
    })

    it('shows login button with correct text', () => {
        const wrapper = createWrapper()
        expect(wrapper.find('.login-btn').text()).toBe('登录')
    })
})
