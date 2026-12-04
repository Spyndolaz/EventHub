<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { locaisApi } from '@/api'
import { apiErrorMessage } from '@/api/http'
import type { Local, LocalRequest } from '@/types'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toasts'
import ModalDialog from '@/components/ModalDialog.vue'
import EmptyState from '@/components/EmptyState.vue'
import Icon from '@/components/Icon.vue'

const auth = useAuthStore()
const toasts = useToastStore()

const locais = ref<Local[]>([])
const loading = ref(true)
const saving = ref(false)
const error = ref('')

const showForm = ref(false)
const editingId = ref<number | null>(null)
const formError = ref('')
const form = reactive({
  nome: '',
  cidade: '',
  endereco: '',
  capacidadeMaxima: 100
})

async function load() {
  loading.value = true
  error.value = ''
  try {
    locais.value = await locaisApi.listar()
  } catch (err) {
    error.value = apiErrorMessage(err)
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  form.nome = ''
  form.cidade = ''
  form.endereco = ''
  form.capacidadeMaxima = 100
  formError.value = ''
  showForm.value = true
}

function openEdit(local: Local) {
  editingId.value = local.id
  form.nome = local.nome
  form.cidade = local.cidade
  form.endereco = local.endereco
  form.capacidadeMaxima = local.capacidadeMaxima
  formError.value = ''
  showForm.value = true
}

async function submit() {
  formError.value = ''
  if (!form.nome.trim() || !form.cidade.trim() || !form.endereco.trim()) {
    formError.value = 'Preencha nome, cidade e endereco.'
    return
  }
  if (!form.capacidadeMaxima || form.capacidadeMaxima < 1) {
    formError.value = 'A capacidade deve ser maior que zero.'
    return
  }
  const payload: LocalRequest = {
    nome: form.nome.trim(),
    cidade: form.cidade.trim(),
    endereco: form.endereco.trim(),
    capacidadeMaxima: Number(form.capacidadeMaxima)
  }
  saving.value = true
  try {
    if (editingId.value) {
      await locaisApi.atualizar(editingId.value, payload)
      toasts.push('Local atualizado.')
    } else {
      await locaisApi.criar(payload)
      toasts.push('Local cadastrado.')
    }
    showForm.value = false
    await load()
  } catch (err) {
    formError.value = apiErrorMessage(err)
  } finally {
    saving.value = false
  }
}

async function excluir(local: Local) {
  if (!window.confirm(`Excluir o local "${local.nome}"?`)) return
  try {
    await locaisApi.excluir(local.id)
    toasts.push('Local excluido.')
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
        <span class="kicker">onde acontece</span>
        <h1>Locais</h1>
        <p>{{ locais.length }} local(is) cadastrado(s).</p>
      </div>
      <button v-if="auth.isAdmin" class="btn btn-primary" @click="openCreate">
        <Icon name="plus" :size="16" />
        Novo local
      </button>
    </div>

    <div v-if="error" class="alert alert-error">{{ error }}</div>

    <div class="card">
      <div v-if="loading" class="card-body muted">Carregando locais...</div>
      <EmptyState v-else-if="locais.length === 0" icon="pin" title="Nenhum local cadastrado" />
      <div v-else class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Local</th>
              <th>Cidade</th>
              <th>Endereco</th>
              <th>Capacidade</th>
              <th v-if="auth.isAdmin" style="width: 180px">Ações</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="local in locais" :key="local.id">
              <td><span class="cell-title">{{ local.nome }}</span></td>
              <td>{{ local.cidade }}</td>
              <td class="muted">{{ local.endereco }}</td>
              <td>
                <span class="chip"><strong>{{ local.capacidadeMaxima }}</strong> lugares</span>
              </td>
              <td v-if="auth.isAdmin">
                <div class="btn-group">
                  <button class="btn btn-secondary btn-sm" @click="openEdit(local)">Editar</button>
                  <button class="btn btn-danger btn-sm" @click="excluir(local)">Excluir</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <ModalDialog
      v-if="showForm"
      :title="editingId ? 'Editar local' : 'Novo local'"
      eyebrow="endereço"
      @close="showForm = false"
    >
      <div v-if="formError" class="alert alert-error">{{ formError }}</div>
      <form id="local-form" @submit.prevent="submit">
        <div class="form-grid">
          <div class="field full">
            <label for="l-nome">Nome *</label>
            <input id="l-nome" v-model="form.nome" maxlength="150" required />
          </div>
          <div class="field">
            <label for="l-cidade">Cidade *</label>
            <input id="l-cidade" v-model="form.cidade" maxlength="100" required />
          </div>
          <div class="field">
            <label for="l-capacidade">Capacidade maxima *</label>
            <input
              id="l-capacidade"
              v-model.number="form.capacidadeMaxima"
              type="number"
              min="1"
              required
            />
          </div>
          <div class="field full">
            <label for="l-endereco">Endereco *</label>
            <input id="l-endereco" v-model="form.endereco" maxlength="255" required />
          </div>
        </div>
      </form>
      <template #footer>
        <button class="btn btn-secondary" type="button" @click="showForm = false">Cancelar</button>
        <button class="btn btn-primary" type="submit" form="local-form" :disabled="saving">
          {{ saving ? 'Salvando...' : 'Salvar' }}
        </button>
      </template>
    </ModalDialog>
  </div>
</template>
