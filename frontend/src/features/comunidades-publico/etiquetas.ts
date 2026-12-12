import type { DisenoPrincipalPublico, TipoHuertoPublico } from './comunidadesPublicoApi'

const ETIQUETAS_TIPO_HUERTO: Record<TipoHuertoPublico, string> = {
  BASICO: 'Básico',
  INTEGRAL: 'Integral',
}

const ETIQUETAS_DISENO_PRINCIPAL: Record<DisenoPrincipalPublico, string> = {
  EN_TIERRA: 'En tierra',
  VERTICAL: 'Vertical',
  COLGANTE: 'Colgante',
  EN_PISO: 'En piso',
}

const ETIQUETAS_TIPO_CERCA: Record<string, string> = {
  CERCA_VIVA: 'Cerca viva',
  MATERIAL_NATURAL: 'Material natural',
  MATERIAL_RECICLADO: 'Material reciclado',
  MATERIAL_METALICO: 'Material metálico',
  CONVENCIONAL: 'Convencional',
}

export function etiquetaTipoHuerto(valor: TipoHuertoPublico | null): string {
  return valor ? ETIQUETAS_TIPO_HUERTO[valor] : 'No registrado'
}

export function etiquetaDisenoPrincipal(valor: DisenoPrincipalPublico | null): string {
  return valor ? ETIQUETAS_DISENO_PRINCIPAL[valor] : 'No registrado'
}

export function etiquetaTipoCerca(valor: string | null): string | null {
  if (!valor) return null
  return ETIQUETAS_TIPO_CERCA[valor] ?? valor
}
