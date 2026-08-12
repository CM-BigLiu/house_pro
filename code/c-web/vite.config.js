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
      // 后端接口统一前缀 /api，见 docs/接口与数据约定.md 第 1 节
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
