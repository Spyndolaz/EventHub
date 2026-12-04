<script setup lang="ts">
import EmptyState from '@/components/EmptyState.vue'
</script>

<template>
  <div class="card" style="margin-top: 40px">
    <EmptyState
      icon="compass"
      title="Página não encontrada"
      description="O endereço acessado não existe no EventHub."
    />
    <div style="text-align: center; padding-bottom: 32px">
      <router-link class="btn btn-primary" to="/">Voltar ao dashboard</router-link>
    </div>
  </div>
</template>
