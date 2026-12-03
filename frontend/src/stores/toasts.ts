import { defineStore } from 'pinia'
import { ref } from 'vue'

export type ToastType = 'success' | 'error' | 'info'

export interface Toast {
  id: number
  type: ToastType
  message: string
}

let nextId = 1

export const useToastStore = defineStore('toasts', () => {
  const items = ref<Toast[]>([])

  function push(message: string, type: ToastType = 'success') {
    const id = nextId++
    items.value.push({ id, type, message })
    window.setTimeout(() => remove(id), 4500)
  }

  function remove(id: number) {
    items.value = items.value.filter((toast) => toast.id !== id)
  }

  return { items, push, remove }
})
