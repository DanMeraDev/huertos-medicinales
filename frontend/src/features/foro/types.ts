export type CategoriaForo = 'CULTIVO' | 'PLANTAS_MEDICINALES' | 'SABERES_ANCESTRALES' | 'GENERAL'

export type RolAutorForo = 'USUARIO_FORO' | 'RESPONSABLE_COMUNIDAD' | 'TECNICO_MSP' | 'TECNICO_SIS'

export type EstadoModeracionForo = 'TODAS' | 'VISIBLES' | 'OCULTAS'

export type TipoPublicacionForo = 'HILO' | 'MENSAJE'

export interface HiloForoResumenResponse {
  id: number
  titulo: string
  categoria: CategoriaForo
  autorNombre: string
  autorRol: RolAutorForo
  creadoEn: string
  actualizadoEn: string
  numeroRespuestas: number
}

export interface MensajeForoResponse {
  id: number
  contenido: string
  autorNombre: string
  autorRol: RolAutorForo
  esNotaOficialMsp: boolean
  creadoEn: string
}

export interface HiloForoDetalleResponse {
  id: number
  titulo: string
  contenido: string
  categoria: CategoriaForo
  autorNombre: string
  autorRol: RolAutorForo
  creadoEn: string
  mensajes: MensajeForoResponse[]
}

export interface MensajeForoModeracionResponse extends MensajeForoResponse {
  autorId: number
  autorActivo: boolean
}

export interface HiloForoModeracionDetalleResponse
  extends Omit<HiloForoDetalleResponse, 'mensajes'> {
  autorId: number
  autorActivo: boolean
  mensajes: MensajeForoModeracionResponse[]
}

export interface PublicacionModeracionResponse {
  id: number
  tipo: TipoPublicacionForo
  hiloId: number
  tituloHilo: string
  extractoContenido: string
  autorId: number
  autorNombre: string
  autorRol: RolAutorForo
  autorActivo: boolean
  creadoEn: string
  oculto: boolean
  motivoOcultacion: string | null
  moderadoPorNombre: string | null
  moderadoEn: string | null
}

export interface CrearHiloForoRequest {
  categoria: CategoriaForo
  titulo: string
  contenido: string
}

export interface CrearMensajeForoRequest {
  contenido: string
  esNotaOficialMsp?: boolean
}

export interface MotivoModeracionRequest {
  motivo: string
}

export const ETIQUETAS_CATEGORIA_FORO: Record<CategoriaForo, string> = {
  CULTIVO: 'Cultivo',
  PLANTAS_MEDICINALES: 'Plantas medicinales',
  SABERES_ANCESTRALES: 'Saberes ancestrales',
  GENERAL: 'General',
}

export const ETIQUETAS_ROL_FORO: Record<RolAutorForo, string> = {
  USUARIO_FORO: 'Ciudadano',
  RESPONSABLE_COMUNIDAD: 'Responsable de Comunidad',
  TECNICO_MSP: 'Técnico MSP',
  TECNICO_SIS: 'Técnico SIS',
}

export const TONO_ROL_FORO: Record<RolAutorForo, 'neutro' | 'exito' | 'advertencia'> = {
  USUARIO_FORO: 'neutro',
  RESPONSABLE_COMUNIDAD: 'exito',
  TECNICO_MSP: 'advertencia',
  TECNICO_SIS: 'neutro',
}

export const AVISO_EDUCATIVO_FORO =
  'Este foro es un espacio educativo comunitario y no reemplaza la consulta médica. Ante síntomas graves, acuda al establecimiento de salud del MSP más cercano.'

export function formatearFechaForo(iso: string): string {
  const fecha = new Date(iso)
  if (Number.isNaN(fecha.getTime())) {
    return iso
  }
  return new Intl.DateTimeFormat('es-EC', {
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(fecha)
}
