<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { applicationApi } from '../api'
import type { ApplicationResponse } from '../api'
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'

const auth = useAuthStore()
const router = useRouter()
const applications = ref<ApplicationResponse[]>([])
const loading = ref(true)
const reviewingId = ref<string | null>(null)
const reviewNote = ref('')
const processing = ref(false)

onMounted(async () => {
  // 管理员验证
  await auth.restore()
  if (!auth.isAdmin) {
    router.push('/')
    return
  }
  await loadApplications()
})

async function loadApplications() {
  loading.value = true
  try {
    applications.value = await applicationApi.list()
  } finally {
    loading.value = false
  }
}

async function review(id: string, approved: boolean) {
  processing.value = true
  try {
    await applicationApi.review(id, {
      approved,
      reviewNote: reviewNote.value.trim() || undefined,
    })
    reviewingId.value = null
    reviewNote.value = ''
    await loadApplications()
  } catch (e: any) {
    alert(e?.response?.data?.detail || '操作失败')
  } finally {
    processing.value = false
  }
}

const statusLabel: Record<string, string> = { PENDING: '待审批', APPROVED: '已批准', REJECTED: '已拒绝' }
const statusClass: Record<string, string> = {
  PENDING: 'bg-amber-500/10 text-amber-400',
  APPROVED: 'bg-emerald-500/10 text-emerald-400',
  REJECTED: 'bg-red-500/10 text-red-400',
}
</script>

<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h1 class="text-2xl font-bold text-white">审批管理</h1>
      <button @click="loadApplications" class="text-xs text-amber-400 hover:underline">刷新</button>
    </div>

    <div v-if="loading" class="text-center py-12 text-white/25">加载中...</div>

    <div v-else-if="!applications.length" class="text-center py-12 text-white/25">暂无申请</div>

    <div v-else class="space-y-4">
      <div v-for="app in applications" :key="app.id"
           class="rounded-xl border border-white/[.06] bg-white/[.03] p-5">
        <div class="flex items-center justify-between mb-3">
          <span class="rounded-full px-2.5 py-0.5 text-xs font-medium"
                :class="statusClass[app.status]">
            {{ statusLabel[app.status] }}
          </span>
          <span class="text-xs text-white/20">{{ new Date(app.createdAt).toLocaleString() }}</span>
        </div>

        <div class="space-y-2 text-sm">
          <div>
            <span class="text-white/30">申请理由：</span>
            <span class="text-white/70">{{ app.reason }}</span>
          </div>
          <div v-if="app.contact">
            <span class="text-white/30">联系方式：</span>
            <span class="text-white/70">{{ app.contact }}</span>
          </div>
          <div v-if="app.credential && app.status === 'APPROVED'" class="mt-2">
            <span class="text-white/30">凭证：</span>
            <span class="font-mono text-xs text-amber-400 select-all break-all">{{ app.credential }}</span>
          </div>
          <div v-if="app.reviewNote">
            <span class="text-white/30">审批备注：</span>
            <span class="text-white/50">{{ app.reviewNote }}</span>
          </div>
        </div>

        <!-- 审批操作 -->
        <div v-if="app.status === 'PENDING'" class="mt-4">
          <div v-if="reviewingId === app.id" class="space-y-3">
            <textarea v-model="reviewNote" rows="2" placeholder="审批备注（可选）"
                      class="w-full rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-2 text-sm text-white placeholder:text-white/30 resize-none" />
            <div class="flex gap-2">
              <button @click="review(app.id, true)" :disabled="processing"
                      class="rounded-lg bg-emerald-500/20 px-4 py-1.5 text-xs font-medium text-emerald-400 hover:bg-emerald-500/30 disabled:opacity-50">
                {{ processing ? '处理中...' : '批准' }}
              </button>
              <button @click="review(app.id, false)" :disabled="processing"
                      class="rounded-lg bg-red-500/20 px-4 py-1.5 text-xs font-medium text-red-400 hover:bg-red-500/30 disabled:opacity-50">
                {{ processing ? '处理中...' : '拒绝' }}
              </button>
              <button @click="reviewingId = null"
                      class="rounded-lg border border-white/[.12] px-3 py-1.5 text-xs text-white/50">
                取消
              </button>
            </div>
          </div>
          <button v-else @click="reviewingId = app.id"
                  class="text-xs text-amber-400 hover:underline">
            审批
          </button>
        </div>
      </div>
    </div>
  </div>
</template>
