<script setup lang="ts">
import { useToastStore } from '@/stores/toasts'

const toasts = useToastStore()
</script>

<template>
  <div class="toasts">
    <div v-for="toast in toasts.items" :key="toast.id" class="toast" :class="toast.type">
      <span>{{ toast.message }}</span>
      <button class="btn btn-ghost btn-icon btn-sm" style="color: #fff" @click="toasts.remove(toast.id)">
        &#10005;
      </button>
    </div>
  </div>
</template>
