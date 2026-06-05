<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { competitionApi, playerApi } from '../api'
import type { Competition, Player } from '../api'

const route = useRoute()
const comp = ref<Competition | null>(null)
const players = ref<Player[]>([])
const loading = ref(true)
const showAddStage = ref(false)
const selectedPlayerId = ref('')

const stageForm = ref({
  name: '',
  order: 1,
  stageType: 'GROUP',
  playersPerGroup: 4,
  tracksPerGroup: 1,
  assignmentStrategy: 'RANDOM',
  matchFormat: 'BO1',
  totalRounds: 5,
  rounds: 1,
  advancementRuleType: 'TOP_N',
  advancementRuleConfig: '{"topN":2}',
})

const statusLabel: Record<string, string> = {
  DRAFT: '草稿', REGISTRATION: '报名中', IN_PROGRESS: '进行中', COMPLETED: '已结束',
}

const stageTypeLabel: Record<string, string> = {
  GROUP: '小组赛', KNOCKOUT: '淘汰赛', SWISS: '瑞士轮', ROUND_ROBIN: '循环赛',
}

onMounted(async () => {
  const id = route.params.id as string
  comp.value = await competitionApi.get(id)
  players.value = await playerApi.list()
  loading.value = false
})

const availablePlayers = computed(() => {
  if (!comp.value) return []
  const registeredIds = new Set(comp.value.registeredPlayers.map(p => p.id))
  return players.value.filter(p => !registeredIds.has(p.id))
})

async function refresh() {
  if (comp.value) {
    comp.value = await competitionApi.get(comp.value.id)
  }
}

async function openRegistration() {
  if (comp.value) {
    comp.value = await competitionApi.openRegistration(comp.value.id)
  }
}

async function registerPlayer() {
  if (comp.value && selectedPlayerId.value) {
    comp.value = await competitionApi.registerPlayer(comp.value.id, selectedPlayerId.value)
    selectedPlayerId.value = ''
  }
}

async function startCompetition() {
  if (comp.value) {
    comp.value = await competitionApi.start(comp.value.id)
  }
}

async function advance() {
  if (comp.value) {
    comp.value = await competitionApi.advance(comp.value.id)
  }
}

async function addStage() {
  if (!comp.value) return
  const f = stageForm.value
  const data: Record<string, unknown> = {
    name: f.name,
    order: f.order,
    stageType: f.stageType,
    advancementRuleType: f.advancementRuleType,
    advancementRuleConfig: f.advancementRuleConfig,
  }
  if (f.stageType === 'GROUP') {
    data.playersPerGroup = f.playersPerGroup
    data.tracksPerGroup = f.tracksPerGroup
    data.assignmentStrategy = f.assignmentStrategy
  } else if (f.stageType === 'KNOCKOUT') {
    data.matchFormat = f.matchFormat
  } else if (f.stageType === 'SWISS') {
    data.totalRounds = f.totalRounds
  } else if (f.stageType === 'ROUND_ROBIN') {
    data.rounds = f.rounds
  }
  await competitionApi.addStage(comp.value.id, data)
  showAddStage.value = false
  await refresh()
}
</script>

