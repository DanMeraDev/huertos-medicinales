import type { NivelMiembro } from '../miembros/miembrosApi'

export type TipoOrganizacion = 'INDIVIDUAL' | 'FAMILIA' | 'CONDOMINIO' | 'BARRIO' | 'COMITE_LOCAL'

export type TipoHuerto = 'BASICO' | 'INTEGRAL'

export type DisenoPrincipal = 'EN_TIERRA' | 'VERTICAL' | 'COLGANTE' | 'EN_PISO'

export interface RankingComunidad {
  posicion: number
  comunidadId: number
  nombreComunidad: string
  tipoOrganizacion: TipoOrganizacion
  provincia: string
  parroquia: string
  puntosComunidad: number
  miembrosActivos: number
  puntajeNormalizado: number
  tipoHuerto: TipoHuerto | null
  disenoPrincipal: DisenoPrincipal | null
}

export interface FiltrosRankingComunidades {
  tipoHuerto?: TipoHuerto
  disenoPrincipal?: DisenoPrincipal
}

export interface RankingMiembro {
  posicion: number
  miembroId: number
  nombres: string
  apellidos: string
  nivel: NivelMiembro
  puntosTotales: number
  totalInsignias: number
}

export const ETIQUETAS_TIPO_ORGANIZACION: Record<TipoOrganizacion, string> = {
  INDIVIDUAL: 'Individual',
  FAMILIA: 'Familiar',
  CONDOMINIO: 'Condominio',
  BARRIO: 'Barrio',
  COMITE_LOCAL: 'Comité Local',
}

export const ETIQUETAS_TIPO_HUERTO: Record<TipoHuerto, string> = {
  BASICO: 'Básico',
  INTEGRAL: 'Integral',
}

export const ETIQUETAS_DISENO_PRINCIPAL: Record<DisenoPrincipal, string> = {
  EN_TIERRA: 'En tierra',
  VERTICAL: 'Vertical',
  COLGANTE: 'Colgante',
  EN_PISO: 'En piso',
}

export const ETIQUETAS_NIVEL_MIEMBRO: Record<NivelMiembro, string> = {
  APRENDIZ: 'Aprendiz',
  OFICIAL: 'Oficial',
  MAESTRO: 'Maestro',
}

export const TONO_NIVEL_MIEMBRO: Record<NivelMiembro, 'neutro' | 'exito' | 'advertencia'> = {
  APRENDIZ: 'neutro',
  OFICIAL: 'advertencia',
  MAESTRO: 'exito',
}

