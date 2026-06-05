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
      <h1 class="text-2xl font-bold text-gray-900">选手管理</h1>
      <button @click="showAdd = true" class="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700">
        + 新建选手
      </button>
    </div>

    <!-- 新建表单 -->
    <div v-if="showAdd" class="mb-6 rounded-lg bg-white p-6 shadow-sm border border-gray-200">
      <div class="flex gap-4 flex-wrap">
        <input v-model="form.name" placeholder="姓名 *" class="rounded border border-gray-300 px-3 py-2 text-sm w-40" />
        <input v-model="form.team" placeholder="队伍（可选）" class="rounded border border-gray-300 px-3 py-2 text-sm w-40" />
        <input v-model="form.contact" placeholder="联系方式（可选）" class="rounded border border-gray-300 px-3 py-2 text-sm flex-1" />
        <button @click="addPlayer" class="rounded bg-indigo-600 px-4 py-2 text-sm text-white hover:bg-indigo-700">创建</button>
        <button @click="showAdd = false" class="rounded border px-4 py-2 text-sm text-gray-600 hover:bg-gray-50">取消</button>
      </div>
    </div>

    <!-- 选手列表 -->
    <div class="rounded-lg bg-white shadow-sm border border-gray-200 overflow-hidden">
      <table class="w-full text-sm">
        <thead class="bg-gray-50 border-b border-gray-200">
          <tr>
            <th class="text-left px-6 py-3 font-medium text-gray-500">姓名</th>
            <th class="text-left px-6 py-3 font-medium text-gray-500">队伍</th>
            <th class="text-left px-6 py-3 font-medium text-gray-500">联系方式</th>
            <th class="text-right px-6 py-3 font-medium text-gray-500">操作</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-gray-100">
          <tr v-for="player in players" :key="player.id" class="hover:bg-gray-50">
            <td class="px-6 py-3 font-medium text-gray-900">{{ player.name }}</td>
            <td class="px-6 py-3 text-gray-600">{{ player.team || '-' }}</td>
            <td class="px-6 py-3 text-gray-600">{{ player.contact || '-' }}</td>
            <td class="px-6 py-3 text-right">
              <button @click="removePlayer(player.id)" class="text-red-500 hover:underline text-xs">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="!players.length" class="text-center py-12 text-gray-400">
      暂无选手，点击上方按钮添加
    </div>
  </div>
</template>
