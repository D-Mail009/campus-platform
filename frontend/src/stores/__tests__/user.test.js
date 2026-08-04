import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useUserStore } from '../user'

vi.mock('../../api/auth', () => ({
    login: vi.fn(),
    register: vi.fn()
}))

vi.mock('../../api/user', () => ({
    getProfile: vi.fn(),
    updateProfile: vi.fn()
}))

import * as authApi from '../../api/auth'
import * as userApi from '../../api/user'

describe('useUserStore', () => {
    beforeEach(() => {
        setActivePinia(createPinia())
        localStorage.clear()
        vi.clearAllMocks()
    })

    it('initializes with empty state when no localStorage data', () => {
        const store = useUserStore()
        expect(store.token).toBe('')
        expect(store.user).toBeNull()
        expect(store.isLoggedIn).toBe(false)
        expect(store.isAdmin).toBe(false)
    })

    it('initializes from localStorage if data exists', () => {
        localStorage.setItem('token', 'saved-token')
        localStorage.setItem('user', JSON.stringify({ name: 'Test', role: 'ADMIN' }))
        setActivePinia(createPinia())
        const store = useUserStore()
        expect(store.token).toBe('saved-token')
        expect(store.user.name).toBe('Test')
        expect(store.isLoggedIn).toBe(true)
        expect(store.isAdmin).toBe(true)
    })

    it('login stores token and user info', async () => {
        authApi.login.mockResolvedValue({
            data: { token: 'jwt-123', userId: 1, studentId: 'S001', name: 'Alice', role: 'USER' }
        })
        const store = useUserStore()
        await store.login({ studentId: 'S001', password: '123456' })

        expect(store.token).toBe('jwt-123')
        expect(store.user.userId).toBe(1)
        expect(store.user.name).toBe('Alice')
        expect(store.isLoggedIn).toBe(true)
        expect(localStorage.getItem('token')).toBe('jwt-123')
    })

    it('logout clears auth state and localStorage', async () => {
        localStorage.setItem('token', 'jwt-123')
        localStorage.setItem('user', JSON.stringify({ name: 'Alice' }))
        setActivePinia(createPinia())
        const store = useUserStore()

        await store.logout()
        expect(store.token).toBe('')
        expect(store.user).toBeNull()
        expect(store.isLoggedIn).toBe(false)
        expect(localStorage.getItem('token')).toBeNull()
        expect(localStorage.getItem('user')).toBeNull()
    })

    it('register calls authApi.register', async () => {
        authApi.register.mockResolvedValue({ data: { id: 1 } })
        const store = useUserStore()
        const res = await store.register({ studentId: 'S002', password: 'pass' })
        expect(authApi.register).toHaveBeenCalledWith({ studentId: 'S002', password: 'pass' })
        expect(res.data.id).toBe(1)
    })

    it('fetchProfile updates user state', async () => {
        localStorage.setItem('token', 'jwt-123')
        userApi.getProfile.mockResolvedValue({
            data: { userId: 1, name: 'Alice', creditScore: 100, role: 'USER' }
        })
        const store = useUserStore()
        const profile = await store.fetchProfile()

        expect(profile.name).toBe('Alice')
        expect(store.user.creditScore).toBe(100)
        expect(JSON.parse(localStorage.getItem('user')).name).toBe('Alice')
    })

    it('updateProfile updates user state', async () => {
        userApi.updateProfile.mockResolvedValue({
            data: { userId: 1, name: 'Bob', department: 'CS' }
        })
        const store = useUserStore()
        const profile = await store.updateProfile({ name: 'Bob', department: 'CS' })

        expect(profile.name).toBe('Bob')
        expect(store.user.department).toBe('CS')
    })

    it('isAdmin returns false for non-admin users', async () => {
        authApi.login.mockResolvedValue({
            data: { token: 'jwt-123', userId: 1, name: 'User', role: 'USER' }
        })
        const store = useUserStore()
        await store.login({ studentId: 'S001', password: '123456' })
        expect(store.isAdmin).toBe(false)
    })
})