<template>
  <div v-if="loading" class="text-center py-12 text-white/30">加载中...</div>
  <div v-else-if="comp">
    <!-- 头部 -->
    <div class="flex items-center justify-between mb-6">
      <div>
        <h1 class="text-2xl font-bold text-white">{{ comp.name }}</h1>
        <span class="mt-1 inline-block rounded-full px-3 py-1 text-xs font-medium bg-blue-500/10 text-blue-400">
          {{ statusLabel[comp.status] }}
        </span>
      </div>
      <div class="flex gap-2">
        <button v-if="comp.status === 'DRAFT'" @click="openRegistration"
                class="rounded-lg bg-blue-600 px-4 py-2 text-sm text-white hover:bg-blue-500">
          开启报名
        </button>
        <button v-if="comp.status === 'DRAFT' || comp.status === 'REGISTRATION'" @click="showAddStage = true"
                class="rounded-lg border border-amber-500/30 px-4 py-2 text-sm text-amber-400 hover:bg-amber-500/10">
          + 添加阶段
        </button>
        <button v-if="comp.status === 'REGISTRATION'" @click="startCompetition"
                class="rounded-lg bg-emerald-600 px-4 py-2 text-sm text-white hover:bg-emerald-500">
          开始赛事
        </button>
        <button v-if="comp.status === 'IN_PROGRESS'" @click="advance"
                class="rounded-lg bg-orange-500 px-4 py-2 text-sm text-white hover:bg-orange-400">
          晋级下一阶段
        </button>
      </div>
    </div>

    <!-- 添加阶段表单 -->
    <div v-if="showAddStage" class="mb-6 rounded-xl border border-white/[.06] bg-white/[.03] p-6">
      <h3 class="font-medium text-white mb-4">添加阶段</h3>
      <div class="grid gap-3 md:grid-cols-3">
        <input v-model="stageForm.name" placeholder="阶段名称" class="rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-2 text-sm text-white placeholder:text-white/30" />
        <input v-model.number="stageForm.order" type="number" min="1" placeholder="顺序" class="rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-2 text-sm text-white placeholder:text-white/30" />
        <select v-model="stageForm.stageType" class="rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-2 text-sm text-white">
          <option value="GROUP">小组赛</option>
          <option value="KNOCKOUT">淘汰赛</option>
          <option value="SWISS">瑞士轮</option>
          <option value="ROUND_ROBIN">循环赛</option>
        </select>
        <template v-if="stageForm.stageType === 'GROUP'">
          <input v-model.number="stageForm.playersPerGroup" type="number" min="2" placeholder="每组人数" class="rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-2 text-sm text-white placeholder:text-white/30" />
          <input v-model.number="stageForm.tracksPerGroup" type="number" min="1" placeholder="每组赛道数" class="rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-2 text-sm text-white placeholder:text-white/30" />
          <select v-model="stageForm.assignmentStrategy" class="rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-2 text-sm text-white">
            <option value="RANDOM">随机</option>
            <option value="SNAKE">蛇形</option>
            <option value="SEEDED">种子</option>
          </select>
        </template>
        <template v-if="stageForm.stageType === 'KNOCKOUT'">
          <select v-model="stageForm.matchFormat" class="rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-2 text-sm text-white">
            <option value="BO1">BO1</option>
            <option value="BO3">BO3</option>
            <option value="BO5">BO5</option>
          </select>
        </template>
        <template v-if="stageForm.stageType === 'SWISS'">
          <input v-model.number="stageForm.totalRounds" type="number" min="1" placeholder="总轮数" class="rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-2 text-sm text-white placeholder:text-white/30" />
        </template>
      </div>
      <div class="mt-3 flex gap-2">
        <button @click="addStage" class="rounded-lg bg-amber-500 px-4 py-2 text-sm text-black hover:bg-amber-400">确认添加</button>
        <button @click="showAddStage = false" class="rounded-lg border border-white/[.12] px-4 py-2 text-sm text-white/50 hover:bg-white/[.04]">取消</button>
      </div>
    </div>

    <div class="grid gap-6 md:grid-cols-2">
      <!-- 阶段列表 -->
      <div class="rounded-xl border border-white/[.06] bg-white/[.03] p-6">
        <h2 class="font-semibold text-white mb-4">阶段配置</h2>
        <div v-if="comp.stages.length" class="space-y-3">
          <div v-for="stage in comp.stages" :key="stage.id"
               class="flex items-center justify-between rounded-lg border border-white/[.04] bg-white/[.03] px-4 py-3">
            <div>
              <span class="font-medium text-sm text-white">{{ stage.order }}. {{ stage.name }}</span>
              <span class="ml-2 text-xs text-white/25">{{ stageTypeLabel[stage.type] || stage.type }}</span>
            </div>
            <span class="rounded px-2 py-0.5 text-xs"
                  :class="stage.status === 'COMPLETED' ? 'bg-emerald-500/10 text-emerald-400' : stage.status === 'IN_PROGRESS' ? 'bg-blue-500/10 text-blue-400' : 'bg-white/[.06] text-white/35'">
              {{ stage.status === 'COMPLETED' ? '已完成' : stage.status === 'IN_PROGRESS' ? '进行中' : '待开始' }}
            </span>
          </div>
        </div>
        <p v-else class="text-sm text-white/25">未配置阶段</p>
      </div>

      <!-- 选手列表 -->
      <div class="rounded-xl border border-white/[.06] bg-white/[.03] p-6">
        <h2 class="font-semibold text-white mb-4">参赛选手 ({{ comp.registeredPlayers.length }})</h2>
        <div v-if="comp.registeredPlayers.length" class="space-y-1 mb-4">
          <div v-for="player in comp.registeredPlayers" :key="player.id"
               class="flex items-center justify-between rounded-lg px-3 py-2 text-sm">
            <span class="text-white">{{ player.name }}</span>
            <span v-if="player.team" class="text-xs text-white/25">{{ player.team }}</span>
          </div>
        </div>
        <p v-else class="text-sm text-white/25 mb-4">暂无选手</p>

        <!-- 报名选手 -->
        <div v-if="comp.status === 'DRAFT' || comp.status === 'REGISTRATION'" class="border-t border-white/[.06] pt-4">
          <div class="flex gap-2">
            <select v-model="selectedPlayerId" class="rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-1.5 text-sm flex-1 text-white">
              <option value="">选择选手报名...</option>
              <option v-for="p in availablePlayers" :key="p.id" :value="p.id">{{ p.name }}{{ p.team ? ` (${p.team})` : '' }}</option>
            </select>
            <button @click="registerPlayer" :disabled="!selectedPlayerId"
                    class="rounded-lg bg-amber-500 px-3 py-1.5 text-sm text-black hover:bg-amber-400 disabled:opacity-50">
              报名
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
