import axios from 'axios'
import type { ApiError } from '@/types'
import { markServerOffline, markServerOnline } from './connection'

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

/**
 * O proxy do Vite responde 500 com text/plain quando o backend esta fora do ar.
 * Um 500 real da API responde JSON, entao a checagem nao esconde erros da aplicacao.
 */
export function isConnectionFailure(error: unknown): boolean {
  if (!axios.isAxiosError(error)) return false
  if (!error.response) {
    return error.code !== 'ECONNABORTED'
  }
  const contentType = String(error.response.headers?.['content-type'] ?? '')
  return error.response.status >= 500 && !contentType.includes('json')
}

http.interceptors.response.use(
  (response) => {
    markServerOnline()
    return response
  },
  (error) => {
    if (isConnectionFailure(error)) {
      markServerOffline()
    } else {
      markServerOnline()
    }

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
  if (axios.isAxiosError(error) && error.code === 'ECONNABORTED') {
    return 'Tempo de requisição esgotado. Tente novamente.'
  }
  if (isConnectionFailure(error)) {
    return 'Não foi possível conectar ao servidor. Verifique se o backend está rodando.'
  }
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
  }
  if (axios.isAxiosError(error) && error.response) {
    return `Resposta inesperada do servidor (HTTP ${error.response.status}).`
  }
  return 'Ocorreu um erro inesperado.'
}
