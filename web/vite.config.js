import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/auth-api': {
        target: 'http://192.168.1.112:8083',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/auth-api/, '')
      },
      '/api': {
        target: 'http://192.168.1.112:8081',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '')
      },
      '/course-api': {
        target: 'http://192.168.1.112:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/course-api/, '')
      },
      '/order-api': {
        target: 'http://192.168.1.112:8084',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/order-api/, '')
      }
    }
  }
})
