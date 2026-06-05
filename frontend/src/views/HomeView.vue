<script setup lang="ts">
</script>

<template>
  <div class="text-center py-20">
    <h1 class="text-4xl font-bold text-gray-900 mb-4">比赛信息管理系统</h1>
    <p class="text-lg text-gray-500 mb-8">场地 · 赛道 · 选手 · 赛制，全面自定义</p>
    <div class="flex justify-center gap-4">
      <router-link to="/venues" class="rounded-lg bg-indigo-600 px-6 py-3 text-sm font-medium text-white hover:bg-indigo-700 transition-colors">
        场地管理
      </router-link>
      <router-link to="/competitions" class="rounded-lg border border-indigo-600 px-6 py-3 text-sm font-medium text-indigo-600 hover:bg-indigo-50 transition-colors">
        赛事管理
      </router-link>
    </div>
  </div>
</template>
