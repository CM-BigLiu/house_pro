import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 后端接口统一前缀 /api，单机端口 8080，见 docs/接口与数据约定.md 第 1 节
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
