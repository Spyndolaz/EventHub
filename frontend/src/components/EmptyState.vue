<script setup lang="ts">
defineProps<{
  icon?: string
  title: string
  description?: string
}>()
</script>

<template>
  <div class="empty">
    <span class="emoji">{{ icon ?? '📭' }}</span>
    <strong>{{ title }}</strong>
    <p v-if="description" class="muted">{{ description }}</p>
  </div>
</template>
