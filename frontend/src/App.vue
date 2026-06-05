<script setup lang="ts">
import AppNav from './components/AppNav.vue'
</script>

<template>
  <div class="min-h-screen bg-gray-50">
    <AppNav />
    <main class="mx-auto max-w-7xl px-4 py-6">
      <router-view />
    </main>
  </div>
</template>
