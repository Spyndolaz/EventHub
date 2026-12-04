<script setup lang="ts">
import Icon from './Icon.vue'

defineProps<{
  title: string
  size?: 'sm' | 'md'
  eyebrow?: string
}>()

const emit = defineEmits<{
  close: []
}>()
</script>

<template>
  <div class="modal-backdrop" @click.self="emit('close')">
    <div class="modal" :class="size ?? 'md'">
      <div class="modal-header">
        <div>
          <span v-if="eyebrow" class="kicker">{{ eyebrow }}</span>
          <h3>{{ title }}</h3>
        </div>
        <button class="btn btn-ghost btn-icon" type="button" aria-label="Fechar" @click="emit('close')">
          <Icon name="close" :size="18" />
        </button>
      </div>
      <div class="modal-body">
        <slot />
      </div>
      <div v-if="$slots.footer" class="modal-footer">
        <slot name="footer" />
      </div>
    </div>
  </div>
</template>
