<script setup lang="ts">
defineProps<{
  label: string
  value: number | string
  hint?: string
  icon?: string
  tone?: 'primary' | 'success' | 'danger' | 'warning'
}>()
</script>

<template>
  <div class="card stat-card">
    <span class="stat-icon" :class="tone ?? 'primary'">{{ icon ?? '📊' }}</span>
    <span class="label">{{ label }}</span>
    <div class="value">{{ value }}</div>
    <div v-if="hint" class="hint">{{ hint }}</div>
  </div>
</template>
