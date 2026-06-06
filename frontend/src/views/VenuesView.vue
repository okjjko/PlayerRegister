<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { venueApi, playerApi, registrationApi } from '../api'
import type { Venue, Player, Registration, CsvImportResult } from '../api'

const venues = ref<Venue[]>([])
const players = ref<Player[]>([])
const showAddVenue = ref(false)
const newVenue = ref({ name: '', location: '' })
const showAddTrack = ref<string | null>(null)
const newTrack = ref({ name: '', capacity: 10 })
const showRegister = ref<string | null>(null)
const registerPlayerId = ref('')
const trackRegistrations = ref<Registration[]>([])
const showImport = ref<string | null>(null)
const importFile = ref<File | null>(null)
const importing = ref(false)
const importResult = ref<CsvImportResult | null>(null)
const importError = ref('')

onMounted(async () => {
  venues.value = await venueApi.list()
  players.value = await playerApi.list()
})

async function addVenue() {
  const v = await venueApi.create(newVenue.value)
  venues.value.push(v)
  newVenue.value = { name: '', location: '' }
  showAddVenue.value = false
}

async function addTrack(venueId: string) {
  const t = await venueApi.addTrack(venueId, newTrack.value)
  const venue = venues.value.find(v => v.id === venueId)
  if (venue) venue.tracks.push(t)
  newTrack.value = { name: '', capacity: 10 }
  showAddTrack.value = null
}

async function registerToTrack(trackId: string) {
  await registrationApi.register(trackId, registerPlayerId.value)
  showRegister.value = null
  registerPlayerId.value = ''
  await loadRegistrations(trackId)
}

async function loadRegistrations(trackId: string) {
  trackRegistrations.value = await registrationApi.listByTrack(trackId)
  showRegister.value = trackId
}

function openImport(trackId: string) {
  showImport.value = trackId
  showRegister.value = null
  importFile.value = null
  importResult.value = null
  importError.value = ''
}

function onFileChange(e: Event) {
  const target = e.target as HTMLInputElement
  importFile.value = target.files?.[0] ?? null
  importResult.value = null
  importError.value = ''
}

async function doImport(trackId: string) {
  if (!importFile.value) return
  importing.value = true
  importError.value = ''
  try {
    importResult.value = await registrationApi.importCsv(trackId, importFile.value)
    await loadRegistrations(trackId)
    await venueApi.list().then(v => venues.value = v)
  } catch (e: any) {
    importError.value = e?.response?.data?.detail || e?.message || '导入失败'
  } finally {
    importing.value = false
  }
}
</script>

