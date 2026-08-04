import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import './assets/theme.css'
import App from './App.vue'
import router from './router'
import { useThemeStore } from './stores/theme'

// 【强力】彻底禁用和移除所有 Service Worker
if ('serviceWorker' in navigator) {
  console.log('===== FORCE UNREGISTERING ALL SERVICE WORKERS =====')
  navigator.serviceWorker.getRegistrations().then(registrations => {
    for (const registration of registrations) {
      registration.unregister().then(success => {
        console.log('Service Worker unregister:', success)
      })
    }
  })
  // 清除所有浏览器缓存
  if ('caches' in window) {
    caches.keys().then(names => {
      for (const name of names) {
        caches.delete(name).then(() => {
          console.log('Cache deleted:', name)
        })
      }
    })
  }
}

// 1. Create app instance
const app = createApp(App)

// 2. Create Pinia instance
const pinia = createPinia()

// 3. Install plugins IN CORRECT ORDER:
app.use(pinia)
app.use(router)
app.use(ElementPlus, { locale: zhCn })

// 4. Mount to DOM FIRST
app.mount('#app')

// 5. Now initialize theme store AFTER mount
const themeStore = useThemeStore()
themeStore.initTheme()
