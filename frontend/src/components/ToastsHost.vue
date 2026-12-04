<script setup lang="ts">
import { useToastStore } from '@/stores/toasts'
import Icon from './Icon.vue'

const toasts = useToastStore()
</script>

<template>
  <div class="toasts">
    <div v-for="toast in toasts.items" :key="toast.id" class="toast" :class="toast.type">
      <span class="toast-mark">
        <Icon :name="toast.type === 'error' ? 'alert' : toast.type === 'info' ? 'spark' : 'check'" :size="16" />
      </span>
      <span class="toast-text">{{ toast.message }}</span>
      <button class="toast-close" type="button" aria-label="Fechar aviso" @click="toasts.remove(toast.id)">
        <Icon name="close" :size="14" />
      </button>
    </div>
  </div>
</template>
