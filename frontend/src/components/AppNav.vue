<script setup lang="ts">
</script>

<template>
  <nav class="sticky top-0 z-50 border-b border-white/[.06] bg-[#0c0c0f]/80 backdrop-blur-xl">
    <div class="mx-auto max-w-7xl px-4">
      <div class="flex h-14 items-center gap-8">
        <router-link to="/" class="flex items-center gap-2.5 whitespace-nowrap group">
          <div class="w-2 h-2 rotate-45 bg-amber-500 group-hover:rotate-[225deg] transition-transform duration-500" />
          <span class="text-base font-bold text-white tracking-tight">比赛管理系统</span>
        </router-link>
        <div class="flex gap-1 text-sm">
          <router-link
            v-for="link in [
              { to: '/venues', label: '场地管理' },
              { to: '/players', label: '选手管理' },
              { to: '/competitions', label: '赛事管理' },
            ]"
            :key="link.to"
            :to="link.to"
            class="px-3 py-1.5 rounded-lg text-white/40 hover:text-white hover:bg-white/[.06] transition-all duration-200"
            active-class="!text-amber-400 !bg-amber-400/10"
          >
            {{ link.label }}
          </router-link>
        </div>
      </div>
    </div>
  </nav>
</template>
