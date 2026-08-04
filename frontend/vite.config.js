import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
    plugins: [vue()],
    build: {
        outDir: '../backend/src/main/resources/static',
        emptyOutDir: true
    },
    resolve: {
        alias: {
            '@': '/src'
        }
    },
    server: {
        port: 5173,
        open: true,
        strictPort: true,
        hmr: {
            overlay: true
        },
        proxy: {
            '/api': {
                target: 'http://localhost:8081',
                changeOrigin: true,
                secure: false
            },
            '/uploads': {
                target: 'http://localhost:8081',
                changeOrigin: true,
                secure: false
            }
        }
    },
    test: {
        environment: 'jsdom',
        globals: true
    }
})
