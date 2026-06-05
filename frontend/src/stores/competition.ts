import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Competition } from '../api'
import { competitionApi } from '../api'

export const useCompetitionStore = defineStore('competition', () => {
  const competitions = ref<Competition[]>([])
  const current = ref<Competition | null>(null)
  const loading = ref(false)

  async function fetchList() {
    loading.value = true
    try {
      competitions.value = await competitionApi.list()
    } finally {
      loading.value = false
    }
  }

  async function fetchOne(id: string) {
    loading.value = true
    try {
      current.value = await competitionApi.get(id)
    } finally {
      loading.value = false
    }
  }

  async function create(name: string) {
    const comp = await competitionApi.create({ name })
    competitions.value.push(comp)
    return comp
  }

  return { competitions, current, loading, fetchList, fetchOne, create }
})
