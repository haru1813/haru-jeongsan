import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    vueDevTools(),
  ],
  // 관리자 화면 개발 서버 — 사장님 화면(5200) 바로 옆
  // /api 요청은 도커의 스프링(5502)으로 넘긴다 — 배포 때 nginx 가 하는 일을 개발 땐 vite 가 대신
  server: {
    port: 5201,
    strictPort: true,
    proxy: { '/api': 'http://localhost:5502' },
  },
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
})
