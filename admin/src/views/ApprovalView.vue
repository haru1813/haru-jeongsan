<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { businessApi } from '@/api/businessApi'
import type { AdminBusiness } from '@/api/types'
import { sizeLabel } from '@/format'
import { useApprovalStore } from '@/stores/approval'

const list = ref<AdminBusiness[]>([])
const loading = ref(true)
const error = ref('')
const approval = useApprovalStore()

async function load() {
  loading.value = true
  list.value = await businessApi.listPending()
  loading.value = false
}

/** 처리 후에는 목록과 메뉴 배지를 같이 새로 고친다 */
async function run(action: () => Promise<void>) {
  error.value = ''
  try {
    await action()
    await Promise.all([load(), approval.refresh()])
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e)
  }
}

function approve(b: AdminBusiness) {
  if (!confirm(`${b.name}을(를) 승인할까요?`)) return
  run(() => businessApi.approve(b.id))
}

function reject(b: AdminBusiness) {
  const reason = prompt(`${b.name} 반려 사유`)
  if (reason === null) return // 취소
  run(() => businessApi.reject(b.id, reason))
}

onMounted(load)
</script>

<template>
  <h2>가입 승인</h2>
  <p v-if="error" class="error">{{ error }}</p>

  <p v-if="loading">불러오는 중…</p>
  <p v-else-if="list.length === 0">승인 대기 중인 신청이 없습니다.</p>
  <table v-else>
    <thead>
      <tr>
        <th>신청일</th>
        <th>사업장</th>
        <th>규모</th>
        <th>사장님</th>
        <th>연락처</th>
        <th>처리</th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="b in list" :key="b.id">
        <td>{{ b.appliedAt }}</td>
        <td>{{ b.name }}</td>
        <td>{{ sizeLabel[b.size] }}</td>
        <td>{{ b.ownerName }}</td>
        <td>{{ b.ownerPhone }}</td>
        <td>
          <button @click="approve(b)">승인</button>
          <button @click="reject(b)">반려</button>
        </td>
      </tr>
    </tbody>
  </table>
</template>
