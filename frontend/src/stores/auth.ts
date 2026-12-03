import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { authApi } from '@/api'
import { getStoredToken, storeToken } from '@/api/http'

interface AuthUser {
  username: string
  roles: string[]
}

const USER_KEY = 'eventhub.user'

function readStoredUser(): AuthUser | null {
  const raw = localStorage.getItem(USER_KEY)
  if (!raw) return null
  try {
    return JSON.parse(raw) as AuthUser
  } catch {
    return null
  }
}

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(getStoredToken())
  const user = ref<AuthUser | null>(readStoredUser())
  const loading = ref(false)

  const isAuthenticated = computed(() => Boolean(token.value))
  const isAdmin = computed(() => user.value?.roles.includes('ADMIN') ?? false)
  const displayName = computed(() => user.value?.username ?? '')

  function persist(nextToken: string | null, nextUser: AuthUser | null) {
    token.value = nextToken
    user.value = nextUser
    storeToken(nextToken)
    if (nextUser) {
      localStorage.setItem(USER_KEY, JSON.stringify(nextUser))
    } else {
      localStorage.removeItem(USER_KEY)
    }
  }

  async function login(username: string, password: string) {
    loading.value = true
    try {
      const response = await authApi.login(username, password)
      persist(response.token, { username: response.username, roles: response.roles })
      return response
    } finally {
      loading.value = false
    }
  }

  function logout() {
    persist(null, null)
  }

  return {
    token,
    user,
    loading,
    isAuthenticated,
    isAdmin,
    displayName,
    login,
    logout
  }
})
