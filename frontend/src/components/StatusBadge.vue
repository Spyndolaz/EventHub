<script setup lang="ts">
import { computed } from 'vue'
import type { MotivoFechamento, StatusEvento, StatusInscricao } from '@/types'

const props = defineProps<{
  status: StatusEvento | StatusInscricao
  motivo?: MotivoFechamento | null
}>()

const label = computed(() => {
  if (props.status === 'FECHADO' && props.motivo === 'LOTACAO') {
    return 'Lotado'
  }
  const labels: Record<string, string> = {
    ABERTO: 'Aberto',
    FECHADO: 'Fechado',
    CANCELADO: 'Cancelado',
    ATIVA: 'Ativa',
    CANCELADA: 'Cancelada'
  }
  return labels[props.status] ?? props.status
})

const className = computed(() => `badge badge-${props.status.toLowerCase()}`)
</script>

<template>
  <span :class="className">{{ label }}</span>
</template>
