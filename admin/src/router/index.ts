import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import ApprovalView from '@/views/ApprovalView.vue'
import BusinessesView from '@/views/BusinessesView.vue'
import LoginView from '@/views/LoginView.vue'
import MinWageView from '@/views/MinWageView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/login', component: LoginView, meta: { public: true } },
    { path: '/', redirect: '/approvals' },
    { path: '/approvals', component: ApprovalView },
    { path: '/businesses', component: BusinessesView },
    { path: '/min-wage', component: MinWageView },
  ],
})

/**
 * 화면을 옮길 때마다 먼저 검사한다.
 *   로그인 안 했으면 → 로그인 화면으로 (가려던 주소는 redirect 에 담아둔다)
 *   로그인 했는데 로그인 화면으로 가면 → 첫 화면으로
 * ★이건 화면을 숨기는 것뿐이다★ — 진짜 보호는 스프링이 모든 /api/admin 요청에서 세션을 확인하는 것이다.
 */
router.beforeEach((to) => {
  const auth = useAuthStore()
  if (!to.meta.public && !auth.session) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.path === '/login' && auth.session) {
    return '/'
  }
})

export default router
