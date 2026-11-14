<script setup lang="ts">
import { watch } from 'vue'
import { RouterLink, RouterView, useRouter } from 'vue-router'
import { useApprovalStore } from '@/stores/approval'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const approval = useApprovalStore()
const router = useRouter()

// 로그인한 순간(그리고 새로고침 직후 이미 로그인돼 있으면) 대기 건수를 가져온다
watch(
  () => auth.session,
  (session) => {
    if (session) approval.refresh()
  },
  { immediate: true },
)

async function logout() {
  await auth.logout()
  router.replace('/login')
}
</script>

<template>
  <!-- 로그인 화면은 메뉴 없이 -->
  <RouterView v-if="!auth.session" />

  <div v-else class="layout">
    <nav>
      <h1>하루정산 관리자</h1>
      <RouterLink to="/approvals">
        가입 승인
        <span v-if="approval.pendingCount" class="badge">{{ approval.pendingCount }}</span>
      </RouterLink>
      <RouterLink to="/businesses">고객사</RouterLink>
      <RouterLink to="/min-wage">최저시급</RouterLink>
      <div class="me">
        {{ auth.session.name }}
        <button @click="logout">로그아웃</button>
      </div>
    </nav>
    <main>
      <RouterView />
    </main>
  </div>
</template>