<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h1 class="text-2xl font-bold text-white">场地管理</h1>
      <button @click="showAddVenue = true" class="rounded-lg bg-amber-500 px-4 py-2 text-sm font-medium text-black hover:bg-amber-400 transition-colors">
        + 新建场地
      </button>
    </div>

    <!-- 新建场地表单 -->
    <div v-if="showAddVenue" class="mb-6 rounded-xl border border-white/[.06] bg-white/[.03] p-6">
      <h3 class="font-medium text-white mb-4">新建场地</h3>
      <div class="flex gap-4">
        <input v-model="newVenue.name" placeholder="场地名称" class="rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-2 text-sm flex-1 text-white placeholder:text-white/30" />
        <input v-model="newVenue.location" placeholder="地址（可选）" class="rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-2 text-sm flex-1 text-white placeholder:text-white/30" />
        <button @click="addVenue" class="rounded-lg bg-amber-500 px-4 py-2 text-sm text-black hover:bg-amber-400">创建</button>
        <button @click="showAddVenue = false" class="rounded-lg border border-white/[.12] px-4 py-2 text-sm text-white/50 hover:bg-white/[.04]">取消</button>
      </div>
    </div>

    <!-- 场地列表 -->
    <div class="grid gap-6 md:grid-cols-2">
      <div v-for="venue in venues" :key="venue.id" class="rounded-xl border border-white/[.06] bg-white/[.03] p-6">
        <div class="flex items-center justify-between mb-4">
          <div>
            <h3 class="font-semibold text-white">{{ venue.name }}</h3>
            <p v-if="venue.location" class="text-sm text-white/35">{{ venue.location }}</p>
          </div>
          <span class="rounded-full bg-amber-500/10 px-3 py-1 text-xs font-medium text-amber-400">
            {{ venue.tracks.length }} 条赛道
          </span>
        </div>

        <!-- 赛道列表 -->
        <div v-if="venue.tracks.length" class="space-y-2 mb-4">
          <div v-for="track in venue.tracks" :key="track.id"
               class="flex items-center justify-between rounded-lg border border-white/[.04] bg-white/[.03] px-4 py-2">
            <div>
              <span class="text-sm font-medium text-white">{{ track.name }}</span>
              <span class="ml-2 text-xs text-white/30">容量: {{ track.capacity }}</span>
            </div>
            <div class="flex gap-2">
              <span class="rounded px-2 py-0.5 text-xs"
                    :class="track.status === 'ACTIVE' ? 'bg-emerald-500/10 text-emerald-400' : 'bg-yellow-500/10 text-yellow-400'">
                {{ track.status === 'ACTIVE' ? '开放' : track.status === 'MAINTENANCE' ? '维护中' : track.status }}
              </span>
              <button @click="loadRegistrations(track.id)" class="text-xs text-amber-400 hover:underline">报名</button>
              <button @click="openImport(track.id)" class="text-xs text-amber-400 hover:underline">批量导入</button>
            </div>
          </div>
        </div>

        <!-- 报名面板 -->
        <div v-if="showRegister && venue.tracks.some(t => t.id === showRegister)" class="mb-4 rounded-lg border border-amber-500/10 bg-amber-500/5 p-3">
          <p class="text-xs font-medium text-amber-400 mb-2">报名记录</p>
          <div v-if="trackRegistrations.length">
            <div v-for="reg in trackRegistrations" :key="reg.id" class="flex items-center justify-between text-xs py-1">
              <span class="text-white/70">{{ reg.player.name }}</span>
              <span class="rounded px-1.5 py-0.5"
                    :class="reg.status === 'CONFIRMED' ? 'bg-emerald-500/10 text-emerald-400' : reg.status === 'PENDING' ? 'bg-white/[.06] text-white/40' : 'bg-red-500/10 text-red-400'">
                {{ reg.status === 'CONFIRMED' ? '已确认' : reg.status === 'PENDING' ? '待确认' : '已取消' }}
              </span>
            </div>
          </div>
          <p v-else class="text-xs text-white/25">暂无报名</p>
          <div class="mt-2 flex gap-2">
            <select v-model="registerPlayerId" class="rounded-lg border border-amber-500/20 bg-white/[.04] px-2 py-1 text-xs flex-1 text-white">
              <option value="">选择选手...</option>
              <option v-for="p in players" :key="p.id" :value="p.id">{{ p.name }}</option>
            </select>
            <button @click="registerToTrack(showRegister)" :disabled="!registerPlayerId"
                    class="rounded-lg bg-amber-500 px-3 py-1 text-xs text-black hover:bg-amber-400 disabled:opacity-50">
              报名
            </button>
          </div>
        </div>

        <!-- 批量导入面板 -->
        <div v-if="showImport && venue.tracks.some(t => t.id === showImport)"
             class="mb-4 rounded-lg border border-amber-500/10 bg-amber-500/5 p-4">
          <p class="text-xs font-medium text-amber-400 mb-3">CSV 批量导入选手并报名</p>
          <p class="text-xs text-white/30 mb-3">CSV 格式: name,team,contact（首行为表头，name 必填）</p>

          <div class="flex gap-2 items-center mb-3">
            <input type="file" accept=".csv" @change="onFileChange"
                   class="text-xs text-white/50 file:mr-2 file:rounded-lg file:border-0 file:bg-amber-500/20 file:px-3 file:py-1 file:text-xs file:text-amber-400 hover:file:bg-amber-500/30" />
            <button @click="doImport(showImport)" :disabled="!importFile || importing"
                    class="rounded-lg bg-amber-500 px-4 py-1.5 text-xs font-medium text-black hover:bg-amber-400 disabled:opacity-50">
              {{ importing ? '导入中...' : '开始导入' }}
            </button>
            <button @click="showImport = null" class="rounded-lg border border-white/[.12] px-3 py-1.5 text-xs text-white/50 hover:bg-white/[.04]">关闭</button>
          </div>

          <!-- 错误提示 -->
          <div v-if="importError" class="mb-2 rounded-lg bg-red-500/10 border border-red-500/20 px-3 py-2 text-xs text-red-400">
            {{ importError }}
          </div>

          <!-- 导入结果 -->
          <div v-if="importResult">
            <div class="flex gap-4 mb-2 text-xs">
              <span class="text-white/50">总行数: {{ importResult.totalRows }}</span>
              <span class="text-emerald-400">成功: {{ importResult.successCount }}</span>
              <span v-if="importResult.failedCount > 0" class="text-red-400">失败: {{ importResult.failedCount }}</span>
            </div>

            <!-- 成功列表 -->
            <div v-if="importResult.imported.length" class="mb-2">
              <p class="text-xs text-white/40 mb-1">已导入选手:</p>
              <div class="max-h-32 overflow-y-auto space-y-0.5">
                <div v-for="p in importResult.imported" :key="p.registrationId" class="text-xs text-white/60 py-0.5">
                  第{{ p.rowNumber }}行: {{ p.name }}<span v-if="p.team" class="text-white/30">（{{ p.team }}）</span>
                </div>
              </div>
            </div>

            <!-- 失败列表 -->
            <div v-if="importResult.errors.length">
              <p class="text-xs text-red-400/70 mb-1">失败详情:</p>
              <div class="max-h-32 overflow-y-auto space-y-0.5">
                <div v-for="e in importResult.errors" :key="e.rowNumber" class="text-xs text-red-400/60 py-0.5">
                  第{{ e.rowNumber }}行: {{ e.reason }} <span class="text-white/20">「{{ e.rowData }}」</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 添加赛道 -->
        <div v-if="showAddTrack === venue.id" class="flex gap-2 mb-2">
          <input v-model="newTrack.name" placeholder="赛道名称" class="rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-1.5 text-sm flex-1 text-white placeholder:text-white/30" />
          <input v-model.number="newTrack.capacity" type="number" min="1" placeholder="容量" class="w-20 rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-1.5 text-sm text-white placeholder:text-white/30" />
          <button @click="addTrack(venue.id)" class="rounded-lg bg-amber-500 px-3 py-1.5 text-sm text-black">添加</button>
          <button @click="showAddTrack = null" class="rounded-lg border border-white/[.12] px-3 py-1.5 text-sm text-white/50">取消</button>
        </div>
        <button v-else @click="showAddTrack = venue.id" class="text-sm text-amber-400 hover:underline">+ 添加赛道</button>
      </div>
    </div>

    <div v-if="!venues.length" class="text-center py-12 text-white/25">
      暂无场地，点击上方按钮创建
    </div>
  </div>
</template>
