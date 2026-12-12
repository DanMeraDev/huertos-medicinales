export type TipoMedioHuerto = 'FOTO' | 'YOUTUBE'

export interface MedioGaleriaHuertoResponse {
  id: number
  tipo: TipoMedioHuerto
  rutaFoto: string | null
  youtubeUrl: string | null
  youtubeVideoId: string | null
  descripcion: string | null
  orden: number
  creadoEn: string
}

export interface RegistrarVideoHuertoRequest {
  youtubeUrl: string
  descripcion?: string
}
