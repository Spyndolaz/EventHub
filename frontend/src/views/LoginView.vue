<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { apiErrorMessage } from '@/api/http'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()

const username = ref('admin')
const password = ref('admin123')
const error = ref('')

async function submit() {
  error.value = ''
  try {
    await auth.login(username.value.trim(), password.value)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
    router.push(redirect)
  } catch (err) {
    error.value = apiErrorMessage(err)
  }
}

function fill(user: string, pass: string) {
  username.value = user
  password.value = pass
}
</script>

<template>
  <div class="login-page">
    <section class="login-hero">
      <span class="brand-logo" style="width: 44px; height: 44px">EH</span>
      <h1>Organize eventos com clareza e controle.</h1>
      <p>
        Centralize eventos, participantes e inscricoes em um painel unico, com regras de
        lotacao, status e indicadores em tempo real.
      </p>
      <div class="features">
        <span>✓ Controle automatico de vagas e lotacao</span>
        <span>✓ Dashboard com eventos populares e inscricoes por mes</span>
        <span>✓ Perfis de acesso para administradores e organizadores</span>
      </div>
    </section>

    <section class="login-panel">
      <form class="login-card" @submit.prevent="submit">
        <h2>Bem-vindo de volta</h2>
        <p class="muted">Entre com suas credenciais para acessar o painel.</p>

        <div v-if="error" class="alert alert-error">{{ error }}</div>

        <div class="field">
          <label for="username">Usuario</label>
          <input id="username" v-model="username" autocomplete="username" required />
        </div>
        <div class="field">
          <label for="password">Senha</label>
          <input
            id="password"
            v-model="password"
            type="password"
            autocomplete="current-password"
            required
          />
        </div>

        <button class="btn btn-primary" type="submit" :disabled="auth.loading">
          {{ auth.loading ? 'Entrando...' : 'Entrar' }}
        </button>

        <div class="demo-box">
          <strong>Contas de demonstracao</strong><br />
          <button type="button" class="btn btn-ghost btn-sm" @click="fill('admin', 'admin123')">
            <code>admin / admin123</code>
          </button>
          <button
            type="button"
            class="btn btn-ghost btn-sm"
            @click="fill('organizador', 'org123')"
          >
            <code>organizador / org123</code>
          </button>
        </div>
      </form>
    </section>
  </div>
</template>
