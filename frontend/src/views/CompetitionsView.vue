<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { competitionApi, playerApi } from '../api'
import type { Competition, Player } from '../api'

const router = useRouter()
const competitions = ref<Competition[]>([])
const players = ref<Player[]>([])
const showCreate = ref(false)
const newComp = ref({ name: '' })

onMounted(async () => {
  competitions.value = await competitionApi.list()
  players.value = await playerApi.list()
})

async function createCompetition() {
  const comp = await competitionApi.create({ name: newComp.value.name })
  competitions.value.push(comp)
  newComp.value = { name: '' }
  showCreate.value = false
}

const statusLabel: Record<string, string> = {
  DRAFT: '草稿',
  REGISTRATION: '报名中',
  IN_PROGRESS: '进行中',
  COMPLETED: '已结束',
}

const statusClass: Record<string, string> = {
  DRAFT: 'bg-gray-100 text-gray-600',
  REGISTRATION: 'bg-blue-50 text-blue-600',
  IN_PROGRESS: 'bg-green-50 text-green-600',
  COMPLETED: 'bg-purple-50 text-purple-600',
}
</script>

<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h1 class="text-2xl font-bold text-gray-900">赛事管理</h1>
      <button @click="showCreate = true" class="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700">
        + 新建赛事
      </button>
    </div>

    <!-- 新建表单 -->
    <div v-if="showCreate" class="mb-6 rounded-lg bg-white p-6 shadow-sm border border-gray-200">
      <div class="flex gap-4">
        <input v-model="newComp.name" placeholder="赛事名称" class="rounded border border-gray-300 px-3 py-2 text-sm flex-1" />
        <button @click="createCompetition" class="rounded bg-indigo-600 px-4 py-2 text-sm text-white">创建</button>
        <button @click="showCreate = false" class="rounded border px-4 py-2 text-sm text-gray-600">取消</button>
      </div>
    </div>

    <!-- 赛事列表 -->
    <div class="space-y-4">
      <div v-for="comp in competitions" :key="comp.id"
           @click="router.push(`/competitions/${comp.id}`)"
           class="rounded-lg bg-white p-6 shadow-sm border border-gray-200 cursor-pointer hover:border-indigo-300 transition-colors">
        <div class="flex items-center justify-between">
          <div>
            <h3 class="font-semibold text-gray-900">{{ comp.name }}</h3>
            <div class="mt-1 flex gap-4 text-xs text-gray-400">
              <span>{{ comp.registeredPlayers.length }} 名选手</span>
              <span>{{ comp.stages.length }} 个阶段</span>
            </div>
          </div>
          <span class="rounded-full px-3 py-1 text-xs font-medium" :class="statusClass[comp.status] || 'bg-gray-100'">
            {{ statusLabel[comp.status] || comp.status }}
          </span>
        </div>

        <!-- 阶段概览 -->
        <div v-if="comp.stages.length" class="mt-3 flex gap-2">
          <span v-for="stage in comp.stages" :key="stage.id"
                class="rounded bg-gray-50 border border-gray-200 px-2 py-1 text-xs text-gray-600">
            {{ stage.order }}. {{ stage.name }}
            <span class="text-gray-400">({{ stage.type }})</span>
          </span>
        </div>
      </div>
    </div>

    <div v-if="!competitions.length" class="text-center py-12 text-gray-400">
      暂无赛事，点击上方按钮创建
    </div>
  </div>
</template>
