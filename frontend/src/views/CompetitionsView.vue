<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { competitionApi, playerApi } from '../api'
import type { Competition, Player } from '../api'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()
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

async function publishComp(id: string) {
  await competitionApi.publish(id)
  competitions.value = await competitionApi.list()
}

const statusLabel: Record<string, string> = {
  DRAFT: '草稿',
  REGISTRATION: '报名中',
  IN_PROGRESS: '进行中',
  COMPLETED: '已结束',
}

const statusClass: Record<string, string> = {
  DRAFT: 'bg-white/[.06] text-white/50',
  REGISTRATION: 'bg-blue-500/10 text-blue-400',
  IN_PROGRESS: 'bg-emerald-500/10 text-emerald-400',
  COMPLETED: 'bg-violet-500/10 text-violet-400',
}
</script>

<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h1 class="text-2xl font-bold text-white">赛事管理</h1>
      <button v-if="auth.isOrganizer || auth.isAdmin" @click="showCreate = true"
              class="rounded-lg bg-amber-500 px-4 py-2 text-sm font-medium text-black hover:bg-amber-400 transition-colors">
        + 新建赛事
      </button>
    </div>

    <!-- 新建表单 -->
    <div v-if="showCreate" class="mb-6 rounded-xl border border-white/[.06] bg-white/[.03] p-6">
      <div class="flex gap-4">
        <input v-model="newComp.name" placeholder="赛事名称" class="rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-2 text-sm flex-1 text-white placeholder:text-white/30" />
        <button @click="createCompetition" class="rounded-lg bg-amber-500 px-4 py-2 text-sm text-black hover:bg-amber-400">创建</button>
        <button @click="showCreate = false" class="rounded-lg border border-white/[.12] px-4 py-2 text-sm text-white/50 hover:bg-white/[.04]">取消</button>
      </div>
    </div>

    <!-- 赛事列表 -->
    <div class="space-y-4">
      <div v-for="comp in competitions" :key="comp.id"
           @click="router.push(`/competitions/${comp.id}`)"
           class="rounded-xl border border-white/[.06] bg-white/[.03] p-6 cursor-pointer hover:border-amber-500/20 transition-colors">
        <div class="flex items-center justify-between">
          <div>
            <h3 class="font-semibold text-white">{{ comp.name }}</h3>
            <div class="mt-1 flex gap-4 text-xs text-white/30">
              <span>{{ comp.registeredPlayers.length }} 名选手</span>
              <span>{{ comp.stages.length }} 个阶段</span>
              <span :class="comp.visibility === 'PUBLIC' ? 'text-emerald-400/50' : 'text-white/20'">
                {{ comp.visibility === 'PUBLIC' ? '已公布' : '私有' }}
              </span>
            </div>
          </div>
          <div class="flex items-center gap-2">
            <button v-if="comp.visibility === 'PRIVATE' && (auth.isAdmin || auth.user?.id === comp.creatorId)"
                    @click.stop="publishComp(comp.id)"
                    class="rounded-lg bg-emerald-500/10 px-3 py-1 text-xs text-emerald-400 hover:bg-emerald-500/20 transition-colors">
              公布
            </button>
            <span class="rounded-full px-3 py-1 text-xs font-medium" :class="statusClass[comp.status] || 'bg-white/[.06] text-white/40'">
              {{ statusLabel[comp.status] || comp.status }}
            </span>
          </div>
        </div>

        <!-- 阶段概览 -->
        <div v-if="comp.stages.length" class="mt-3 flex gap-2">
          <span v-for="stage in comp.stages" :key="stage.id"
                class="rounded-lg bg-white/[.03] border border-white/[.06] px-2 py-1 text-xs text-white/50">
            {{ stage.order }}. {{ stage.name }}
            <span class="text-white/20">({{ stage.type }})</span>
          </span>
        </div>
      </div>
    </div>

    <div v-if="!competitions.length" class="text-center py-12 text-white/25">
      暂无赛事，点击上方按钮创建
    </div>
  </div>
</template>
