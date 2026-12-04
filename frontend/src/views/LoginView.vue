<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { apiErrorMessage } from '@/api/http'
import Icon from '@/components/Icon.vue'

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
      <div class="hero-brand">
        <span class="brand-mark">EH</span>
        <div>
          <div class="brand-name">EventHub</div>
          <div class="brand-sub">casa de eventos</div>
        </div>
      </div>

      <span class="hero-stamp">desde 2026 · encontros memoráveis</span>

      <h1>Encontros que<br /><em>ficam na memória.</em></h1>
      <p>
        Uma casa para organizar eventos, receber pessoas e acompanhar cada detalhe —
        da primeira inscrição ao último brinde.
      </p>

      <div class="features">
        <span><Icon name="ticket" :size="16" /> Controle automático de vagas e lotação</span>
        <span><Icon name="chart" :size="16" /> Painel com ritmo de inscrições e destaques</span>
        <span><Icon name="user" :size="16" /> Acessos separados para admin e organizador</span>
      </div>

      <div class="hero-ticket">
        <div class="ticket-top">
          <span>admita um</span>
          <span>nº 0026</span>
        </div>
        <strong>Workshop de Spring Boot</strong>
        <small>quinta, 09 de abril · 19h00 · Centro Cultural</small>
        <div class="ticket-dash" />
        <div class="ticket-top">
          <span>ENTRADA</span>
          <span>· CORTESIA ·</span>
        </div>
      </div>
    </section>

    <section class="login-panel">
      <form class="login-card" @submit.prevent="submit">
        <span class="kicker">bem-vindo de volta</span>
        <h2>Entre na casa.</h2>
        <p class="muted">Use suas credenciais para abrir a agenda de eventos.</p>

        <div v-if="error" class="alert alert-error">{{ error }}</div>

        <div class="field">
          <label for="username">Usuário</label>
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

        <button class="btn btn-primary login-submit" type="submit" :disabled="auth.loading">
          {{ auth.loading ? 'Abrindo…' : 'Entrar' }}
          <Icon v-if="!auth.loading" name="arrow" :size="16" />
        </button>

        <div class="demo-box">
          <strong>Contas de demonstração</strong>
          <div class="demo-options">
            <button type="button" class="demo-pill" @click="fill('admin', 'admin123')">
              <span>Admin</span>
              <code>admin / admin123</code>
            </button>
            <button type="button" class="demo-pill" @click="fill('organizador', 'org123')">
              <span>Organizador</span>
              <code>organizador / org123</code>
            </button>
          </div>
        </div>
      </form>
    </section>
  </div>
</template>
