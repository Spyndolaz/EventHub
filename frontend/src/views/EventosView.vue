<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { categoriasApi, eventosApi, locaisApi } from '@/api'
import { apiErrorMessage } from '@/api/http'
import type {
  Categoria,
  Evento,
  EventoRequest,
  Local,
  StatusEvento
} from '@/types'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toasts'
import ModalDialog from '@/components/ModalDialog.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import EmptyState from '@/components/EmptyState.vue'
import Icon from '@/components/Icon.vue'

const auth = useAuthStore()
const toasts = useToastStore()

const eventos = ref<Evento[]>([])
const categorias = ref<Categoria[]>([])
const locais = ref<Local[]>([])
const loading = ref(true)
const saving = ref(false)
const error = ref('')

const filtros = reactive({
  nome: '',
  status: '' as StatusEvento | '',
  categoriaId: '' as number | ''
})

const showForm = ref(false)
const editingId = ref<number | null>(null)
const formError = ref('')

const form = reactive({
  nome: '',
  descricao: '',
  data: '',
  horario: '19:00',
  limiteParticipantes: 30,
  categoriaId: '' as number | '',
  localId: '' as number | ''
})

const localSelecionado = computed(() =>
  locais.value.find((local) => local.id === Number(form.localId))
)

const totalAtivos = computed(() => eventos.value.filter((e) => e.status === 'ABERTO').length)

async function load() {
  loading.value = true
  error.value = ''
  try {
    const filtrosApi: {
      nome?: string
      status?: StatusEvento
      categoriaId?: number
    } = {}
    if (filtros.nome.trim()) filtrosApi.nome = filtros.nome.trim()
    if (filtros.status) filtrosApi.status = filtros.status
    if (filtros.categoriaId) filtrosApi.categoriaId = Number(filtros.categoriaId)
    const [listaEventos, listaCategorias, listaLocais] = await Promise.all([
      eventosApi.listar(filtrosApi),
      categorias.value.length ? Promise.resolve(categorias.value) : categoriasApi.listar(),
      locais.value.length ? Promise.resolve(locais.value) : locaisApi.listar()
    ])
    eventos.value = listaEventos
    categorias.value = listaCategorias
    locais.value = listaLocais
  } catch (err) {
    error.value = apiErrorMessage(err)
  } finally {
    loading.value = false
  }
}

function resetForm() {
  form.nome = ''
  form.descricao = ''
  form.data = ''
  form.horario = '19:00'
  form.limiteParticipantes = 30
  form.categoriaId = categorias.value[0]?.id ?? ''
  form.localId = locais.value[0]?.id ?? ''
  formError.value = ''
}

function openCreate() {
  editingId.value = null
  resetForm()
  showForm.value = true
}

function openEdit(evento: Evento) {
  editingId.value = evento.id
  form.nome = evento.nome
  form.descricao = evento.descricao ?? ''
  form.data = evento.data
  form.horario = evento.horario.slice(0, 5)
  form.limiteParticipantes = evento.limiteParticipantes
  form.categoriaId = evento.categoria.id
  form.localId = evento.local.id
  formError.value = ''
  showForm.value = true
}

async function submit() {
  formError.value = ''
  if (!form.nome.trim()) {
    formError.value = 'Informe o nome do evento.'
    return
  }
  if (!form.data) {
    formError.value = 'Informe a data do evento.'
    return
  }
  if (form.data < new Date().toISOString().slice(0, 10)) {
    formError.value = 'A data nao pode ser no passado.'
    return
  }
  if (!form.horario) {
    formError.value = 'Informe o horario do evento.'
    return
  }
  if (!form.limiteParticipantes || form.limiteParticipantes < 1) {
    formError.value = 'O limite de participantes deve ser maior que zero.'
    return
  }
  if (!form.categoriaId) {
    formError.value = 'Selecione uma categoria.'
    return
  }
  if (!form.localId) {
    formError.value = 'Selecione um local.'
    return
  }

  const payload: EventoRequest = {
    nome: form.nome.trim(),
    descricao: form.descricao.trim() || null,
    data: form.data,
    horario: form.horario.length === 5 ? `${form.horario}:00` : form.horario,
    limiteParticipantes: Number(form.limiteParticipantes),
    categoriaId: Number(form.categoriaId),
    localId: Number(form.localId)
  }

  saving.value = true
  try {
    if (editingId.value) {
      await eventosApi.atualizar(editingId.value, payload)
      toasts.push('Evento atualizado com sucesso.')
    } else {
      await eventosApi.criar(payload)
      toasts.push('Evento cadastrado com sucesso.')
    }
    showForm.value = false
    await load()
  } catch (err) {
    formError.value = apiErrorMessage(err)
  } finally {
    saving.value = false
  }
}

