<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { dashboardApi } from '@/api'
import { apiErrorMessage } from '@/api/http'
import type { Dashboard } from '@/types'
import StatCard from '@/components/StatCard.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import EmptyState from '@/components/EmptyState.vue'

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
        <h1>Dashboard</h1>
        <p>Visao geral dos eventos e inscricoes da plataforma.</p>
      </div>
      <button class="btn btn-secondary" :disabled="loading" @click="load">↻ Atualizar</button>
    </div>

    <div v-if="error" class="alert alert-error">{{ error }}</div>

    <div v-if="loading" class="card card-body muted">Carregando indicadores...</div>

    <template v-else-if="dashboard">
      <div class="grid stats">
        <StatCard label="Eventos" :value="dashboard.totalEventos" icon="◈" hint="Total cadastrado" />
        <StatCard
          label="Participantes"
          :value="dashboard.totalParticipantes"
          icon="☺"
          tone="success"
          hint="Total cadastrado"
        />
        <StatCard
          label="Inscricoes ativas"
          :value="dashboard.totalInscricoesAtivas"
          icon="✓"
          tone="success"
          hint="Consideradas em vagas"
        />
        <StatCard
          label="Inscricoes canceladas"
          :value="dashboard.totalInscricoesCanceladas"
          icon="✕"
          tone="danger"
          hint="Nao ocupam vagas"
        />
      </div>

      <div class="two-col" style="margin-top: 18px">
        <div class="card">
          <div class="card-header">
            <h2>Inscricoes por mes</h2>
            <span class="chip"><strong>{{ dashboard.totalInscricoes }}</strong> total</span>
          </div>
          <div class="card-body">
            <EmptyState
              v-if="dashboard.inscricoesPorMes.length === 0"
              icon="📈"
              title="Sem inscricoes registradas"
              description="Os dados aparecem aqui assim que houver inscricoes."
            />
            <div v-else style="display: flex; flex-direction: column; gap: 14px">
              <div
                v-for="item in dashboard.inscricoesPorMes"
                :key="`${item.ano}-${item.mes}`"
                style="display: flex; align-items: center; gap: 12px"
              >
                <span class="cell-sub" style="width: 70px">
                  {{ mesLabel(item.mes) }}/{{ item.ano }}
                </span>
                <div class="progress" style="flex: 1">
                  <span
                    :style="{
                      width: `${(item.totalInscricoes / maxMonth) * 100}%`
                    }"
                  />
                </div>
                <span class="cell-sub" style="width: 96px; text-align: right">
                  {{ item.inscricoesAtivas }} ativas / {{ item.totalInscricoes }}
                </span>
              </div>
            </div>
          </div>
        </div>

        <div class="card">
          <div class="card-header">
            <h2>Evento mais popular</h2>
          </div>
          <div class="card-body">
            <EmptyState
              v-if="!dashboard.eventoMaisPopular"
              icon="🏆"
              title="Sem dados ainda"
              description="Nenhuma inscricao ativa registrada."
            />
            <div v-else>
              <div style="display: flex; justify-content: space-between; gap: 10px; align-items: start">
                <div>
                  <h3>{{ dashboard.eventoMaisPopular.nome }}</h3>
                  <p class="cell-sub">
                    {{ dashboard.eventoMaisPopular.data }} as
                    {{ dashboard.eventoMaisPopular.horario?.slice(0, 5) }}
                  </p>
                </div>
                <StatusBadge
                  :status="dashboard.eventoMaisPopular.status"
                  :motivo="dashboard.eventoMaisPopular.motivoFechamento"
                />
              </div>
              <div class="progress" style="margin: 16px 0 8px">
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
              <p class="cell-sub">
                {{ dashboard.eventoMaisPopular.inscricoesAtivas }} inscricoes ativas de
                {{ dashboard.eventoMaisPopular.limiteParticipantes }} vagas
              </p>
            </div>

            <hr style="border: none; border-top: 1px solid var(--border); margin: 18px 0" />

            <span class="label muted" style="font-size: 0.78rem">Categoria mais utilizada</span>
            <div style="margin-top: 6px">
              <span v-if="dashboard.categoriaMaisUtilizada" class="chip">
                <strong>{{ dashboard.categoriaMaisUtilizada.nome }}</strong>
              </span>
              <span v-else class="muted">Sem categorias cadastradas</span>
            </div>
          </div>
        </div>
      </div>

      <div class="two-col" style="margin-top: 18px">
        <div class="card">
          <div class="card-header">
            <h2>Proximos eventos</h2>
            <router-link class="btn btn-ghost btn-sm" to="/eventos">Ver todos</router-link>
          </div>
          <EmptyState
            v-if="dashboard.eventosFuturos.length === 0"
            icon="📅"
            title="Nenhum evento futuro"
          />
          <div v-else class="list">
            <div
              v-for="evento in dashboard.eventosFuturos.slice(0, 6)"
              :key="evento.id"
              class="list-item"
            >
              <div class="date-box">
                <div>
                  <strong>{{ evento.data.slice(8, 10) }}</strong>
                  <br />
                  <span>{{ mesLabel(Number(evento.data.slice(5, 7))) }}</span>
                </div>
              </div>
              <div class="grow">
                <div class="cell-title">{{ evento.nome }}</div>
                <div class="cell-sub">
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
            <h2>Participacao por evento</h2>
          </div>
          <EmptyState
            v-if="dashboard.participantesPorEvento.length === 0"
            icon="👥"
            title="Sem participantes"
          />
          <div v-else class="card-body" style="display: flex; flex-direction: column; gap: 14px">
            <div v-for="item in dashboard.participantesPorEvento.slice(0, 6)" :key="item.idEvento">
              <div style="display: flex; justify-content: space-between; margin-bottom: 6px">
                <span class="cell-sub">{{ item.nomeEvento }}</span>
                <strong style="font-size: 0.82rem">{{ item.quantidadeParticipantes }}</strong>
              </div>
              <div class="progress">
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

      <div class="card" style="margin-top: 18px">
        <div class="card-header">
          <h2>Eventos de hoje</h2>
          <span class="chip">{{ dashboard.eventosHoje.length }}</span>
        </div>
        <EmptyState
          v-if="dashboard.eventosHoje.length === 0"
          icon="🗓️"
          title="Nenhum evento hoje"
          description="Aproveite para revisar os proximos eventos."
        />
        <div v-else class="list">
          <div v-for="evento in dashboard.eventosHoje" :key="evento.id" class="list-item">
            <div class="grow">
              <div class="cell-title">{{ evento.nome }}</div>
              <div class="cell-sub">
                {{ evento.horario?.slice(0, 5) }} · {{ evento.local.nome }}
              </div>
            </div>
            <StatusBadge :status="evento.status" :motivo="evento.motivoFechamento" />
          </div>
        </div>
      </div>
    </template>
  </div>
</template>
