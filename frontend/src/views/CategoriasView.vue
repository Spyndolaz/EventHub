<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { categoriasApi } from '@/api'
import { apiErrorMessage } from '@/api/http'
import type { Categoria, CategoriaRequest } from '@/types'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toasts'
import ModalDialog from '@/components/ModalDialog.vue'
import EmptyState from '@/components/EmptyState.vue'
import Icon from '@/components/Icon.vue'

const auth = useAuthStore()
const toasts = useToastStore()

const categorias = ref<Categoria[]>([])
const loading = ref(true)
const saving = ref(false)
const error = ref('')

const showForm = ref(false)
const editingId = ref<number | null>(null)
const formError = ref('')
const form = reactive({ nome: '', descricao: '' })

async function load() {
  loading.value = true
  error.value = ''
  try {
    categorias.value = await categoriasApi.listar()
  } catch (err) {
    error.value = apiErrorMessage(err)
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  form.nome = ''
  form.descricao = ''
  formError.value = ''
  showForm.value = true
}

function openEdit(categoria: Categoria) {
  editingId.value = categoria.id
  form.nome = categoria.nome
  form.descricao = categoria.descricao ?? ''
  formError.value = ''
  showForm.value = true
}

async function submit() {
  formError.value = ''
  if (!form.nome.trim()) {
    formError.value = 'Informe o nome da categoria.'
    return
  }
  const payload: CategoriaRequest = {
    nome: form.nome.trim(),
    descricao: form.descricao.trim() || null
  }
  saving.value = true
  try {
    if (editingId.value) {
      await categoriasApi.atualizar(editingId.value, payload)
      toasts.push('Categoria atualizada.')
    } else {
      await categoriasApi.criar(payload)
      toasts.push('Categoria cadastrada.')
    }
    showForm.value = false
    await load()
  } catch (err) {
    formError.value = apiErrorMessage(err)
  } finally {
    saving.value = false
  }
}

async function excluir(categoria: Categoria) {
  if (!window.confirm(`Excluir a categoria "${categoria.nome}"?`)) return
  try {
    await categoriasApi.excluir(categoria.id)
    toasts.push('Categoria excluida.')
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
        <span class="kicker">organização</span>
        <h1>Categorias</h1>
        <p>{{ categorias.length }} categoria(s) cadastrada(s).</p>
      </div>
      <button v-if="auth.isAdmin" class="btn btn-primary" @click="openCreate">
        <Icon name="plus" :size="16" />
        Nova categoria
      </button>
    </div>

    <div v-if="error" class="alert alert-error">{{ error }}</div>

    <div class="card">
      <div v-if="loading" class="card-body muted">Carregando categorias...</div>
      <EmptyState
        v-else-if="categorias.length === 0"
        icon="tag"
        title="Nenhuma categoria cadastrada"
      />
      <div v-else class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Nome</th>
              <th>Descricao</th>
              <th v-if="auth.isAdmin" style="width: 180px">Ações</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="categoria in categorias" :key="categoria.id">
              <td>
                <span class="cell-title">{{ categoria.nome }}</span>
              </td>
              <td class="muted">{{ categoria.descricao ?? '—' }}</td>
              <td v-if="auth.isAdmin">
                <div class="btn-group">
                  <button class="btn btn-secondary btn-sm" @click="openEdit(categoria)">
                    Editar
                  </button>
                  <button class="btn btn-danger btn-sm" @click="excluir(categoria)">Excluir</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <ModalDialog
      v-if="showForm"
      :title="editingId ? 'Editar categoria' : 'Nova categoria'"
      eyebrow="organização"
      @close="showForm = false"
    >
      <div v-if="formError" class="alert alert-error">{{ formError }}</div>
      <form id="categoria-form" @submit.prevent="submit">
        <div class="field" style="margin-bottom: 14px">
          <label for="c-nome">Nome *</label>
          <input id="c-nome" v-model="form.nome" maxlength="100" required />
        </div>
        <div class="field">
          <label for="c-descricao">Descricao</label>
          <textarea id="c-descricao" v-model="form.descricao" maxlength="500" />
        </div>
      </form>
      <template #footer>
        <button class="btn btn-secondary" type="button" @click="showForm = false">Cancelar</button>
        <button class="btn btn-primary" type="submit" form="categoria-form" :disabled="saving">
          {{ saving ? 'Salvando...' : 'Salvar' }}
        </button>
      </template>
    </ModalDialog>
  </div>
</template>
