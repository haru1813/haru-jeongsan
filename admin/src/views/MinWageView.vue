<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { minWageApi } from '@/api/minWageApi'
import type { MinWage } from '@/api/types'
import { won } from '@/format'

const list = ref<MinWage[]>([])
const year = ref(new Date().getFullYear() + 1)
const hourlyWage = ref<number>(0)
const error = ref('')

async function load() {
  list.value = await minWageApi.list()
}

async function save() {
  error.value = ''
  try {
    await minWageApi.save(year.value, hourlyWage.value)
    await load()
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e)
  }
}

onMounted(load)
</script>

<template>
  <h2>최저시급</h2>

  <!-- .prevent: 폼 제출 시 페이지가 새로고침되는 기본 동작을 막는다 -->
  <form @submit.prevent="save">
    <input v-model.number="year" type="number" /> 년
    <input v-model.number="hourlyWage" type="number" /> 원
    <button>저장</button>
  </form>
  <p v-if="error" class="error">{{ error }}</p>

  <table>
    <thead>
      <tr>
        <th>연도</th>
        <th>시급</th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="w in list" :key="w.year">
        <td>{{ w.year }}</td>
        <td>{{ won(w.hourlyWage) }}</td>
      </tr>
    </tbody>
  </table>
</template>
