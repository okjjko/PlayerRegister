import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '../api'
import type { UserResponse } from '../api'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<UserResponse | null>(null)
  const credential = ref<string | null>(localStorage.getItem('credential'))

  const isAuthenticated = computed(() => !!user.value)
  const isAdmin = computed(() => user.value?.role === 'ADMIN')
  const isOrganizer = computed(() => user.value?.role === 'ORGANIZER')

  async function login(cred: string) {
    const res = await authApi.login(cred)
    user.value = res
    credential.value = cred
    localStorage.setItem('credential', cred)
  }

  async function activate(cred: string, displayName: string) {
    const res = await authApi.activate(cred, displayName)
    user.value = res
    credential.value = cred
    localStorage.setItem('credential', cred)
  }

  async function restore() {
    if (credential.value) {
      try {
        const res = await authApi.login(credential.value)
        user.value = res
      } catch {
        // 凭证无效，清除
        logout()
      }
    }
  }

  function logout() {
    user.value = null
    credential.value = null
    localStorage.removeItem('credential')
  }

  function hasRole(role: string): boolean {
    if (!user.value) return false
    if (user.value.role === 'ADMIN') return true
    return user.value.role === role
  }

  return { user, credential, isAuthenticated, isAdmin, isOrganizer, login, activate, restore, logout, hasRole }
})
