import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    port: 5173,
    proxy: {
      // 前端所有 /api 请求都代理到后端 8080。
      // 后端 application-dev.yml 配置了 context-path=/dev-api，
      // 因此这里要把 /api 重写为 /dev-api/api，才能命中后端的 /dev-api/api/xxx。
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '/dev-api/api')
      }
    }
  }
})
