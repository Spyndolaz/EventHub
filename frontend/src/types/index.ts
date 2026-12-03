export type StatusEvento = 'ABERTO' | 'FECHADO' | 'CANCELADO'
export type MotivoFechamento = 'MANUAL' | 'LOTACAO'
export type StatusInscricao = 'ATIVA' | 'CANCELADA'

export interface CategoriaResumo {
  id: number
  nome: string
}

export interface LocalResumo {
  id: number
  nome: string
  cidade: string
  endereco: string
  capacidadeMaxima: number
}

export interface Categoria {
  id: number
  nome: string
  descricao: string | null
}

export interface CategoriaRequest {
  nome: string
  descricao?: string | null
}

export interface Local {
  id: number
  nome: string
  cidade: string
  endereco: string
  capacidadeMaxima: number
}

export interface LocalRequest {
  nome: string
  cidade: string
  endereco: string
  capacidadeMaxima: number
}

export interface Participante {
  id: number
  nome: string
  cpf: string
  email: string
  telefone: string
}

export interface ParticipanteRequest {
  nome: string
  cpf: string
  email: string
  telefone: string
}

export interface ParticipanteResumo {
  id: number
  nome: string
  cpf: string
  email: string
}

export interface Evento {
  id: number
  nome: string
  descricao: string | null
  data: string
  horario: string
  status: StatusEvento
  motivoFechamento: MotivoFechamento | null
  categoria: CategoriaResumo
  local: LocalResumo
  limiteParticipantes: number
  inscricoesAtivas: number
  vagasRestantes: number
}

export interface EventoRequest {
  nome: string
  descricao?: string | null
  data: string
  horario: string
  limiteParticipantes: number
  categoriaId: number
  localId: number
}

export interface EventoResumo {
  id: number
  nome: string
  data: string
  horario: string
  status: StatusEvento
}

export interface Inscricao {
  id: number
  dataInscricao: string
  status: StatusInscricao
  participante: ParticipanteResumo
  evento: EventoResumo
}

export interface InscricaoRequest {
  participanteId: number
  eventoId: number
}

export interface InscricoesPorMes {
  ano: number
  mes: number
  totalInscricoes: number
  inscricoesAtivas: number
}

export interface ParticipantesPorEvento {
  idEvento: number
  nomeEvento: string
  quantidadeParticipantes: number
}

export interface Dashboard {
  totalEventos: number
  totalParticipantes: number
  totalInscricoes: number
  totalInscricoesAtivas: number
  totalInscricoesCanceladas: number
  eventosHoje: Evento[]
  eventosFuturos: Evento[]
  eventoMaisPopular: Evento | null
  categoriaMaisUtilizada: CategoriaResumo | null
  participantesPorEvento: ParticipantesPorEvento[]
  inscricoesPorMes: InscricoesPorMes[]
}

export interface LoginResponse {
  token: string
  tokenType: string
  expiresInMinutes: number
  username: string
  roles: string[]
}

export interface ApiError {
  timestamp: string
  status: number
  error: string
  message: string
  path: string
  fieldErrors?: Record<string, string> | null
}
