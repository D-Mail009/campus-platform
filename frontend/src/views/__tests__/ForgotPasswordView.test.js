import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import ForgotPasswordView from '../ForgotPasswordView.vue'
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
    register: vi.fn(),
    forgotPassword: vi.fn(),
    resetPassword: vi.fn()
}))

import * as authApi from '../../api/auth'

describe('ForgotPasswordView', () => {
    beforeEach(() => {
        setActivePinia(createPinia())
        localStorage.clear()
        vi.clearAllMocks()
    })

    function createWrapper() {
        return mount(ForgotPasswordView, {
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

    it('renders step 1 with email input initially', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('重置密码')
        expect(wrapper.text()).toContain('邮箱')
        expect(wrapper.text()).toContain('发送验证码')
    })

    it('renders link back to login', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('返回登录')
    })

    it('has send code button in step 1', () => {
        const wrapper = createWrapper()
        expect(wrapper.find('.full-btn').text()).toBe('发送验证码')
    })
})
