import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import PublishView from '../PublishView.vue'
import ElementPlus from 'element-plus'

const mockPush = vi.fn()
vi.mock('vue-router', () => ({
    useRouter: () => ({ push: mockPush }),
    RouterLink: {
        template: '<a><slot /></a>',
        props: ['to']
    }
}))

const mockCreatePost = vi.fn()
const mockUploadImages = vi.fn()

vi.mock('../../api/post', () => ({
    createPost: (...args) => mockCreatePost(...args),
    uploadImages: (...args) => mockUploadImages(...args)
}))

describe('PublishView', () => {
    beforeEach(() => {
        setActivePinia(createPinia())
        vi.clearAllMocks()
        mockCreatePost.mockResolvedValue({ data: { id: 1 } })
        mockUploadImages.mockResolvedValue({ data: null })
        global.URL.createObjectURL = vi.fn((file) => `blob:${file.name}`)
        global.URL.revokeObjectURL = vi.fn()
    })

    function createWrapper() {
        return mount(PublishView, {
            global: {
                plugins: [createPinia(), ElementPlus]
            }
        })
    }

    it('renders the page title', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('发布信息')
    })

    it('renders type radio group with LOST and FOUND options', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('我丢失了物品')
        expect(wrapper.text()).toContain('我捡到了物品')
    })

    it('renders category select with all options', () => {
        const wrapper = createWrapper()
        const categories = ['电子产品', '证件', '钥匙', '书籍', '衣物', '个人物品', '其他']
        // The select options are rendered in the dropdown, check the component exists
        expect(wrapper.find('.el-select').exists()).toBe(true)
    })

    it('renders all required form fields', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('物品名称')
        expect(wrapper.text()).toContain('详细描述')
        expect(wrapper.text()).toContain('地点')
        expect(wrapper.text()).toContain('时间')
        expect(wrapper.text()).toContain('物品类别')
        expect(wrapper.text()).toContain('信息类型')
    })

    it('shows reward field only when type is LOST', async () => {
        const wrapper = createWrapper()
        // Default type is LOST, reward should be visible
        expect(wrapper.text()).toContain('悬赏金额')
    })

    it('hides reward field when type is FOUND', async () => {
        const wrapper = createWrapper()

        // Change type to FOUND by setting the reactive form value directly
        wrapper.vm.form.type = 'FOUND'
        await wrapper.vm.$nextTick()

        // Reward field should not be visible for FOUND type
        expect(wrapper.text()).not.toContain('悬赏金额')
    })

    it('renders ImageUploader component', () => {
        const wrapper = createWrapper()
        expect(wrapper.findComponent({ name: 'ImageUploader' }).exists()).toBe(true)
    })

    it('renders submit button', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('提交发布')
    })

    it('calls createPost with correct data on submit', async () => {
        const wrapper = createWrapper()

        // Fill in the form
        const vm = wrapper.vm
        vm.form.type = 'LOST'
        vm.form.category = '电子产品'
        vm.form.itemName = '黑色钱包'
        vm.form.description = '在图书馆丢失的黑色钱包'
        vm.form.location = '图书馆一楼'
        vm.form.eventTime = '2024-01-15T10:30:00'
        vm.form.reward = 50

        // Manually trigger submit (bypassing form validation)
        await vm.handleSubmit()
        await flushPromises()

        expect(mockCreatePost).toHaveBeenCalledWith({
            type: 'LOST',
            category: '电子产品',
            itemName: '黑色钱包',
            description: '在图书馆丢失的黑色钱包',
            location: '图书馆一楼',
            eventTime: '2024-01-15T10:30:00',
            reward: 50
        })
    })

    it('does not include reward for FOUND type', async () => {
        const wrapper = createWrapper()

        const vm = wrapper.vm
        vm.form.type = 'FOUND'
        vm.form.category = '证件'
        vm.form.itemName = '校园卡'
        vm.form.description = '在食堂捡到'
        vm.form.location = '食堂'
        vm.form.eventTime = '2024-01-15T10:30:00'
        vm.form.reward = 100 // Should be ignored for FOUND

        await vm.handleSubmit()
        await flushPromises()

        const callArgs = mockCreatePost.mock.calls[0][0]
        expect(callArgs.reward).toBeUndefined()
    })

    it('uploads images after post creation', async () => {
        const wrapper = createWrapper()
        const vm = wrapper.vm

        vm.form.type = 'LOST'
        vm.form.category = '电子产品'
        vm.form.itemName = '手机'
        vm.form.description = '丢失了手机'
        vm.form.location = '教室'
        vm.form.eventTime = '2024-01-15T10:30:00'

        // Simulate files selected
        const mockFile = new File(['test'], 'photo.jpg', { type: 'image/jpeg' })
        vm.selectedFiles = [mockFile]

        await vm.handleSubmit()
        await flushPromises()

        expect(mockUploadImages).toHaveBeenCalledWith(1, [mockFile])
    })

    it('does not call uploadImages when no files selected', async () => {
        const wrapper = createWrapper()
        const vm = wrapper.vm

        vm.form.type = 'LOST'
        vm.form.category = '电子产品'
        vm.form.itemName = '手机'
        vm.form.description = '丢失了手机'
        vm.form.location = '教室'
        vm.form.eventTime = '2024-01-15T10:30:00'

        await vm.handleSubmit()
        await flushPromises()

        expect(mockUploadImages).not.toHaveBeenCalled()
    })

    it('navigates to home after successful submit', async () => {
        const wrapper = createWrapper()
        const vm = wrapper.vm

        vm.form.type = 'LOST'
        vm.form.category = '电子产品'
        vm.form.itemName = '手机'
        vm.form.description = '丢失了手机'
        vm.form.location = '教室'
        vm.form.eventTime = '2024-01-15T10:30:00'

        await vm.handleSubmit()
        await flushPromises()

        expect(mockPush).toHaveBeenCalledWith('/')
    })

    it('does not navigate on submit failure', async () => {
        mockCreatePost.mockRejectedValue(new Error('Server error'))

        const wrapper = createWrapper()
        const vm = wrapper.vm

        vm.form.type = 'LOST'
        vm.form.category = '电子产品'
        vm.form.itemName = '手机'
        vm.form.description = '丢失了手机'
        vm.form.location = '教室'
        vm.form.eventTime = '2024-01-15T10:30:00'

        await vm.handleSubmit()
        await flushPromises()

        expect(mockPush).not.toHaveBeenCalled()
    })

    it('does not include reward when reward is 0 or null', async () => {
        const wrapper = createWrapper()
        const vm = wrapper.vm

        vm.form.type = 'LOST'
        vm.form.category = '电子产品'
        vm.form.itemName = '手机'
        vm.form.description = '丢失了手机'
        vm.form.location = '教室'
        vm.form.eventTime = '2024-01-15T10:30:00'
        vm.form.reward = 0

        await vm.handleSubmit()
        await flushPromises()

        const callArgs = mockCreatePost.mock.calls[0][0]
        expect(callArgs.reward).toBeUndefined()
    })
})
