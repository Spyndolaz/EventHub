<script setup lang="ts">
import Icon from './Icon.vue'

withDefaults(
  defineProps<{
    label: string
    value: number | string
    hint?: string
    icon?: string
    tone?: 'primary' | 'success' | 'danger' | 'warning'
  }>(),
  { icon: 'chart' }
)
</script>

<template>
  <div class="card stat-card" :class="`tone-${tone ?? 'primary'}`">
    <span class="stat-icon">
      <Icon :name="icon" :size="19" />
    </span>
    <span class="label">{{ label }}</span>
    <div class="value">{{ value }}</div>
    <div v-if="hint" class="hint">{{ hint }}</div>
  </div>
</template>
