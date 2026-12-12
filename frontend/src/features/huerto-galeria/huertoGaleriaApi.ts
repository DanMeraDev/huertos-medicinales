import { apiDelete, apiGet, apiPost, apiPostFormData } from '../../api/client'
import type { MedioGaleriaHuertoResponse, RegistrarVideoHuertoRequest } from './types'

export function listarMiGaleriaHuerto(): Promise<MedioGaleriaHuertoResponse[]> {
  return apiGet<MedioGaleriaHuertoResponse[]>('/huerto/galeria')
}

export function subirFotoHuerto(archivo: File, descripcion?: string): Promise<MedioGaleriaHuertoResponse> {
  const formData = new FormData()
  formData.append('archivo', archivo)
  const descripcionLimpia = descripcion?.trim()
  if (descripcionLimpia) {
    formData.append('descripcion', descripcionLimpia)
  }
  return apiPostFormData<MedioGaleriaHuertoResponse>('/huerto/galeria/fotos', formData)
}

export function registrarVideoHuerto(datos: RegistrarVideoHuertoRequest): Promise<MedioGaleriaHuertoResponse> {
  return apiPost<MedioGaleriaHuertoResponse>('/huerto/galeria/videos', datos)
}

export function eliminarMedioHuerto(id: number): Promise<void> {
  return apiDelete<void>(`/huerto/galeria/${id}`)
}
