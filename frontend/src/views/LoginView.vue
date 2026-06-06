<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()

const tab = ref<'login' | 'activate'>('login')
const credential = ref('')
const displayName = ref('')
const loading = ref(false)
const error = ref('')

async function doLogin() {
  if (!credential.value.trim()) return
  loading.value = true
  error.value = ''
  try {
    await auth.login(credential.value.trim())
    const redirect = (route.query.redirect as string) || '/competitions'
    router.push(redirect)
  } catch (e: any) {
    error.value = e?.response?.data?.detail || '登录失败，请检查凭证'
  } finally {
    loading.value = false
  }
}

async function doActivate() {
  if (!credential.value.trim() || !displayName.value.trim()) return
  loading.value = true
  error.value = ''
  try {
    await auth.activate(credential.value.trim(), displayName.value.trim())
    router.push('/competitions')
  } catch (e: any) {
    error.value = e?.response?.data?.detail || '激活失败，请检查凭证'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="max-w-md mx-auto mt-12">
    <h1 class="text-2xl font-bold text-white mb-6 text-center">凭证登录</h1>

    <!-- Tab 切换 -->
    <div class="flex mb-6 rounded-lg border border-white/[.06] bg-white/[.03] p-1">
      <button @click="tab = 'login'"
              :class="tab === 'login' ? 'bg-amber-500/20 text-amber-400' : 'text-white/40 hover:text-white/60'"
              class="flex-1 rounded-md px-4 py-2 text-sm font-medium transition-all">
        登录
      </button>
      <button @click="tab = 'activate'"
              :class="tab === 'activate' ? 'bg-amber-500/20 text-amber-400' : 'text-white/40 hover:text-white/60'"
              class="flex-1 rounded-md px-4 py-2 text-sm font-medium transition-all">
        激活新账号
      </button>
    </div>

    <div class="rounded-xl border border-white/[.06] bg-white/[.03] p-6">
      <p class="text-xs text-white/30 mb-4">
        {{ tab === 'login' ? '输入您的凭证直接登录。' : '首次使用？输入凭证并设置您的昵称来激活账号。' }}
      </p>

      <div class="space-y-3">
        <input v-model="credential" placeholder="输入凭证"
               class="w-full rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-2 text-sm text-white placeholder:text-white/30 font-mono" />

        <input v-if="tab === 'activate'" v-model="displayName" placeholder="设置昵称"
               class="w-full rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-2 text-sm text-white placeholder:text-white/30" />

        <div v-if="error" class="text-xs text-red-400">{{ error }}</div>

        <button v-if="tab === 'login'" @click="doLogin"
                :disabled="!credential.trim() || loading"
                class="w-full rounded-lg bg-amber-500 px-4 py-2.5 text-sm font-medium text-black hover:bg-amber-400 disabled:opacity-50 transition-colors">
          {{ loading ? '登录中...' : '登录' }}
        </button>

        <button v-else @click="doActivate"
                :disabled="!credential.trim() || !displayName.trim() || loading"
                class="w-full rounded-lg bg-amber-500 px-4 py-2.5 text-sm font-medium text-black hover:bg-amber-400 disabled:opacity-50 transition-colors">
          {{ loading ? '激活中...' : '激活账号' }}
        </button>
      </div>

      <p class="text-xs text-white/20 mt-4 text-center">
        没有凭证？<router-link to="/apply" class="text-amber-400/60 hover:text-amber-400">申请权限</router-link>
      </p>
    </div>
  </div>
</template>
