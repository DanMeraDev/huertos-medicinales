import { apiGet } from '../../api/client'

export interface ReferenciaBibliograficaResponse {
  referenciaApa: string
  totalPlantas: number
  totalSaberes: number
  usadoEnCalendarioLunar: boolean
  detalleUso: string
}

export function listarReferenciasBibliograficas(): Promise<ReferenciaBibliograficaResponse[]> {
  return apiGet<ReferenciaBibliograficaResponse[]>('/publico/referencias')
}