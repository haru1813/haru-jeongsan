<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()

const loginId = ref('')
const password = ref('')
const error = ref('')
const submitting = ref(false)

async function submit() {
  error.value = ''
  submitting.value = true
  try {
    await auth.login(loginId.value, password.value)
    // 로그인 전에 가려던 주소가 있으면 그리로, 없으면 첫 화면으로
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
    router.replace(redirect)
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e)
    password.value = ''
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="login">
    <h1>하루정산 관리자</h1>
    <form @submit.prevent="submit">
      <input v-model="loginId" placeholder="아이디" autocomplete="username" required />
      <input v-model="password" type="password" placeholder="비밀번호" autocomplete="current-password" required />
      <button :disabled="submitting">{{ submitting ? '확인 중…' : '로그인' }}</button>
    </form>
    <p v-if="error" class="error">{{ error }}</p>
  </div>
</template>