async function executar(acao: 'fechar' | 'reabrir' | 'cancelar', evento: Evento) {
  const rotulos = {
    fechar: { confirmacao: 'fechar', passado: 'fechado' },
    reabrir: { confirmacao: 'reabrir', passado: 'reaberto' },
    cancelar: { confirmacao: 'cancelar', passado: 'cancelado' }
  }
  const rotulo = rotulos[acao]
  if (!window.confirm(`Deseja ${rotulo.confirmacao} o evento "${evento.nome}"?`)) return
  try {
    if (acao === 'fechar') await eventosApi.fechar(evento.id)
    if (acao === 'reabrir') await eventosApi.reabrir(evento.id)
    if (acao === 'cancelar') await eventosApi.cancelar(evento.id)
    toasts.push(`Evento ${rotulo.passado} com sucesso.`)
    await load()
  } catch (err) {
    toasts.push(apiErrorMessage(err), 'error')
  }
}

async function excluir(evento: Evento) {
  if (!window.confirm(`Excluir definitivamente o evento "${evento.nome}"?`)) return
  try {
    await eventosApi.excluir(evento.id)
    toasts.push('Evento excluido.')
    await load()
  } catch (err) {
    toasts.push(apiErrorMessage(err), 'error')
  }
}

function limparFiltros() {
  filtros.nome = ''
  filtros.status = ''
  filtros.categoriaId = ''
  load()
}

