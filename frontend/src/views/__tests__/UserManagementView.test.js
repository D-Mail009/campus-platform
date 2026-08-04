import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import UserManagementView from '../admin/UserManagementView.vue'
import ElementPlus from 'element-plus'

const mockGetUserList = vi.fn().mockResolvedValue({
    data: [
        {
            id: 1,
            studentId: '2021001',
            name: '张三',
            department: '计算机学院',
            creditScore: 100,
            status: 'ACTIVE'
        },
        {
            id: 2,
            studentId: '2021002',
            name: '李四',
            department: '数学学院',
            creditScore: 50,
            status: 'DISABLED'
        }
    ]
})
const mockUpdateUserStatus = vi.fn().mockResolvedValue({})
const mockAdjustCredit = vi.fn().mockResolvedValue({})
const mockResetPassword = vi.fn().mockResolvedValue({})

vi.mock('../../api/admin', () => ({
    getUserList: (...args) => mockGetUserList(...args),
    updateUserStatus: (...args) => mockUpdateUserStatus(...args),
    adjustCredit: (...args) => mockAdjustCredit(...args),
    resetPassword: (...args) => mockResetPassword(...args)
}))

vi.mock('vue-router', () => ({
    useRouter: () => ({ push: vi.fn() }),
    RouterLink: {
        template: '<a><slot /></a>',
        props: ['to']
    }
}))

describe('UserManagementView', () => {
    beforeEach(() => {
        setActivePinia(createPinia())
        vi.clearAllMocks()
        mockGetUserList.mockResolvedValue({
            data: [
                {
                    id: 1,
                    studentId: '2021001',
                    name: '张三',
                    department: '计算机学院',
                    creditScore: 100,
                    status: 'ACTIVE'
                },
                {
                    id: 2,
                    studentId: '2021002',
                    name: '李四',
                    department: '数学学院',
                    creditScore: 50,
                    status: 'DISABLED'
                }
            ]
        })
    })

    function createWrapper() {
        return mount(UserManagementView, {
            global: {
                plugins: [createPinia(), ElementPlus]
            }
        })
    }

    it('renders the page title', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('用户管理')
    })

    it('fetches user list on mount', async () => {
        createWrapper()
        await flushPromises()
        expect(mockGetUserList).toHaveBeenCalled()
    })

    it('displays users in a table', async () => {
        const wrapper = createWrapper()
        await flushPromises()
        expect(wrapper.text()).toContain('2021001')
        expect(wrapper.text()).toContain('张三')
        expect(wrapper.text()).toContain('计算机学院')
        expect(wrapper.text()).toContain('100')
        expect(wrapper.text()).toContain('2021002')
        expect(wrapper.text()).toContain('李四')
        expect(wrapper.text()).toContain('数学学院')
    })

    it('shows status tags for users', async () => {
        const wrapper = createWrapper()
        await flushPromises()
        expect(wrapper.text()).toContain('正常')
        expect(wrapper.text()).toContain('已禁用')
    })

    it('shows disable button for active users and enable button for disabled users', async () => {
        const wrapper = createWrapper()
        await flushPromises()
        expect(wrapper.text()).toContain('禁用')
        expect(wrapper.text()).toContain('启用')
    })

    it('shows adjust credit and reset password buttons', async () => {
        const wrapper = createWrapper()
        await flushPromises()
        expect(wrapper.text()).toContain('调整积分')
        expect(wrapper.text()).toContain('重置密码')
    })

    it('shows empty state when no users', async () => {
        mockGetUserList.mockResolvedValue({ data: [] })
        const wrapper = createWrapper()
        await flushPromises()
        expect(wrapper.text()).toContain('暂无用户')
    })

    it('opens credit dialog when adjust credit button is clicked', async () => {
        const wrapper = createWrapper()
        await flushPromises()
        const creditButtons = wrapper.findAll('button').filter(b => b.text() === '调整积分')
        await creditButtons[0].trigger('click')
        await flushPromises()
        expect(wrapper.text()).toContain('调整信用积分')
        expect(wrapper.text()).toContain('调整数值')
        expect(wrapper.text()).toContain('调整原因')
    })
})
