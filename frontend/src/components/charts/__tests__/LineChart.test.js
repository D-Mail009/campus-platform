import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import { mount } from '@vue/test-utils'
import LineChart from '../LineChart.vue'
import * as echarts from 'echarts'

vi.mock('echarts', () => ({
    init: vi.fn(() => ({
        setOption: vi.fn(),
        resize: vi.fn(),
        dispose: vi.fn()
    }))
}))

describe('LineChart', () => {
    let wrapper

    beforeEach(() => {
        vi.clearAllMocks()
    })

    afterEach(() => {
        if (wrapper) {
            wrapper.unmount()
        }
    })

    it('renders chart container', () => {
        const data = {
            xAxis: ['1/1', '1/2', '1/3'],
            series: [
                { name: '失物', data: [10, 20, 30], color: '#F59E0B' }
            ]
        }

        wrapper = mount(LineChart, {
            props: { data }
        })

        expect(wrapper.find('div').exists()).toBe(true)
    })

    it('initializes echarts on mount', async () => {
        const data = {
            xAxis: ['1/1', '1/2'],
            series: [{ name: 'Test', data: [1, 2] }]
        }

        wrapper = mount(LineChart, {
            props: { data }
        })

        await wrapper.vm.$nextTick()
        expect(echarts.init).toHaveBeenCalled()
    })

    it('applies custom width and height', () => {
        const data = {
            xAxis: [],
            series: []
        }

        wrapper = mount(LineChart, {
            props: {
                data,
                width: '500px',
                height: '300px'
            }
        })

        const div = wrapper.find('div')
        expect(div.attributes('style')).toContain('width: 500px')
        expect(div.attributes('style')).toContain('height: 300px')
    })
})