function ocupacao(evento: Evento) {
  return Math.min(100, Math.round((evento.inscricoesAtivas / evento.limiteParticipantes) * 100))
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <div>
        <span class="kicker">programação</span>
        <h1>Eventos</h1>
        <p>{{ eventos.length }} evento(s) · {{ totalAtivos }} aberto(s)</p>
      </div>
      <button class="btn btn-primary" @click="openCreate">
        <Icon name="plus" :size="16" />
        Novo evento
      </button>
    </div>

    <div v-if="error" class="alert alert-error">{{ error }}</div>

    <div class="filters">
      <input
        v-model="filtros.nome"
        placeholder="Buscar por nome..."
        @keyup.enter="load"
      />
      <select v-model="filtros.status" @change="load">
        <option value="">Todos os status</option>
        <option value="ABERTO">Aberto</option>
        <option value="FECHADO">Fechado</option>
        <option value="CANCELADO">Cancelado</option>
      </select>
      <select v-model="filtros.categoriaId" @change="load">
        <option value="">Todas as categorias</option>
        <option v-for="categoria in categorias" :key="categoria.id" :value="categoria.id">
          {{ categoria.nome }}
        </option>
      </select>
      <button class="btn btn-secondary" @click="load">Filtrar</button>
      <button class="btn btn-ghost" @click="limparFiltros">Limpar</button>
    </div>

    <div class="card">
      <div v-if="loading" class="card-body muted">Carregando eventos...</div>
      <EmptyState
        v-else-if="eventos.length === 0"
        icon="calendar"
        title="Nenhum evento encontrado"
        description="Ajuste os filtros ou cadastre o primeiro evento."
      />
      <div v-else class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Evento</th>
              <th>Data</th>
              <th>Categoria / Local</th>
              <th>Ocupação</th>
              <th>Status</th>
              <th style="width: 220px">Ações</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="evento in eventos" :key="evento.id">
              <td>
                <div class="cell-title">{{ evento.nome }}</div>
                <div class="cell-sub">Limite: {{ evento.limiteParticipantes }} pessoas</div>
              </td>
              <td>
                <div>{{ evento.data.split('-').reverse().join('/') }}</div>
                <div class="cell-sub">{{ evento.horario.slice(0, 5) }}</div>
              </td>
              <td>
                <div class="cell-sub">{{ evento.categoria.nome }}</div>
                <div class="cell-sub">{{ evento.local.nome }} · {{ evento.local.cidade }}</div>
              </td>
              <td style="min-width: 130px">
                <div class="progress">
                  <span :style="{ width: `${ocupacao(evento)}%` }" />
                </div>
                <div class="cell-sub" style="margin-top: 4px">
                  {{ evento.inscricoesAtivas }}/{{ evento.limiteParticipantes }} ·
                  {{ evento.vagasRestantes }} vaga(s)
                </div>
              </td>
              <td>
                <StatusBadge :status="evento.status" :motivo="evento.motivoFechamento" />
              </td>
              <td>
                <div class="btn-group">
                  <button class="btn btn-secondary btn-sm" @click="openEdit(evento)">Editar</button>
                  <button
                    v-if="evento.status === 'ABERTO'"
                    class="btn btn-secondary btn-sm"
                    @click="executar('fechar', evento)"
                  >
                    Fechar
                  </button>
                  <button
                    v-if="evento.status === 'FECHADO'"
                    class="btn btn-secondary btn-sm"
                    @click="executar('reabrir', evento)"
                  >
                    Reabrir
                  </button>
                  <button
                    v-if="evento.status !== 'CANCELADO'"
                    class="btn btn-danger btn-sm"
                    @click="executar('cancelar', evento)"
                  >
                    Cancelar
                  </button>
                  <button
                    v-if="auth.isAdmin"
                    class="btn btn-ghost btn-sm btn-icon"
                    title="Excluir"
                    aria-label="Excluir evento"
                    @click="excluir(evento)"
                  >
                    <Icon name="trash" :size="15" />
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <ModalDialog
      v-if="showForm"
      :title="editingId ? 'Editar evento' : 'Novo evento'"
      eyebrow="agenda"
      @close="showForm = false"
    >
      <div v-if="formError" class="alert alert-error">{{ formError }}</div>
      <form id="evento-form" @submit.prevent="submit">
        <div class="form-grid">
          <div class="field full">
            <label for="nome">Nome *</label>
            <input id="nome" v-model="form.nome" maxlength="150" required />
          </div>
          <div class="field full">
            <label for="descricao">Descricao</label>
            <textarea id="descricao" v-model="form.descricao" maxlength="1000" />
          </div>
          <div class="field">
            <label for="data">Data *</label>
            <input id="data" v-model="form.data" type="date" required />
          </div>
          <div class="field">
            <label for="horario">Horario *</label>
            <input id="horario" v-model="form.horario" type="time" required />
          </div>
          <div class="field">
            <label for="limite">Limite de participantes *</label>
            <input
              id="limite"
              v-model.number="form.limiteParticipantes"
              type="number"
              min="1"
              required
            />
            <span v-if="localSelecionado" class="cell-sub">
              Capacidade do local: {{ localSelecionado.capacidadeMaxima }}
            </span>
          </div>
          <div class="field">
            <label for="categoria">Categoria *</label>
            <select id="categoria" v-model="form.categoriaId" required>
              <option disabled value="">Selecione</option>
              <option v-for="categoria in categorias" :key="categoria.id" :value="categoria.id">
                {{ categoria.nome }}
              </option>
            </select>
          </div>
          <div class="field full">
            <label for="local">Local *</label>
            <select id="local" v-model="form.localId" required>
              <option disabled value="">Selecione</option>
              <option v-for="local in locais" :key="local.id" :value="local.id">
                {{ local.nome }} — {{ local.cidade }} ({{ local.capacidadeMaxima }} lugares)
              </option>
            </select>
          </div>
        </div>
      </form>
      <template #footer>
        <button class="btn btn-secondary" type="button" @click="showForm = false">Cancelar</button>
        <button class="btn btn-primary" type="submit" form="evento-form" :disabled="saving">
          {{ saving ? 'Salvando...' : 'Salvar evento' }}
        </button>
      </template>
    </ModalDialog>
  </div>
</template>
