import { ref } from 'vue'

export const serverOffline = ref(false)
export const serverChecking = ref(false)

export function markServerOnline() {
  serverOffline.value = false
}

export function markServerOffline() {
  serverOffline.value = true
}
