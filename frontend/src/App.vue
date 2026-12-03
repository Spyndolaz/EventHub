<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import ToastsHost from '@/components/ToastsHost.vue'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()
const menuOpen = ref(false)

const isLogin = computed(() => route.name === 'login')
const pageTitle = computed(() => String(route.meta.title ?? 'EventHub'))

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
</script>

<template>
  <router-view v-if="isLogin" />
  <div v-else class="shell">
    <div v-if="menuOpen" class="scrim" @click="menuOpen = false" />
    <aside class="sidebar" :class="{ open: menuOpen }">
      <div class="brand">
        <span class="brand-logo">EH</span>
        <div>
          <div class="brand-name">EventHub</div>
          <div class="brand-sub">Gestao de eventos</div>
        </div>
      </div>

      <nav class="nav">
        <router-link class="nav-link" to="/">
          <span class="icon">◫</span> Dashboard
        </router-link>
        <router-link class="nav-link" to="/eventos">
          <span class="icon">◈</span> Eventos
        </router-link>
        <router-link class="nav-link" to="/inscricoes">
          <span class="icon">✎</span> Inscricoes
        </router-link>

        <div class="nav-label">Cadastros</div>
        <router-link class="nav-link" to="/participantes">
          <span class="icon">☺</span> Participantes
        </router-link>
        <router-link class="nav-link" to="/categorias">
          <span class="icon">◇</span> Categorias
        </router-link>
        <router-link class="nav-link" to="/locais">
          <span class="icon">⌂</span> Locais
        </router-link>
      </nav>

      <div class="sidebar-footer">
        <span class="avatar">{{ auth.displayName.slice(0, 1) || 'U' }}</span>
        <div class="user-meta">
          <strong>{{ auth.displayName }}</strong>
          <span>{{ auth.isAdmin ? 'Administrador' : 'Organizador' }}</span>
        </div>
        <button class="btn btn-ghost btn-icon btn-sm" style="color: #b9bdd4" title="Sair" @click="logout">
          ⏻
        </button>
      </div>
    </aside>

    <div class="main">
      <header class="topbar">
        <button class="btn btn-secondary btn-icon menu-toggle" @click="menuOpen = true">☰</button>
        <span class="topbar-title">{{ pageTitle }}</span>
        <div style="flex: 1" />
        <span class="badge" :class="auth.isAdmin ? 'badge-aberto' : 'badge-neutral'">
          {{ auth.isAdmin ? 'ADMIN' : 'ORGANIZADOR' }}
        </span>
        <button class="btn btn-secondary btn-sm" @click="logout">Sair</button>
      </header>

      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
  <ToastsHost />
</template>
