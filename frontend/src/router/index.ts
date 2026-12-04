import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/LoginView.vue'),
      meta: { public: true, title: 'Entrar' }
    },
    {
      path: '/',
      name: 'dashboard',
      component: () => import('@/views/DashboardView.vue'),
      meta: { title: 'Painel' }
    },
    {
      path: '/eventos',
      name: 'eventos',
      component: () => import('@/views/EventosView.vue'),
      meta: { title: 'Eventos' }
    },
    {
      path: '/inscricoes',
      name: 'inscricoes',
      component: () => import('@/views/InscricoesView.vue'),
      meta: { title: 'Inscrições' }
    },
    {
      path: '/participantes',
      name: 'participantes',
      component: () => import('@/views/ParticipantesView.vue'),
      meta: { title: 'Participantes' }
    },
    {
      path: '/categorias',
      name: 'categorias',
      component: () => import('@/views/CategoriasView.vue'),
      meta: { title: 'Categorias' }
    },
    {
      path: '/locais',
      name: 'locais',
      component: () => import('@/views/LocaisView.vue'),
      meta: { title: 'Locais' }
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'not-found',
      component: () => import('@/views/NotFoundView.vue'),
      meta: { title: 'Página não encontrada' }
    }
  ]
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (!to.meta.public && !auth.isAuthenticated) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.name === 'login' && auth.isAuthenticated) {
    return { name: 'dashboard' }
  }
  document.title = `${String(to.meta.title ?? 'EventHub')} | EventHub`
  return true
})

export default router
