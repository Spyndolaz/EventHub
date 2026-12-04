<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { eventosApi, inscricoesApi, participantesApi } from '@/api'
import { apiErrorMessage } from '@/api/http'
import type { Evento, Inscricao, Participante, StatusInscricao } from '@/types'
import { useToastStore } from '@/stores/toasts'
import ModalDialog from '@/components/ModalDialog.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import EmptyState from '@/components/EmptyState.vue'
import Icon from '@/components/Icon.vue'

const toasts = useToastStore()

const inscricoes = ref<Inscricao[]>([])
const eventos = ref<Evento[]>([])
const participantes = ref<Participante[]>([])
const loading = ref(true)
const saving = ref(false)
const error = ref('')
const filtroStatus = ref<StatusInscricao | ''>('')

const showForm = ref(false)
const formError = ref('')
const form = reactive({
  participanteId: '' as number | '',
  eventoId: '' as number | ''
})

const inscricoesFiltradas = computed(() =>
  filtroStatus.value
    ? inscricoes.value.filter((inscricao) => inscricao.status === filtroStatus.value)
    : inscricoes.value
)

const eventosDisponiveis = computed(() =>
  eventos.value.filter((evento) => evento.status === 'ABERTO' && evento.vagasRestantes > 0)
)

async function load() {
  loading.value = true
  error.value = ''
  try {
    const [listaInscricoes, listaEventos, listaParticipantes] = await Promise.all([
      inscricoesApi.listar(),
      eventosApi.listar(),
      participantesApi.listar()
    ])
    inscricoes.value = listaInscricoes
    eventos.value = listaEventos
    participantes.value = listaParticipantes
  } catch (err) {
    error.value = apiErrorMessage(err)
  } finally {
    loading.value = false
  }
}

function openCreate() {
  form.participanteId = ''
  form.eventoId = ''
  formError.value = ''
  showForm.value = true
}

async function submit() {
  formError.value = ''
  if (!form.participanteId) {
    formError.value = 'Selecione o participante.'
    return
  }
  if (!form.eventoId) {
    formError.value = 'Selecione o evento.'
    return
  }
  saving.value = true
  try {
    await inscricoesApi.criar({
      participanteId: Number(form.participanteId),
      eventoId: Number(form.eventoId)
    })
    toasts.push('Inscricao realizada com sucesso.')
    showForm.value = false
    await load()
  } catch (err) {
    formError.value = apiErrorMessage(err)
  } finally {
    saving.value = false
  }
}

async function cancelar(inscricao: Inscricao) {
  if (!window.confirm(`Cancelar a inscricao de ${inscricao.participante.nome}?`)) return
  try {
    await inscricoesApi.cancelar(inscricao.id)
    toasts.push('Inscricao cancelada.')
    await load()
  } catch (err) {
    toasts.push(apiErrorMessage(err), 'error')
  }
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <div>
        <span class="kicker">lista de presença</span>
        <h1>Inscrições</h1>
        <p>
          {{ inscricoes.filter((i) => i.status === 'ATIVA').length }} ativa(s) ·
          {{ inscricoes.filter((i) => i.status === 'CANCELADA').length }} cancelada(s)
        </p>
      </div>
      <button class="btn btn-primary" @click="openCreate">
        <Icon name="plus" :size="16" />
        Nova inscrição
      </button>
    </div>

    <div v-if="error" class="alert alert-error">{{ error }}</div>

    <div class="filters">
      <select v-model="filtroStatus">
        <option value="">Todas</option>
        <option value="ATIVA">Ativas</option>
        <option value="CANCELADA">Canceladas</option>
      </select>
      <button class="btn btn-secondary" @click="load">Atualizar</button>
    </div>

    <div class="card">
      <div v-if="loading" class="card-body muted">Carregando inscricoes...</div>
      <EmptyState
        v-else-if="inscricoesFiltradas.length === 0"
        icon="ticket"
        title="Nenhuma inscrição encontrada"
        description="Cadastre participantes em eventos abertos."
      />
      <div v-else class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Participante</th>
              <th>Evento</th>
              <th>Data da inscrição</th>
              <th>Status</th>
              <th>Ações</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="inscricao in inscricoesFiltradas" :key="inscricao.id">
              <td>
                <div class="cell-title">{{ inscricao.participante.nome }}</div>
                <div class="cell-sub">{{ inscricao.participante.email }}</div>
              </td>
              <td>
                <div class="cell-title">{{ inscricao.evento.nome }}</div>
                <div class="cell-sub">
                  {{ inscricao.evento.data.split('-').reverse().join('/') }} as
                  {{ inscricao.evento.horario.slice(0, 5) }}
                </div>
              </td>
              <td>{{ inscricao.dataInscricao.split('-').reverse().join('/') }}</td>
              <td><StatusBadge :status="inscricao.status" /></td>
              <td>
                <button
                  v-if="inscricao.status === 'ATIVA'"
                  class="btn btn-danger btn-sm"
                  @click="cancelar(inscricao)"
                >
                  Cancelar
                </button>
                <span v-else class="cell-sub">Cancelada</span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <ModalDialog v-if="showForm" title="Nova inscrição" eyebrow="credenciamento" @close="showForm = false">
      <div v-if="formError" class="alert alert-error">{{ formError }}</div>
      <div class="alert alert-info">
        Se o participante já possuir uma inscrição cancelada neste evento, ela será reativada.
      </div>
      <form id="inscricao-form" @submit.prevent="submit">
        <div class="field" style="margin-bottom: 14px">
          <label for="participante">Participante *</label>
          <select id="participante" v-model="form.participanteId" required>
            <option disabled value="">Selecione</option>
            <option
              v-for="participante in participantes"
              :key="participante.id"
              :value="participante.id"
            >
              {{ participante.nome }} — {{ participante.email }}
            </option>
          </select>
        </div>
        <div class="field">
          <label for="evento">Evento *</label>
          <select id="evento" v-model="form.eventoId" required>
            <option disabled value="">Selecione</option>
            <option v-for="evento in eventosDisponiveis" :key="evento.id" :value="evento.id">
              {{ evento.nome }} — {{ evento.data.split('-').reverse().join('/') }}
              ({{ evento.vagasRestantes }} vagas)
            </option>
          </select>
          <span v-if="eventosDisponiveis.length === 0" class="cell-sub">
            Nao ha eventos abertos com vagas disponiveis.
          </span>
        </div>
      </form>
      <template #footer>
        <button class="btn btn-secondary" type="button" @click="showForm = false">Cancelar</button>
        <button class="btn btn-primary" type="submit" form="inscricao-form" :disabled="saving">
          {{ saving ? 'Salvando...' : 'Confirmar inscricao' }}
        </button>
      </template>
    </ModalDialog>
  </div>
</template>
