import type { CausaFracaso, CualidadTermica, EstadoCultivo, FaseLunar } from './siembrasApi'

export const ETIQUETA_ESTADO_CULTIVO: Record<EstadoCultivo, string> = {
  SEMBRADO: 'Sembrado',
  EN_CRECIMIENTO: 'En crecimiento',
  COSECHADO: 'Cosechado',
  PERDIDO: 'Perdido',
}

export const ETIQUETA_CAUSA_PERDIDA: Record<CausaFracaso, string> = {
  HELADA_CLIMA_EXTREMO: 'Helada o clima extremo',
  PLAGA_ENFERMEDAD: 'Plaga o enfermedad',
  SEQUIA_FALTA_RIEGO: 'Sequía o falta de riego',
  SUELO_INADECUADO: 'Suelo inadecuado',
  DANIO_EXTERNO: 'Daño externo',
  CADUCIDAD_PUDRICION: 'Caducidad o pudrición',
}

export const ETIQUETA_CUALIDAD_TERMICA: Record<CualidadTermica, string> = {
  CALIENTE: 'Caliente',
  FRIA: 'Fría',
}

export const ETIQUETA_FASE_LUNAR: Record<FaseLunar, string> = {
  YANA_KILLA_OSCURA: 'Yana (oscura)',
  WINAK_KILLA_CRECIENTE: 'Wiñak (creciente)',
  PURA_KILLA_LLENA: 'Pura (llena)',
  WANUK_KILLA_MENGUANTE: 'Wañuk (menguante)',
}

export function formatearFechaSiembra(fecha: string): string {
  const partes = fecha.split('-')
  if (partes.length !== 3) {
    return fecha
  }
  const [anio, mes, dia] = partes
  return `${dia}/${mes}/${anio}`
}
