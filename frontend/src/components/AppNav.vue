<script setup lang="ts">
</script>

<template>
  <nav class="bg-white shadow-sm border-b border-gray-200">
    <div class="mx-auto max-w-7xl px-4">
      <div class="flex h-14 items-center gap-8">
        <router-link to="/" class="text-lg font-bold text-indigo-600 whitespace-nowrap">
          比赛管理系统
        </router-link>
        <div class="flex gap-6 text-sm">
          <router-link to="/venues" class="text-gray-600 hover:text-indigo-600 transition-colors">场地管理</router-link>
          <router-link to="/players" class="text-gray-600 hover:text-indigo-600 transition-colors">选手管理</router-link>
          <router-link to="/competitions" class="text-gray-600 hover:text-indigo-600 transition-colors">赛事管理</router-link>
        </div>
      </div>
    </div>
  </nav>
</template>
