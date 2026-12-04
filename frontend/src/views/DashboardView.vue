<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { dashboardApi } from '@/api'
import { apiErrorMessage } from '@/api/http'
import type { Dashboard } from '@/types'
import { useAuthStore } from '@/stores/auth'
import StatCard from '@/components/StatCard.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import EmptyState from '@/components/EmptyState.vue'
import Icon from '@/components/Icon.vue'

const auth = useAuthStore()
const dashboard = ref<Dashboard | null>(null)
const loading = ref(true)
const error = ref('')

const maxMonth = computed(() => {
  const values = dashboard.value?.inscricoesPorMes.map((item) => item.totalInscricoes) ?? []
  return Math.max(1, ...values)
})

const maxParticipantes = computed(() => {
  const values = dashboard.value?.participantesPorEvento.map((item) => item.quantidadeParticipantes) ?? []
  return Math.max(1, ...values)
})

const mesLabel = (mes: number) =>
  new Date(2020, mes - 1, 1).toLocaleDateString('pt-BR', { month: 'short' }).replace('.', '')

const saudacao = computed(() => {
  const hora = new Date().getHours()
  if (hora < 12) return 'Bom dia'
  if (hora < 18) return 'Boa tarde'
  return 'Boa noite'
})

async function load() {
  loading.value = true
  error.value = ''
  try {
    dashboard.value = await dashboardApi.obter()
  } catch (err) {
    error.value = apiErrorMessage(err)
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <div>
        <span class="kicker">painel de operação</span>
        <h1>{{ saudacao }}, {{ auth.displayName }}</h1>
        <p>O pulso dos seus encontros, em um só lugar.</p>
      </div>
      <button class="btn btn-secondary" :disabled="loading" @click="load">
        <Icon name="refresh" :size="15" />
        Atualizar
      </button>
    </div>

    <div v-if="error" class="alert alert-error">{{ error }}</div>

    <div v-if="loading" class="card card-body muted">Abrindo a agenda…</div>

    <template v-else-if="dashboard">
      <div class="grid stats">
        <StatCard
          label="Eventos"
          :value="dashboard.totalEventos"
          icon="calendar"
          hint="Total cadastrado"
        />
        <StatCard
          label="Participantes"
          :value="dashboard.totalParticipantes"
          icon="users"
          tone="success"
          hint="Pessoas na base"
        />
        <StatCard
          label="Inscrições ativas"
          :value="dashboard.totalInscricoesAtivas"
          icon="ticket"
          tone="warning"
          hint="Ocupam vagas"
        />
        <StatCard
          label="Canceladas"
          :value="dashboard.totalInscricoesCanceladas"
          icon="close"
          tone="danger"
          hint="Não ocupam vagas"
        />
      </div>

      <div class="two-col" style="margin-top: 20px">
        <div class="card">
          <div class="card-header">
            <div>
              <span class="kicker">ritmo do ano</span>
              <h2>Inscrições por mês</h2>
            </div>
            <span class="chip"><strong>{{ dashboard.totalInscricoes }}</strong> total</span>
          </div>
          <div class="card-body">
            <EmptyState
              v-if="dashboard.inscricoesPorMes.length === 0"
              icon="chart"
              title="Ainda sem inscrições"
              description="O gráfico ganha vida assim que a primeira inscrição chegar."
            />
            <div v-else class="chart">
              <div
                v-for="item in dashboard.inscricoesPorMes"
                :key="`${item.ano}-${item.mes}`"
                class="chart-row"
              >
                <span class="chart-label">
                  <strong>{{ mesLabel(item.mes) }}</strong>
                  <small>{{ String(item.ano).slice(2) }}</small>
                </span>
                <div class="chart-track">
                  <span
                    class="chart-fill"
                    :style="{ width: `${(item.totalInscricoes / maxMonth) * 100}%` }"
                  />
                </div>
                <span class="chart-value">
                  {{ item.inscricoesAtivas }}<em>/{{ item.totalInscricoes }}</em>
                </span>
              </div>
            </div>
          </div>
        </div>

        <div class="ticket popular">
          <div class="card-header">
            <div>
              <span class="kicker">em destaque</span>
              <h2>Evento mais popular</h2>
            </div>
            <Icon name="trophy" :size="20" />
          </div>
          <div class="card-body">
            <EmptyState
              v-if="!dashboard.eventoMaisPopular"
              icon="trophy"
              title="Sem dados ainda"
              description="Nenhuma inscrição ativa registrada."
            />
            <div v-else>
              <div class="popular-head">
                <div>
                  <h3 class="popular-title">{{ dashboard.eventoMaisPopular.nome }}</h3>
                  <p class="cell-sub">
                    <Icon name="calendar" :size="13" />
                    {{ dashboard.eventoMaisPopular.data.split('-').reverse().join('/') }} ·
                    {{ dashboard.eventoMaisPopular.horario?.slice(0, 5) }}
                  </p>
                </div>
                <StatusBadge
                  :status="dashboard.eventoMaisPopular.status"
                  :motivo="dashboard.eventoMaisPopular.motivoFechamento"
                />
              </div>

              <div class="ticket-divider" />

              <div class="popular-numbers">
                <div>
                  <span class="popular-number">{{ dashboard.eventoMaisPopular.inscricoesAtivas }}</span>
                  <span class="cell-sub">confirmados</span>
                </div>
                <div class="popular-capacity">
                  de {{ dashboard.eventoMaisPopular.limiteParticipantes }} vagas
                </div>
              </div>
              <div class="progress" style="margin-top: 10px">
                <span
                  :style="{
                    width: `${
                      (dashboard.eventoMaisPopular.inscricoesAtivas /
                        Math.max(1, dashboard.eventoMaisPopular.limiteParticipantes)) *
                      100
                    }%`
                  }"
                />
              </div>

              <div class="ticket-divider" />

              <span class="label-muted">Categoria mais utilizada</span>
              <div style="margin-top: 7px">
                <span v-if="dashboard.categoriaMaisUtilizada" class="chip chip-strong">
                  <Icon name="tag" :size="13" />
                  <strong>{{ dashboard.categoriaMaisUtilizada.nome }}</strong>
                </span>
                <span v-else class="muted">Sem categorias cadastradas</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="two-col" style="margin-top: 20px">
        <div class="card">
          <div class="card-header">
            <div>
              <span class="kicker">na agenda</span>
              <h2>Próximos eventos</h2>
            </div>
            <router-link class="btn btn-ghost btn-sm" to="/eventos">
              Ver todos
              <Icon name="arrow" :size="14" />
            </router-link>
          </div>
          <EmptyState
            v-if="dashboard.eventosFuturos.length === 0"
            icon="calendar"
            title="Nenhum evento futuro"
          />
          <div v-else class="list">
            <div
              v-for="evento in dashboard.eventosFuturos.slice(0, 6)"
              :key="evento.id"
              class="list-item"
            >
              <div class="date-box">
                <strong>{{ evento.data.slice(8, 10) }}</strong>
                <span>{{ mesLabel(Number(evento.data.slice(5, 7))) }}</span>
              </div>
              <div class="grow">
                <div class="cell-title">{{ evento.nome }}</div>
                <div class="cell-sub">
                  <Icon name="pin" :size="12" />
                  {{ evento.local.nome }} · {{ evento.local.cidade }} ·
                  {{ evento.inscricoesAtivas }}/{{ evento.limiteParticipantes }} vagas
                </div>
              </div>
              <StatusBadge :status="evento.status" :motivo="evento.motivoFechamento" />
            </div>
          </div>
        </div>

        <div class="card">
          <div class="card-header">
            <div>
              <span class="kicker">quem comparece</span>
              <h2>Participação por evento</h2>
            </div>
          </div>
          <EmptyState
            v-if="dashboard.participantesPorEvento.length === 0"
            icon="users"
            title="Sem participantes"
          />
          <div v-else class="card-body ranking">
            <div v-for="item in dashboard.participantesPorEvento.slice(0, 6)" :key="item.idEvento">
              <div class="ranking-head">
                <span class="cell-sub">{{ item.nomeEvento }}</span>
                <strong>{{ item.quantidadeParticipantes }}</strong>
              </div>
              <div class="progress progress-thin">
                <span
                  :style="{
                    width: `${(item.quantidadeParticipantes / maxParticipantes) * 100}%`
                  }"
                />
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="card" style="margin-top: 20px">
        <div class="card-header">
          <div>
            <span class="kicker">acontece hoje</span>
            <h2>Eventos de hoje</h2>
          </div>
          <span class="chip"><strong>{{ dashboard.eventosHoje.length }}</strong></span>
        </div>
        <EmptyState
          v-if="dashboard.eventosHoje.length === 0"
          icon="clock"
          title="Nenhum evento hoje"
          description="Aproveite para revisar os próximos encontros."
        />
        <div v-else class="list">
          <div v-for="evento in dashboard.eventosHoje" :key="evento.id" class="list-item">
            <div class="time-chip">{{ evento.horario?.slice(0, 5) }}</div>
            <div class="grow">
              <div class="cell-title">{{ evento.nome }}</div>
              <div class="cell-sub">{{ evento.local.nome }} · {{ evento.local.cidade }}</div>
            </div>
            <StatusBadge :status="evento.status" :motivo="evento.motivoFechamento" />
          </div>
        </div>
      </div>
    </template>
  </div>
</template>
