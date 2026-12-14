import { apiGet, apiPost, type PaginaResponse } from '../../api/client'
import type {
  CategoriaForo,
  CrearHiloForoRequest,
  CrearMensajeForoRequest,
  HiloForoDetalleResponse,
  HiloForoResumenResponse,
  MensajeForoResponse,
} from './types'

export interface ParametrosListarHilosForo {
  q?: string
  categoria?: CategoriaForo | ''
  page?: number
  size?: number
}

export function listarHilosForo({
  q = '',
  categoria = '',
  page = 0,
  size = 10,
}: ParametrosListarHilosForo = {}): Promise<PaginaResponse<HiloForoResumenResponse>> {
  const params = new URLSearchParams()
  const texto = q.trim()
  if (texto) {
    params.set('q', texto)
  }
  if (categoria) {
    params.set('categoria', categoria)
  }
  params.set('page', String(page))
  params.set('size', String(size))
  return apiGet<PaginaResponse<HiloForoResumenResponse>>(`/publico/foro/hilos?${params.toString()}`)
}

export function obtenerHiloForo(id: number): Promise<HiloForoDetalleResponse> {
  return apiGet<HiloForoDetalleResponse>(`/publico/foro/hilos/${id}`)
}

export function crearHiloForo(datos: CrearHiloForoRequest): Promise<HiloForoDetalleResponse> {
  return apiPost<HiloForoDetalleResponse>('/foro/hilos', datos)
}

export function publicarRespuestaForo(
  hiloId: number,
  datos: CrearMensajeForoRequest,
): Promise<MensajeForoResponse> {
  return apiPost<MensajeForoResponse>(`/foro/hilos/${hiloId}/mensajes`, datos)
}
