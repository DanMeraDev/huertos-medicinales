import { apiGet } from '../../api/client'

export type TipoHuertoPublico = 'BASICO' | 'INTEGRAL'

export type DisenoPrincipalPublico = 'EN_TIERRA' | 'VERTICAL' | 'COLGANTE' | 'EN_PISO'

export interface DirectorioComunidadResponse {
  id: number
  nombre: string
  nombreResponsable: string
  telefonoContacto: string
  correoContacto: string
  totalMiembros: number
  provincia: string
  parroquia: string
  direccion: string
  latitud: number | null
  longitud: number | null
  altitudMsnm: number | null
  tipoHuerto: TipoHuertoPublico | null
  disenoPrincipal: DisenoPrincipalPublico | null
  tipoCerca: string | null
  totalMediosGaleria: number
}

export interface MedioGaleriaPublica {
  id: number
  tipo: 'FOTO' | 'YOUTUBE'
  rutaFoto: string | null
  youtubeVideoId: string | null
  descripcion: string | null
  orden: number
  creadoEn: string
}

export function obtenerDirectorioComunidades(): Promise<DirectorioComunidadResponse[]> {
  return apiGet<DirectorioComunidadResponse[]>('/publico/comunidades')
}

export function obtenerGaleriaPublicaComunidad(comunidadId: number): Promise<MedioGaleriaPublica[]> {
  return apiGet<MedioGaleriaPublica[]>(`/publico/comunidades/${comunidadId}/galeria`)
}
