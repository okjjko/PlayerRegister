<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { competitionApi } from '../api'
import type { Competition } from '../api'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const competitions = ref<Competition[]>([])
const router = useRouter()
const auth = useAuthStore()

onMounted(async () => {
  try {
    competitions.value = await competitionApi.list()
  } catch {
    // 未登录可能获取不到，展示空列表
  }
})

const statusLabel: Record<string, string> = {
  DRAFT: '筹备中',
  REGISTRATION: '报名中',
  IN_PROGRESS: '进行中',
  COMPLETED: '已结束',
}
const statusClass: Record<string, string> = {
  DRAFT: 'bg-white/[.06] text-white/40',
  REGISTRATION: 'bg-amber-500/10 text-amber-400',
  IN_PROGRESS: 'bg-emerald-500/10 text-emerald-400',
  COMPLETED: 'bg-blue-500/10 text-blue-400',
}
</script>

<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h1 class="text-2xl font-bold text-white">赛事展示</h1>
      <span class="text-xs text-white/25">所有已公布的赛事</span>
    </div>

    <div v-if="competitions.length" class="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
      <div v-for="comp in competitions" :key="comp.id"
           class="rounded-xl border border-white/[.06] bg-white/[.03] p-5 hover:border-white/[.12] transition-all cursor-pointer"
           @click="router.push(`/competitions/${comp.id}`)">
        <div class="flex items-center justify-between mb-3">
          <h3 class="font-semibold text-white">{{ comp.name }}</h3>
          <span class="rounded-full px-2.5 py-0.5 text-xs font-medium"
                :class="statusClass[comp.status] || 'bg-white/[.06] text-white/40'">
            {{ statusLabel[comp.status] || comp.status }}
          </span>
        </div>
        <div class="flex gap-4 text-xs text-white/30">
          <span>{{ comp.stages.length }} 个阶段</span>
          <span>{{ comp.registeredPlayers.length }} 名选手</span>
        </div>
      </div>
    </div>

    <div v-else class="text-center py-16 text-white/25">
      <p class="text-lg mb-2">暂无公开赛事</p>
      <p class="text-sm">赛事发布后将在此展示</p>
    </div>
  </div>
</template>
