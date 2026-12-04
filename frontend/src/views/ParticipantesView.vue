<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { participantesApi } from '@/api'
import { apiErrorMessage } from '@/api/http'
import type { Participante, ParticipanteRequest } from '@/types'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toasts'
import ModalDialog from '@/components/ModalDialog.vue'
import EmptyState from '@/components/EmptyState.vue'
import Icon from '@/components/Icon.vue'

const auth = useAuthStore()
const toasts = useToastStore()

const participantes = ref<Participante[]>([])
const loading = ref(true)
const saving = ref(false)
const error = ref('')
const busca = ref('')

const showForm = ref(false)
const editingId = ref<number | null>(null)
const formError = ref('')
const form = reactive({
  nome: '',
  cpf: '',
  email: '',
  telefone: ''
})

const filtrados = computed(() => {
  const termo = busca.value.trim().toLowerCase()
  if (!termo) return participantes.value
  return participantes.value.filter(
    (participante) =>
      participante.nome.toLowerCase().includes(termo) ||
      participante.email.toLowerCase().includes(termo) ||
      participante.cpf.includes(termo.replace(/\D/g, ''))
  )
})

function formatCpf(value: string) {
  const digits = value.replace(/\D/g, '').slice(0, 11)
  return digits
    .replace(/(\d{3})(\d)/, '$1.$2')
    .replace(/(\d{3})(\d)/, '$1.$2')
    .replace(/(\d{3})(\d{1,2})$/, '$1-$2')
}

function formatTelefone(value: string) {
  const digits = value.replace(/\D/g, '').slice(0, 11)
  if (digits.length <= 10) {
    return digits.replace(/(\d{2})(\d)/, '($1) $2').replace(/(\d{4})(\d)/, '$1-$2')
  }
  return digits.replace(/(\d{2})(\d)/, '($1) $2').replace(/(\d{5})(\d)/, '$1-$2')
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    participantes.value = await participantesApi.listar()
  } catch (err) {
    error.value = apiErrorMessage(err)
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  form.nome = ''
  form.cpf = ''
  form.email = ''
  form.telefone = ''
  formError.value = ''
  showForm.value = true
}

function openEdit(participante: Participante) {
  editingId.value = participante.id
  form.nome = participante.nome
  form.cpf = formatCpf(participante.cpf)
  form.email = participante.email
  form.telefone = formatTelefone(participante.telefone)
  formError.value = ''
  showForm.value = true
}

async function submit() {
  formError.value = ''
  const cpfDigitos = form.cpf.replace(/\D/g, '')
  const telefoneDigitos = form.telefone.replace(/\D/g, '')

  if (!form.nome.trim()) {
    formError.value = 'Informe o nome.'
    return
  }
  if (cpfDigitos.length !== 11) {
    formError.value = 'O CPF deve conter 11 digitos.'
    return
  }
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) {
    formError.value = 'Informe um e-mail valido.'
    return
  }
  if (telefoneDigitos.length < 10 || telefoneDigitos.length > 11) {
    formError.value = 'O telefone deve conter DDD e 8 ou 9 digitos.'
    return
  }

  const payload: ParticipanteRequest = {
    nome: form.nome.trim(),
    cpf: formatCpf(cpfDigitos),
    email: form.email.trim().toLowerCase(),
    telefone: formatTelefone(telefoneDigitos)
  }

  saving.value = true
  try {
    if (editingId.value) {
      await participantesApi.atualizar(editingId.value, payload)
      toasts.push('Participante atualizado.')
    } else {
      await participantesApi.criar(payload)
      toasts.push('Participante cadastrado.')
    }
    showForm.value = false
    await load()
  } catch (err) {
    formError.value = apiErrorMessage(err)
  } finally {
    saving.value = false
  }
}

async function excluir(participante: Participante) {
  if (!window.confirm(`Excluir o participante "${participante.nome}"?`)) return
  try {
    await participantesApi.excluir(participante.id)
    toasts.push('Participante excluido.')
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
        <span class="kicker">quem chega junto</span>
        <h1>Participantes</h1>
        <p>{{ participantes.length }} pessoa(s) cadastrada(s).</p>
      </div>
      <button v-if="auth.isAdmin" class="btn btn-primary" @click="openCreate">
        <Icon name="plus" :size="16" />
        Novo participante
      </button>
    </div>

    <div v-if="error" class="alert alert-error">{{ error }}</div>

    <div class="filters">
      <input v-model="busca" placeholder="Buscar por nome, e-mail ou CPF..." style="flex: 1" />
      <button class="btn btn-secondary" @click="load">Atualizar</button>
    </div>

    <div class="card">
      <div v-if="loading" class="card-body muted">Carregando participantes...</div>
      <EmptyState
        v-else-if="filtrados.length === 0"
        icon="users"
        title="Nenhum participante encontrado"
      />
      <div v-else class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Nome</th>
              <th>CPF</th>
              <th>E-mail</th>
              <th>Telefone</th>
              <th v-if="auth.isAdmin">Ações</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="participante in filtrados" :key="participante.id">
              <td>
                <div style="display: flex; align-items: center; gap: 10px">
                  <span class="avatar" style="width: 30px; height: 30px; font-size: 0.78rem">
                    {{ participante.nome.slice(0, 1) }}
                  </span>
                  <span class="cell-title">{{ participante.nome }}</span>
                </div>
              </td>
              <td>{{ formatCpf(participante.cpf) }}</td>
              <td>{{ participante.email }}</td>
              <td>{{ formatTelefone(participante.telefone) }}</td>
              <td v-if="auth.isAdmin">
                <div class="btn-group">
                  <button class="btn btn-secondary btn-sm" @click="openEdit(participante)">
                    Editar
                  </button>
                  <button class="btn btn-danger btn-sm" @click="excluir(participante)">
                    Excluir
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
      :title="editingId ? 'Editar participante' : 'Novo participante'"
      eyebrow="cadastro"
      @close="showForm = false"
    >
      <div v-if="formError" class="alert alert-error">{{ formError }}</div>
      <form id="participante-form" @submit.prevent="submit">
        <div class="form-grid">
          <div class="field full">
            <label for="p-nome">Nome *</label>
            <input id="p-nome" v-model="form.nome" maxlength="150" required />
          </div>
          <div class="field">
            <label for="p-cpf">CPF *</label>
            <input
              id="p-cpf"
              :value="form.cpf"
              inputmode="numeric"
              placeholder="000.000.000-00"
              @input="form.cpf = formatCpf(($event.target as HTMLInputElement).value)"
            />
          </div>
          <div class="field">
            <label for="p-telefone">Telefone *</label>
            <input
              id="p-telefone"
              :value="form.telefone"
              inputmode="numeric"
              placeholder="(47) 99999-0000"
              @input="form.telefone = formatTelefone(($event.target as HTMLInputElement).value)"
            />
          </div>
          <div class="field full">
            <label for="p-email">E-mail *</label>
            <input id="p-email" v-model="form.email" type="email" maxlength="150" required />
          </div>
        </div>
      </form>
      <template #footer>
        <button class="btn btn-secondary" type="button" @click="showForm = false">Cancelar</button>
        <button class="btn btn-primary" type="submit" form="participante-form" :disabled="saving">
          {{ saving ? 'Salvando...' : 'Salvar' }}
        </button>
      </template>
    </ModalDialog>
  </div>
</template>
