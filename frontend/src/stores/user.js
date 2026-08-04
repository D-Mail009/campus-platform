import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as authApi from '../api/auth'
import * as userApi from '../api/user'

export const useUserStore = defineStore('user', () => {
    const token = ref(localStorage.getItem('token') || '')
    const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

    const isLoggedIn = computed(() => !!token.value)
    const isAdmin = computed(() => user.value?.role === 'ADMIN')

    function setAuth(tokenValue, userValue) {
        token.value = tokenValue
        user.value = userValue
        localStorage.setItem('token', tokenValue)
        localStorage.setItem('user', JSON.stringify(userValue))
    }

    function clearAuth() {
        token.value = ''
        user.value = null
        localStorage.removeItem('token')
        localStorage.removeItem('user')
    }

    async function login(credentials) {
        const res = await authApi.login(credentials)
        console.log('Login response:', res)
        const { token: tk, ...userInfo } = res.data
        console.log('Token:', tk)
        console.log('User info:', userInfo)
        setAuth(tk, userInfo)
        console.log('After setAuth - user:', user.value)
        console.log('After setAuth - isAdmin:', isAdmin.value)
        return res
    }

    async function register(data) {
        const res = await authApi.register(data)
        console.log('Register response:', res)
        return res
    }

    async function logout() {
        clearAuth()
    }

    async function fetchProfile() {
        const res = await userApi.getProfile()
        user.value = res.data
        localStorage.setItem('user', JSON.stringify(res.data))
        return res.data
    }

    async function updateProfile(data) {
        const res = await userApi.updateProfile(data)
        user.value = res.data
        localStorage.setItem('user', JSON.stringify(res.data))
        return res.data
    }

    return {
        token,
        user,
        isLoggedIn,
        isAdmin,
        login,
        register,
        logout,
        fetchProfile,
        updateProfile,
        clearAuth
    }
})
