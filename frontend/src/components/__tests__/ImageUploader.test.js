import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import ImageUploader from '../ImageUploader.vue'
import ElementPlus from 'element-plus'

describe('ImageUploader', () => {
    beforeEach(() => {
        setActivePinia(createPinia())
        vi.clearAllMocks()
        // Mock URL.createObjectURL and revokeObjectURL
        global.URL.createObjectURL = vi.fn((file) => `blob:${file.name}`)
        global.URL.revokeObjectURL = vi.fn()
    })

    function createWrapper(props = {}) {
        return mount(ImageUploader, {
            props: { maxCount: 5, maxSizeMB: 5, ...props },
            global: { plugins: [createPinia(), ElementPlus] }
        })
    }

    function createMockFile(name = 'test.jpg', size = 1024, type = 'image/jpeg') {
        const file = new File(['x'.repeat(size)], name, { type })
        Object.defineProperty(file, 'size', { value: size })
        return file
    }

    it('renders upload trigger when no images', () => {
        const wrapper = createWrapper()
        expect(wrapper.find('.upload-trigger').exists()).toBe(true)
        expect(wrapper.text()).toContain('上传图片')
    })

    it('shows upload tip with limits', () => {
        const wrapper = createWrapper({ maxSizeMB: 3, maxCount: 4 })
        expect(wrapper.text()).toContain('3MB')
        expect(wrapper.text()).toContain('4')
    })

    it('has a hidden file input with accept=image/*', () => {
        const wrapper = createWrapper()
        const input = wrapper.find('input[type="file"]')
        expect(input.exists()).toBe(true)
        expect(input.attributes('accept')).toBe('image/*')
        expect(input.attributes('multiple')).toBeDefined()
    })

    it('adds valid image files and shows previews', async () => {
        const wrapper = createWrapper()
        const file = createMockFile('photo.jpg', 1024, 'image/jpeg')

        const input = wrapper.find('input[type="file"]')
        Object.defineProperty(input.element, 'files', { value: [file] })
        await input.trigger('change')

        expect(wrapper.findAll('.image-item').length).toBe(1)
        expect(wrapper.find('.preview-image').exists()).toBe(true)
    })

    it('emits update:files when files are added', async () => {
        const wrapper = createWrapper()
        const file = createMockFile('photo.jpg', 1024, 'image/jpeg')

        const input = wrapper.find('input[type="file"]')
        Object.defineProperty(input.element, 'files', { value: [file] })
        await input.trigger('change')

        const emitted = wrapper.emitted('update:files')
        expect(emitted).toBeTruthy()
        expect(emitted[0][0]).toHaveLength(1)
    })

    it('removes an image when delete button is clicked', async () => {
        const wrapper = createWrapper()
        const file = createMockFile('photo.jpg', 1024, 'image/jpeg')

        const input = wrapper.find('input[type="file"]')
        Object.defineProperty(input.element, 'files', { value: [file] })
        await input.trigger('change')

        expect(wrapper.findAll('.image-item').length).toBe(1)

        // Click the delete button
        await wrapper.find('.image-overlay .el-button').trigger('click')

        expect(wrapper.findAll('.image-item').length).toBe(0)
        expect(global.URL.revokeObjectURL).toHaveBeenCalled()
    })

    it('emits update:files after removal', async () => {
        const wrapper = createWrapper()
        const file = createMockFile('photo.jpg', 1024, 'image/jpeg')

        const input = wrapper.find('input[type="file"]')
        Object.defineProperty(input.element, 'files', { value: [file] })
        await input.trigger('change')

        await wrapper.find('.image-overlay .el-button').trigger('click')

        const emitted = wrapper.emitted('update:files')
        // Last emission should be empty array
        const lastEmit = emitted[emitted.length - 1]
        expect(lastEmit[0]).toHaveLength(0)
    })

    it('rejects non-image files', async () => {
        const wrapper = createWrapper()
        const file = createMockFile('doc.pdf', 1024, 'application/pdf')

        const input = wrapper.find('input[type="file"]')
        Object.defineProperty(input.element, 'files', { value: [file] })
        await input.trigger('change')

        expect(wrapper.findAll('.image-item').length).toBe(0)
    })

    it('rejects files exceeding size limit', async () => {
        const wrapper = createWrapper({ maxSizeMB: 1 })
        // 2MB file
        const file = createMockFile('big.jpg', 2 * 1024 * 1024, 'image/jpeg')

        const input = wrapper.find('input[type="file"]')
        Object.defineProperty(input.element, 'files', { value: [file] })
        await input.trigger('change')

        expect(wrapper.findAll('.image-item').length).toBe(0)
    })

    it('limits number of uploaded images to maxCount', async () => {
        const wrapper = createWrapper({ maxCount: 2 })

        const file1 = createMockFile('a.jpg', 100, 'image/jpeg')
        const file2 = createMockFile('b.jpg', 100, 'image/jpeg')
        const file3 = createMockFile('c.jpg', 100, 'image/jpeg')

        const input = wrapper.find('input[type="file"]')
        Object.defineProperty(input.element, 'files', { value: [file1, file2, file3] })
        await input.trigger('change')

        // Should only add 2 (maxCount)
        expect(wrapper.findAll('.image-item').length).toBe(2)
    })

    it('hides upload trigger when maxCount is reached', async () => {
        const wrapper = createWrapper({ maxCount: 1 })
        const file = createMockFile('a.jpg', 100, 'image/jpeg')

        const input = wrapper.find('input[type="file"]')
        Object.defineProperty(input.element, 'files', { value: [file] })
        await input.trigger('change')

        expect(wrapper.find('.upload-trigger').exists()).toBe(false)
    })

    it('exposes getFiles method', async () => {
        const wrapper = createWrapper()
        const file = createMockFile('photo.jpg', 1024, 'image/jpeg')

        const input = wrapper.find('input[type="file"]')
        Object.defineProperty(input.element, 'files', { value: [file] })
        await input.trigger('change')

        const files = wrapper.vm.getFiles()
        expect(files).toHaveLength(1)
        expect(files[0].name).toBe('photo.jpg')
    })

    it('exposes clear method', async () => {
        const wrapper = createWrapper()
        const file = createMockFile('photo.jpg', 1024, 'image/jpeg')

        const input = wrapper.find('input[type="file"]')
        Object.defineProperty(input.element, 'files', { value: [file] })
        await input.trigger('change')

        expect(wrapper.findAll('.image-item').length).toBe(1)

        wrapper.vm.clear()
        await wrapper.vm.$nextTick()

        expect(wrapper.findAll('.image-item').length).toBe(0)
        expect(global.URL.revokeObjectURL).toHaveBeenCalled()
    })
})
