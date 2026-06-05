<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { playerApi } from '../api'
import type { Player } from '../api'

const players = ref<Player[]>([])
const showAdd = ref(false)
const form = ref({ name: '', team: '', contact: '' })

onMounted(async () => {
  players.value = await playerApi.list()
})

async function addPlayer() {
  const p = await playerApi.create(form.value)
  players.value.push(p)
  form.value = { name: '', team: '', contact: '' }
  showAdd.value = false
}

async function removePlayer(id: string) {
  await playerApi.delete(id)
  players.value = players.value.filter(p => p.id !== id)
}
</script>

<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h1 class="text-2xl font-bold text-white">选手管理</h1>
      <button @click="showAdd = true" class="rounded-lg bg-amber-500 px-4 py-2 text-sm font-medium text-black hover:bg-amber-400 transition-colors">
        + 新建选手
      </button>
    </div>

    <!-- 新建表单 -->
    <div v-if="showAdd" class="mb-6 rounded-xl border border-white/[.06] bg-white/[.03] p-6">
      <div class="flex gap-4 flex-wrap">
        <input v-model="form.name" placeholder="姓名 *" class="rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-2 text-sm w-40 text-white placeholder:text-white/30" />
        <input v-model="form.team" placeholder="队伍（可选）" class="rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-2 text-sm w-40 text-white placeholder:text-white/30" />
        <input v-model="form.contact" placeholder="联系方式（可选）" class="rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-2 text-sm flex-1 text-white placeholder:text-white/30" />
        <button @click="addPlayer" class="rounded-lg bg-amber-500 px-4 py-2 text-sm text-black hover:bg-amber-400">创建</button>
        <button @click="showAdd = false" class="rounded-lg border border-white/[.12] px-4 py-2 text-sm text-white/50 hover:bg-white/[.04]">取消</button>
      </div>
    </div>

    <!-- 选手列表 -->
    <div class="rounded-xl border border-white/[.06] bg-white/[.03] overflow-hidden">
      <table class="w-full text-sm">
        <thead class="bg-white/[.02] border-b border-white/[.06]">
          <tr>
            <th class="text-left px-6 py-3 font-medium text-white/35">姓名</th>
            <th class="text-left px-6 py-3 font-medium text-white/35">队伍</th>
            <th class="text-left px-6 py-3 font-medium text-white/35">联系方式</th>
            <th class="text-right px-6 py-3 font-medium text-white/35">操作</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-white/[.04]">
          <tr v-for="player in players" :key="player.id" class="hover:bg-white/[.03] transition-colors">
            <td class="px-6 py-3 font-medium text-white">{{ player.name }}</td>
            <td class="px-6 py-3 text-white/40">{{ player.team || '-' }}</td>
            <td class="px-6 py-3 text-white/40">{{ player.contact || '-' }}</td>
            <td class="px-6 py-3 text-right">
              <button @click="removePlayer(player.id)" class="text-red-400 hover:text-red-300 text-xs hover:underline">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="!players.length" class="text-center py-12 text-white/25">
      暂无选手，点击上方按钮添加
    </div>
  </div>
</template>
