<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { healthApi } from '@/api'
import { markServerOnline, serverChecking, serverOffline } from '@/api/connection'
import ToastsHost from '@/components/ToastsHost.vue'
import Icon from '@/components/Icon.vue'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()
const menuOpen = ref(false)

const isLogin = computed(() => route.name === 'login')
const pageTitle = computed(() => String(route.meta.title ?? 'EventHub'))
const todayLabel = computed(() =>
  new Date().toLocaleDateString('pt-BR', {
    weekday: 'long',
    day: '2-digit',
    month: 'long'
  })
)

watch(
  () => route.fullPath,
  () => {
    menuOpen.value = false
  }
)

function logout() {
  auth.logout()
  router.push({ name: 'login' })
}

async function retryConnection() {
  if (serverChecking.value) return
  serverChecking.value = true
  try {
    await healthApi.check()
    markServerOnline()
    window.location.reload()
  } catch {
    // O interceptor ja marca o servidor como indisponivel.
  } finally {
    serverChecking.value = false
  }
}
</script>

<template>
  <div v-if="serverOffline" class="server-banner" role="alert">
    <span class="server-banner-mark">
      <Icon name="alert" :size="18" />
    </span>
    <div class="server-banner-copy">
      <strong>Servidor indisponível</strong>
      <span>Não foi possível falar com a API. Verifique se o backend está rodando.</span>
    </div>
    <button class="btn btn-secondary btn-sm" type="button" :disabled="serverChecking" @click="retryConnection">
      <Icon name="refresh" :size="14" />
      {{ serverChecking ? 'Testando…' : 'Tentar novamente' }}
    </button>
  </div>

  <router-view v-if="isLogin" />
  <div v-else class="shell">
    <div v-if="menuOpen" class="scrim" @click="menuOpen = false" />
    <aside class="sidebar" :class="{ open: menuOpen }">
      <div class="brand">
        <span class="brand-mark">EH</span>
        <div class="brand-copy">
          <div class="brand-name">EventHub</div>
          <div class="brand-sub">casa de eventos</div>
        </div>
      </div>

      <nav class="nav">
        <span class="nav-label">Operação</span>
        <router-link class="nav-link" to="/">
          <Icon name="dashboard" :size="18" />
          <span>Painel</span>
        </router-link>
        <router-link class="nav-link" to="/eventos">
          <Icon name="calendar" :size="18" />
          <span>Eventos</span>
        </router-link>
        <router-link class="nav-link" to="/inscricoes">
          <Icon name="ticket" :size="18" />
          <span>Inscrições</span>
        </router-link>

        <span class="nav-label">Cadastros</span>
        <router-link class="nav-link" to="/participantes">
          <Icon name="users" :size="18" />
          <span>Participantes</span>
        </router-link>
        <router-link class="nav-link" to="/categorias">
          <Icon name="tag" :size="18" />
          <span>Categorias</span>
        </router-link>
        <router-link class="nav-link" to="/locais">
          <Icon name="pin" :size="18" />
          <span>Locais</span>
        </router-link>
      </nav>

      <div class="sidebar-note">
        <Icon name="spark" :size="16" />
        <span>Feito para encontros que merecem acontecer.</span>
      </div>

      <div class="sidebar-footer">
        <span class="avatar">{{ auth.displayName.slice(0, 1) || 'U' }}</span>
        <div class="user-meta">
          <strong>{{ auth.displayName }}</strong>
          <span>{{ auth.isAdmin ? 'Administrador' : 'Organizador' }}</span>
        </div>
        <button class="btn-icon sidebar-logout" type="button" aria-label="Sair" @click="logout">
          <Icon name="logout" :size="18" />
        </button>
      </div>
    </aside>

    <div class="main">
      <header class="topbar">
        <button
          class="btn btn-secondary btn-icon menu-toggle"
          type="button"
          aria-label="Abrir menu"
          @click="menuOpen = true"
        >
          <Icon name="menu" :size="20" />
        </button>
        <div class="topbar-copy">
          <span class="topbar-title">{{ pageTitle }}</span>
          <span class="topbar-date">{{ todayLabel }}</span>
        </div>
        <div class="topbar-actions">
          <span class="badge" :class="auth.isAdmin ? 'badge-aberto' : 'badge-neutral'">
            {{ auth.isAdmin ? 'Admin' : 'Organizador' }}
          </span>
          <button class="btn btn-secondary btn-sm" type="button" @click="logout">
            <Icon name="logout" :size="15" />
            Sair
          </button>
        </div>
      </header>

      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
  <ToastsHost />
</template>
