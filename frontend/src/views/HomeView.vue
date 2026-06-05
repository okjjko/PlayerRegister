<script setup lang="ts">
import { ref, onMounted } from 'vue'

const loaded = ref(false)
onMounted(() => { setTimeout(() => { loaded.value = true }, 50) })

const features = [
  {
    to: '/venues',
    label: '场地管理',
    desc: '创建场馆、配置赛道、管理容量与状态',
    icon: '🏟',
    accent: 'from-amber-500 to-orange-600',
    ring: 'ring-amber-500/20',
  },
  {
    to: '/players',
    label: '选手管理',
    desc: '注册选手、分配队伍、查看报名状态',
    icon: ' athlete',
    accent: 'from-cyan-500 to-blue-600',
    ring: 'ring-cyan-500/20',
  },
  {
    to: '/competitions',
    label: '赛事管理',
    desc: '配置赛制、开启报名、实时跟踪比赛进度',
    icon: '🏆',
    accent: 'from-violet-500 to-purple-600',
    ring: 'ring-violet-500/20',
  },
]
</script>

<template>
  <div class="relative isolate overflow-hidden">
    <!-- ======== AMBIENT BACKGROUND ======== -->
    <div class="pointer-events-none absolute inset-0 -z-10">
      <!-- radial glow top -->
      <div class="absolute -top-40 left-1/2 -translate-x-1/2 h-[600px] w-[900px] rounded-full bg-amber-500/8 blur-3xl" />
      <!-- subtle grid -->
      <div class="absolute inset-0 bg-[linear-gradient(rgba(255,255,255,.02)_1px,transparent_1px),linear-gradient(90deg,rgba(255,255,255,.02)_1px,transparent_1px)] bg-[size:60px_60px]" />
      <!-- diagonal accent line -->
      <div class="absolute -right-20 top-0 h-full w-px bg-gradient-to-b from-transparent via-amber-500/20 to-transparent rotate-12 origin-top" />
      <div class="absolute -left-20 top-0 h-full w-px bg-gradient-to-b from-transparent via-cyan-500/10 to-transparent -rotate-12 origin-top" />
    </div>

    <!-- ======== HERO ======== -->
    <section class="relative flex flex-col items-center justify-center pt-24 pb-16 px-6">
      <!-- bracket decoration -->
      <div
        class="mb-10 transition-all duration-1000"
        :class="loaded ? 'opacity-100 scale-100' : 'opacity-0 scale-90'"
      >
        <div class="flex items-end gap-3">
          <!-- left semi -->
          <div class="flex flex-col items-end gap-1">
            <div class="w-8 h-[2px] bg-amber-500/50 rounded-full" />
            <div class="flex gap-1">
              <div class="w-4 h-[2px] bg-white/10 rounded-full" />
              <div class="w-4 h-[2px] bg-white/10 rounded-full" />
            </div>
            <div class="flex gap-1">
              <div class="w-2 h-[2px] bg-white/5 rounded-full" />
              <div class="w-2 h-[2px] bg-white/5 rounded-full" />
              <div class="w-2 h-[2px] bg-white/5 rounded-full" />
              <div class="w-2 h-[2px] bg-white/5 rounded-full" />
            </div>
          </div>
          <!-- center diamond -->
          <div class="w-3 h-3 rotate-45 bg-amber-500 shadow-[0_0_20px_rgba(245,158,11,.4)]" />
          <!-- right semi (mirrored) -->
          <div class="flex flex-col items-start gap-1">
            <div class="w-8 h-[2px] bg-amber-500/50 rounded-full" />
            <div class="flex gap-1">
              <div class="w-4 h-[2px] bg-white/10 rounded-full" />
              <div class="w-4 h-[2px] bg-white/10 rounded-full" />
            </div>
            <div class="flex gap-1">
              <div class="w-2 h-[2px] bg-white/5 rounded-full" />
              <div class="w-2 h-[2px] bg-white/5 rounded-full" />
              <div class="w-2 h-[2px] bg-white/5 rounded-full" />
              <div class="w-2 h-[2px] bg-white/5 rounded-full" />
            </div>
          </div>
        </div>
      </div>

      <!-- title -->
      <h1
        class="text-center font-extrabold tracking-tight text-white transition-all duration-700 delay-200"
        :class="loaded ? 'opacity-100 translate-y-0' : 'opacity-0 translate-y-6'"
      >
        <span class="block text-5xl md:text-7xl bg-gradient-to-br from-white via-white to-white/60 bg-clip-text text-transparent">
          比赛信息管理
        </span>
        <span class="block text-5xl md:text-7xl mt-1 bg-gradient-to-r from-amber-400 via-orange-400 to-amber-500 bg-clip-text text-transparent">
          系统
        </span>
      </h1>

      <!-- subtitle -->
      <p
        class="mt-6 text-lg md:text-xl text-white/40 text-center max-w-xl leading-relaxed transition-all duration-700 delay-500"
        :class="loaded ? 'opacity-100 translate-y-0' : 'opacity-0 translate-y-4'"
      >
        场地 · 赛道 · 选手 · 赛制<br />
        <span class="text-white/25">全流程自定义，从报名到冠军</span>
      </p>

      <!-- CTA -->
      <div
        class="mt-10 flex flex-wrap justify-center gap-4 transition-all duration-700 delay-700"
        :class="loaded ? 'opacity-100 translate-y-0' : 'opacity-0 translate-y-4'"
      >
        <router-link
          to="/competitions"
          class="group relative inline-flex items-center gap-2 rounded-full bg-amber-500 px-8 py-3.5 text-sm font-semibold text-black shadow-[0_0_30px_rgba(245,158,11,.25)] hover:shadow-[0_0_50px_rgba(245,158,11,.4)] transition-shadow duration-300"
        >
          开始使用
          <svg class="w-4 h-4 transition-transform group-hover:translate-x-1" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2.5">
            <path stroke-linecap="round" stroke-linejoin="round" d="M13 7l5 5m0 0l-5 5m5-5H6" />
          </svg>
        </router-link>
        <router-link
          to="/venues"
          class="inline-flex items-center gap-2 rounded-full border border-white/15 px-8 py-3.5 text-sm font-medium text-white/70 hover:bg-white/5 hover:text-white transition-colors duration-200"
        >
          管理场地
        </router-link>
      </div>
    </section>

    <!-- ======== FEATURE CARDS ======== -->
    <section class="relative max-w-5xl mx-auto px-6 pb-24">
      <div class="grid gap-5 md:grid-cols-3">
        <router-link
          v-for="(f, i) in features"
          :key="f.to"
          :to="f.to"
          class="group relative rounded-2xl border border-white/[.06] bg-white/[.03] p-7 backdrop-blur-sm hover:border-white/[.12] hover:bg-white/[.05] transition-all duration-300 ring-1"
          :class="[f.ring, loaded ? 'opacity-100 translate-y-0' : 'opacity-0 translate-y-8']"
          :style="{ transitionDelay: `${900 + i * 150}ms` }"
        >
          <!-- top gradient line -->
          <div class="absolute inset-x-0 top-0 h-px rounded-t-2xl bg-gradient-to-r opacity-60 group-hover:opacity-100 transition-opacity" :class="f.accent" />

          <!-- icon -->
          <div class="mb-5 flex h-12 w-12 items-center justify-center rounded-xl text-2xl ring-1 ring-white/[.06] bg-white/[.04]">
            {{ f.icon }}
          </div>

          <!-- text -->
          <h3 class="text-lg font-semibold text-white mb-2 group-hover:text-amber-400 transition-colors duration-200">
            {{ f.label }}
          </h3>
          <p class="text-sm leading-relaxed text-white/35 group-hover:text-white/50 transition-colors duration-200">
            {{ f.desc }}
          </p>

          <!-- arrow -->
          <div class="mt-5 flex items-center gap-1.5 text-xs font-medium text-white/25 group-hover:text-amber-400/80 transition-colors duration-200">
            进入
            <svg class="w-3.5 h-3.5 transition-transform group-hover:translate-x-0.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2.5">
              <path stroke-linecap="round" stroke-linejoin="round" d="M13 7l5 5m0 0l-5 5m5-5H6" />
            </svg>
          </div>
        </router-link>
      </div>
    </section>

    <!-- ======== STATS BAR ======== -->
    <section
      class="relative max-w-5xl mx-auto px-6 pb-20 transition-all duration-700"
      :class="loaded ? 'opacity-100' : 'opacity-0'"
      :style="{ transitionDelay: '1400ms' }"
    >
      <div class="flex flex-wrap justify-center gap-x-12 gap-y-4 rounded-2xl border border-white/[.06] bg-white/[.02] px-8 py-6">
        <div class="text-center">
          <div class="text-2xl font-bold text-amber-400">4</div>
          <div class="text-xs text-white/30 mt-1">赛制类型</div>
        </div>
        <div class="text-center">
          <div class="text-2xl font-bold text-cyan-400">3</div>
          <div class="text-xs text-white/30 mt-1">晋级规则</div>
        </div>
        <div class="text-center">
          <div class="text-2xl font-bold text-violet-400">4</div>
          <div class="text-xs text-white/30 mt-1">分组策略</div>
        </div>
        <div class="text-center">
          <div class="text-2xl font-bold text-emerald-400">∞</div>
          <div class="text-xs text-white/30 mt-1">赛事组合</div>
        </div>
      </div>
    </section>
  </div>
</template>
