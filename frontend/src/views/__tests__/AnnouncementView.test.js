import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import AnnouncementView from '../admin/AnnouncementView.vue'
import ElementPlus from 'element-plus'

const mockPublishAnnouncement = vi.fn().mockResolvedValue({})

vi.mock('../../api/admin', () => ({
    publishAnnouncement: (...args) => mockPublishAnnouncement(...args)
}))

vi.mock('vue-router', () => ({
    useRouter: () => ({ push: vi.fn() }),
    RouterLink: {
        template: '<a><slot /></a>',
        props: ['to']
    }
}))

describe('AnnouncementView', () => {
    beforeEach(() => {
        setActivePinia(createPinia())
        vi.clearAllMocks()
    })

    function createWrapper() {
        return mount(AnnouncementView, {
            global: {
                plugins: [createPinia(), ElementPlus]
            }
        })
    }

    it('renders the page title', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('发布公告')
    })

    it('shows title and content form fields', () => {
        const wrapper = createWrapper()
        expect(wrapper.text()).toContain('标题')
        expect(wrapper.text()).toContain('内容')
    })

    it('shows submit button', () => {
        const wrapper = createWrapper()
        const submitBtn = wrapper.findAll('button').find(b => b.text() === '发布公告')
        expect(submitBtn).toBeTruthy()
    })

    it('has title and content input fields', () => {
        const wrapper = createWrapper()
        const inputs = wrapper.findAll('input')
        const textareas = wrapper.findAll('textarea')
        expect(inputs.length).toBeGreaterThanOrEqual(1)
        expect(textareas.length).toBeGreaterThanOrEqual(1)
    })

    it('calls publishAnnouncement API on valid submit', async () => {
        const wrapper = createWrapper()
        await flushPromises()

        const titleInput = wrapper.find('input')
        const textarea = wrapper.find('textarea')

        await titleInput.setValue('测试公告')
        await textarea.setValue('这是一条测试公告内容')
        await flushPromises()

        const submitBtn = wrapper.findAll('button').find(b => b.text() === '发布公告')
        await submitBtn.trigger('click')
        await flushPromises()

        expect(mockPublishAnnouncement).toHaveBeenCalledWith({
            title: '测试公告',
            content: '这是一条测试公告内容'
        })
    })
})
