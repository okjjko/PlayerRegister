<script setup lang="ts">
import { ref } from 'vue'
import { applicationApi } from '../api'
import type { ApplicationResponse } from '../api'

const reason = ref('')
const contact = ref('')
const submitting = ref(false)
const submitted = ref<ApplicationResponse | null>(null)
const lookupId = ref('')
const lookupResult = ref<ApplicationResponse | null>(null)
const lookupError = ref('')
const looking = ref(false)

async function submit() {
  if (!reason.value.trim()) return
  submitting.value = true
  try {
    submitted.value = await applicationApi.submit({
      reason: reason.value.trim(),
      contact: contact.value.trim() || undefined,
    })
    reason.value = ''
    contact.value = ''
  } catch (e: any) {
    alert(e?.response?.data?.detail || '提交失败')
  } finally {
    submitting.value = false
  }
}

async function lookup() {
  if (!lookupId.value.trim()) return
  looking.value = true
  lookupError.value = ''
  lookupResult.value = null
  try {
    lookupResult.value = await applicationApi.get(lookupId.value.trim())
  } catch {
    lookupError.value = '未找到该申请'
  } finally {
    looking.value = false
  }
}

const statusLabel: Record<string, string> = {
  PENDING: '待审批',
  APPROVED: '已批准',
  REJECTED: '已拒绝',
}
const statusClass: Record<string, string> = {
  PENDING: 'text-amber-400',
  APPROVED: 'text-emerald-400',
  REJECTED: 'text-red-400',
}
</script>

<template>
  <div class="max-w-xl mx-auto">
    <h1 class="text-2xl font-bold text-white mb-6">权限申请</h1>

    <!-- 提交申请 -->
    <div class="rounded-xl border border-white/[.06] bg-white/[.03] p-6 mb-6">
      <h3 class="font-medium text-white mb-4">提交申请</h3>
      <p class="text-xs text-white/30 mb-4">填写申请理由，管理员审批通过后您将获得组织者凭证，可以创建和管理赛事。</p>
      <div class="space-y-3">
        <textarea v-model="reason" rows="3" placeholder="申请理由（必填）"
                  class="w-full rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-2 text-sm text-white placeholder:text-white/30 resize-none" />
        <input v-model="contact" placeholder="联系方式（可选）"
               class="w-full rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-2 text-sm text-white placeholder:text-white/30" />
        <button @click="submit" :disabled="!reason.trim() || submitting"
                class="rounded-lg bg-amber-500 px-4 py-2 text-sm font-medium text-black hover:bg-amber-400 disabled:opacity-50 transition-colors">
          {{ submitting ? '提交中...' : '提交申请' }}
        </button>
      </div>

      <!-- 提交成功 -->
      <div v-if="submitted" class="mt-4 rounded-lg border border-emerald-500/20 bg-emerald-500/5 p-4">
        <p class="text-sm text-emerald-400 mb-2">申请已提交！</p>
        <p class="text-xs text-white/50">请保存您的申请 ID：</p>
        <p class="mt-1 rounded bg-white/[.06] px-3 py-2 font-mono text-sm text-amber-400 select-all">{{ submitted.id }}</p>
        <p class="text-xs text-white/30 mt-2">稍后可在下方通过此 ID 查询审批状态和获取凭证。</p>
      </div>
    </div>

    <!-- 查询申请状态 -->
    <div class="rounded-xl border border-white/[.06] bg-white/[.03] p-6">
      <h3 class="font-medium text-white mb-4">查询申请状态</h3>
      <div class="flex gap-2 mb-4">
        <input v-model="lookupId" placeholder="输入申请 ID"
               class="flex-1 rounded-lg border border-white/[.12] bg-white/[.04] px-3 py-2 text-sm text-white placeholder:text-white/30 font-mono" />
        <button @click="lookup" :disabled="!lookupId.trim() || looking"
                class="rounded-lg bg-white/[.08] px-4 py-2 text-sm text-white/70 hover:bg-white/[.12] disabled:opacity-50 transition-colors">
          {{ looking ? '查询中...' : '查询' }}
        </button>
      </div>

      <div v-if="lookupError" class="text-xs text-red-400">{{ lookupError }}</div>

      <div v-if="lookupResult" class="space-y-3">
        <div class="flex gap-4 text-sm">
          <span class="text-white/40">状态:</span>
          <span :class="statusClass[lookupResult.status]" class="font-medium">
            {{ statusLabel[lookupResult.status] }}
          </span>
        </div>

        <!-- 凭证展示 -->
        <div v-if="lookupResult.status === 'APPROVED' && lookupResult.credential" class="rounded-lg border border-amber-500/20 bg-amber-500/5 p-4">
          <p class="text-xs text-amber-400 mb-2">您的凭证（请妥善保存）：</p>
          <p class="rounded bg-white/[.06] px-3 py-2 font-mono text-sm text-amber-400 select-all break-all">
            {{ lookupResult.credential }}
          </p>
          <p class="text-xs text-white/30 mt-2">
            前往 <router-link to="/login" class="text-amber-400 hover:underline">凭证登录</router-link> 页面输入凭证并设置昵称以激活账号。
          </p>
        </div>

        <div v-if="lookupResult.reviewNote" class="text-xs text-white/40">
          审批备注: {{ lookupResult.reviewNote }}
        </div>
      </div>
    </div>
  </div>
</template>
