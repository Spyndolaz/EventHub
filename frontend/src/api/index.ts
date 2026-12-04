import { http } from './http'
import type {
  Categoria,
  CategoriaRequest,
  Dashboard,
  Evento,
  EventoRequest,
  Inscricao,
  InscricaoRequest,
  Local,
  LocalRequest,
  LoginResponse,
  Participante,
  ParticipanteRequest,
  StatusEvento
} from '@/types'

export interface EventoFiltros {
  nome?: string
  categoriaId?: number
  localId?: number
  status?: StatusEvento
  data?: string
}

export const authApi = {
  async login(username: string, password: string): Promise<LoginResponse> {
    const { data } = await http.post<LoginResponse>('/auth/login', { username, password })
    return data
  },
  async me(): Promise<{ username: string; roles: string[] }> {
    const { data } = await http.get('/auth/me')
    return data
  }
}

export const healthApi = {
  async check(): Promise<{ status: string }> {
    const { data } = await http.get<{ status: string }>('/health', { timeout: 5000 })
    return data
  }
}

export const categoriasApi = {
  async listar(): Promise<Categoria[]> {
    const { data } = await http.get<Categoria[]>('/categorias')
    return data
  },
  async criar(payload: CategoriaRequest): Promise<Categoria> {
    const { data } = await http.post<Categoria>('/categorias', payload)
    return data
  },
  async atualizar(id: number, payload: CategoriaRequest): Promise<Categoria> {
    const { data } = await http.put<Categoria>(`/categorias/${id}`, payload)
    return data
  },
  async excluir(id: number): Promise<void> {
    await http.delete(`/categorias/${id}`)
  }
}

export const locaisApi = {
  async listar(): Promise<Local[]> {
    const { data } = await http.get<Local[]>('/locais')
    return data
  },
  async criar(payload: LocalRequest): Promise<Local> {
    const { data } = await http.post<Local>('/locais', payload)
    return data
  },
  async atualizar(id: number, payload: LocalRequest): Promise<Local> {
    const { data } = await http.put<Local>(`/locais/${id}`, payload)
    return data
  },
  async excluir(id: number): Promise<void> {
    await http.delete(`/locais/${id}`)
  }
}

export const participantesApi = {
  async listar(): Promise<Participante[]> {
    const { data } = await http.get<Participante[]>('/participantes')
    return data
  },
  async criar(payload: ParticipanteRequest): Promise<Participante> {
    const { data } = await http.post<Participante>('/participantes', payload)
    return data
  },
  async atualizar(id: number, payload: ParticipanteRequest): Promise<Participante> {
    const { data } = await http.put<Participante>(`/participantes/${id}`, payload)
    return data
  },
  async excluir(id: number): Promise<void> {
    await http.delete(`/participantes/${id}`)
  }
}

export const eventosApi = {
  async listar(filtros: EventoFiltros = {}): Promise<Evento[]> {
    const params: Record<string, string | number> = {}
    if (filtros.nome) params.nome = filtros.nome
    if (filtros.categoriaId) params.categoriaId = filtros.categoriaId
    if (filtros.localId) params.localId = filtros.localId
    if (filtros.status) params.status = filtros.status
    if (filtros.data) params.data = filtros.data

    const { data } = await http.get<Evento[]>('/eventos', { params })
    return data
  },
  async buscar(id: number): Promise<Evento> {
    const { data } = await http.get<Evento>(`/eventos/${id}`)
    return data
  },
  async criar(payload: EventoRequest): Promise<Evento> {
    const { data } = await http.post<Evento>('/eventos', payload)
    return data
  },
  async atualizar(id: number, payload: EventoRequest): Promise<Evento> {
    const { data } = await http.put<Evento>(`/eventos/${id}`, payload)
    return data
  },
  async excluir(id: number): Promise<void> {
    await http.delete(`/eventos/${id}`)
  },
  async fechar(id: number): Promise<Evento> {
    const { data } = await http.patch<Evento>(`/eventos/${id}/fechar`)
    return data
  },
  async reabrir(id: number): Promise<Evento> {
    const { data } = await http.patch<Evento>(`/eventos/${id}/reabrir`)
    return data
  },
  async cancelar(id: number): Promise<Evento> {
    const { data } = await http.patch<Evento>(`/eventos/${id}/cancelar`)
    return data
  }
}

export const inscricoesApi = {
  async listar(): Promise<Inscricao[]> {
    const { data } = await http.get<Inscricao[]>('/inscricoes')
    return data
  },
  async criar(payload: InscricaoRequest): Promise<Inscricao> {
    const { data } = await http.post<Inscricao>('/inscricoes', payload)
    return data
  },
  async cancelar(id: number): Promise<Inscricao> {
    const { data } = await http.patch<Inscricao>(`/inscricoes/${id}/cancelar`)
    return data
  }
}

export const dashboardApi = {
  async obter(): Promise<Dashboard> {
    const { data } = await http.get<Dashboard>('/dashboard')
    return data
  }
}
