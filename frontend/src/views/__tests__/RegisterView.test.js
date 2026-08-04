import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import RegisterView from '../RegisterView.vue'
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

describe('RegisterView', () => {
    beforeEach(() => {
        setActivePinia(createPinia())
        localStorage.clear()
        vi.clearAllMocks()
    })

    function createWrapper() {
        return mount(RegisterView, {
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

    it('renders registration form with all required fields', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('用户注册')
        expect(wrapper.text()).toContain('学号/工号')
        expect(wrapper.text()).toContain('密码')
        expect(wrapper.text()).toContain('确认密码')
        expect(wrapper.text()).toContain('姓名')
        expect(wrapper.text()).toContain('院系/单位')
        expect(wrapper.text()).toContain('联系方式')
        expect(wrapper.text()).toContain('邮箱')
    })

    it('renders link back to login', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('已有账号？返回登录')
    })

    it('has a register button', () => {
        const wrapper = createWrapper()
        expect(wrapper.find('.register-btn').text()).toBe('注册')
    })

    it('renders all 7 form input fields', () => {
        const wrapper = createWrapper()
        // studentId, password, confirmPassword, name, department, contact, email
        const inputs = wrapper.findAll('input')
        expect(inputs.length).toBe(7)
    })
})
