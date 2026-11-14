<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { businessApi } from '@/api/businessApi'
import type { AdminBusiness, ApprovalStatus } from '@/api/types'
import { sizeLabel, statusLabel } from '@/format'

const all = ref<AdminBusiness[]>([])
const loading = ref(true)
const filter = ref<ApprovalStatus | 'ALL'>('APPROVED')

/** 선택한 상태만 보여준다 — filter 나 all 이 바뀌면 자동으로 다시 계산된다 */
const shown = computed(() =>
  filter.value === 'ALL' ? all.value : all.value.filter((b) => b.status === filter.value),
)

onMounted(async () => {
  all.value = await businessApi.listAll()
  loading.value = false
})
</script>

<template>
  <h2>고객사</h2>

  <select v-model="filter">
    <option value="APPROVED">승인</option>
    <option value="PENDING">승인 대기</option>
    <option value="REJECTED">반려</option>
    <option value="ALL">전체</option>
  </select>

  <p v-if="loading">불러오는 중…</p>
  <p v-else-if="shown.length === 0">해당하는 사업장이 없습니다.</p>
  <table v-else>
    <thead>
      <tr>
        <th>사업장</th>
        <th>사장님</th>
        <th>규모</th>
        <th>임금지급일</th>
        <th>직원</th>
        <th>이번 달 명세서</th>
        <th>상태</th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="b in shown" :key="b.id">
        <td>{{ b.name }}</td>
        <td>{{ b.ownerName }}</td>
        <td>{{ sizeLabel[b.size] }}</td>
        <td>매월 {{ b.payday }}일</td>
        <td>{{ b.employeeCount }}명</td>
        <td>{{ b.payslipsSentThisMonth }} / {{ b.employeeCount }}</td>
        <td>
          {{ statusLabel[b.status] }}
          <small v-if="b.approvedAt">({{ b.approvedAt }})</small>
          <small v-if="b.rejectReason">— {{ b.rejectReason }}</small>
        </td>
      </tr>
    </tbody>
  </table>
</template>
