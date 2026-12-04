<script setup lang="ts">
import Icon from './Icon.vue'

withDefaults(
  defineProps<{
    icon?: string
    title: string
    description?: string
    actionLabel?: string
  }>(),
  { icon: 'ticket' }
)

const emit = defineEmits<{
  action: []
}>()
</script>

<template>
  <div class="empty">
    <span class="empty-icon">
      <Icon :name="icon" :size="24" />
    </span>
    <strong>{{ title }}</strong>
    <p v-if="description" class="muted">{{ description }}</p>
    <button v-if="actionLabel" class="btn btn-secondary btn-sm" type="button" @click="emit('action')">
      {{ actionLabel }}
    </button>
  </div>
</template>
