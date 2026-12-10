import { apiGet } from '../../api/client'
import type { FiltrosRankingComunidades, RankingComunidad, RankingMiembro } from './types'

export function obtenerRankingComunidades(filtros: FiltrosRankingComunidades = {}): Promise<RankingComunidad[]> {
  const parametros = new URLSearchParams()
  if (filtros.tipoHuerto) {
    parametros.set('tipoHuerto', filtros.tipoHuerto)
  }
  if (filtros.disenoPrincipal) {
    parametros.set('disenoPrincipal', filtros.disenoPrincipal)
  }
  const consulta = parametros.toString()
  return apiGet<RankingComunidad[]>(`/publico/ranking/comunidades${consulta ? `?${consulta}` : ''}`)
}

export function obtenerRankingMiembros(): Promise<RankingMiembro[]> {
  return apiGet<RankingMiembro[]>('/publico/ranking/miembros')
}
