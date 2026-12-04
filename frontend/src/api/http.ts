import axios from 'axios'
import type { ApiError } from '@/types'

const TOKEN_KEY = 'eventhub.token'

export function getStoredToken(): string | null {
  return localStorage.getItem(TOKEN_KEY)
}

export function storeToken(token: string | null) {
  if (token) {
    localStorage.setItem(TOKEN_KEY, token)
  } else {
    localStorage.removeItem(TOKEN_KEY)
  }
}

export const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? '/api/v1',
  timeout: 15000
})

http.interceptors.request.use((config) => {
  const token = getStoredToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      storeToken(null)
      const loginPath = `${import.meta.env.BASE_URL}login`
      if (!window.location.pathname.startsWith(loginPath)) {
        window.location.assign(loginPath)
      }
    }
    return Promise.reject(error)
  }
)

export function apiErrorMessage(error: unknown): string {
  if (axios.isAxiosError<ApiError>(error)) {
    const data = error.response?.data
    if (data?.fieldErrors && Object.keys(data.fieldErrors).length > 0) {
      return Object.entries(data.fieldErrors)
        .map(([field, message]) => `${field}: ${message}`)
        .join(' | ')
    }
    if (data?.message) {
      return data.message
    }
    if (error.code === 'ECONNABORTED') {
      return 'Tempo de requisicao esgotado. Tente novamente.'
    }
    if (!error.response) {
      return 'Nao foi possivel conectar ao servidor.'
    }
  }
  return 'Ocorreu um erro inesperado.'
}
