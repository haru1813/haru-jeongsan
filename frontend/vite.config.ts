import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// 하루정산 화면 (React)
//   포트 5200 — 시설 예약(5180) · 연습용(5190~5191)과 겹치지 않게 떨어뜨렸다.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5200,
    strictPort: true,
    proxy: {
      "/api": "http://localhost:5502",
    },
  },
})
