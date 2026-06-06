<script setup lang="ts">
import AppNav from './components/AppNav.vue'
import { useAuthStore } from './stores/auth'
import { onMounted } from 'vue'

const auth = useAuthStore()
onMounted(() => {
  auth.restore()
})
</script>

<template>
  <div class="min-h-screen bg-[#0c0c0f] text-white antialiased">
    <AppNav />
    <main class="mx-auto max-w-7xl px-4 py-6">
      <router-view />
    </main>
  </div>
</template>
