<script setup lang="ts">
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'

const auth = useAuthStore()
const router = useRouter()

function logout() {
  auth.logout()
  router.push('/')
}
</script>

<template>
  <nav class="sticky top-0 z-50 border-b border-white/[.06] bg-[#0c0c0f]/80 backdrop-blur-xl">
    <div class="mx-auto max-w-7xl px-4">
      <div class="flex h-14 items-center gap-8">
        <router-link to="/" class="flex items-center gap-2.5 whitespace-nowrap group">
          <div class="w-2 h-2 rotate-45 bg-amber-500 group-hover:rotate-[225deg] transition-transform duration-500" />
          <span class="text-base font-bold text-white tracking-tight">比赛管理系统</span>
        </router-link>

        <!-- 公开导航 -->
        <div class="flex gap-1 text-sm">
          <router-link
            v-for="link in [
              { to: '/showcase', label: '赛事展示' },
              { to: '/apply', label: '权限申请' },
            ]"
            :key="link.to"
            :to="link.to"
            class="px-3 py-1.5 rounded-lg text-white/40 hover:text-white hover:bg-white/[.06] transition-all duration-200"
            active-class="!text-amber-400 !bg-amber-400/10"
          >
            {{ link.label }}
          </router-link>
        </div>

        <!-- 已登录导航 -->
        <div v-if="auth.isAuthenticated" class="flex gap-1 text-sm">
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
          <router-link
            v-if="auth.isAdmin"
            to="/admin/applications"
            class="px-3 py-1.5 rounded-lg text-emerald-400/60 hover:text-emerald-400 hover:bg-emerald-400/10 transition-all duration-200"
            active-class="!text-emerald-400 !bg-emerald-400/10"
          >
            审批管理
          </router-link>
        </div>

        <!-- 右侧用户状态 -->
        <div class="ml-auto flex items-center gap-3 text-sm">
          <template v-if="auth.isAuthenticated">
            <span class="text-white/40">
              <span :class="auth.isAdmin ? 'text-emerald-400' : 'text-amber-400'" class="font-medium">
                {{ auth.user?.displayName || '未命名' }}
              </span>
              <span class="ml-1 text-xs text-white/20">
                {{ auth.isAdmin ? '管理员' : '组织者' }}
              </span>
            </span>
            <button @click="logout" class="rounded-lg border border-white/[.08] px-3 py-1 text-xs text-white/30 hover:text-white/60 hover:bg-white/[.04] transition-all">
              退出
            </button>
          </template>
          <router-link v-else to="/login" class="rounded-lg bg-amber-500/10 px-4 py-1.5 text-xs font-medium text-amber-400 hover:bg-amber-500/20 transition-all">
            凭证登录
          </router-link>
        </div>
      </div>
    </div>
  </nav>
</template>
