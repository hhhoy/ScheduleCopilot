// ==================== 文件路径：frontend/vite.config.ts ====================

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],

  // 路径别名：@ -> src/
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src'),
    },
  },

  // 开发服务器
  server: {
    port: 5173,
    open: true,
    // API 代理：将前端的 /api 请求转发到后端服务
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        // 可选：重写路径（此处无需重写，后端接口路径即 /api/...）
        // rewrite: (path) => path.replace(/^\/api/, ''),
      },
    },
  },

  // 构建配置
  build: {
    outDir: 'dist',
    sourcemap: true,
    // 打包后文件体积警告阈值（单位 kB）
    chunkSizeWarningLimit: 1000,
    rollupOptions: {
      output: {
        // 将 node_modules 中的依赖分包，优化缓存
        manualChunks: {
          vendor: ['vue', 'vue-router', 'pinia', 'axios'],
          ui: ['element-plus', '@element-plus/icons-vue'],
          charts: ['echarts', 'vue-echarts'],
        },
      },
    },
  },
})
