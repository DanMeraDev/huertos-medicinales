import type { DisenoPrincipal, FuenteAgua, TipoAbono, TipoCerca, TipoSuelo } from './huertoApi'

export type PestanaMovil = 'terreno' | 'suelo' | 'cerramiento'

export interface OpcionVisual<T extends string> {
  valor: T
  etiqueta: string
  descripcion: string
}

export const PESTANAS_MOVIL: { valor: PestanaMovil; etiqueta: string }[] = [
  { valor: 'terreno', etiqueta: '1. Terreno y Área' },
  { valor: 'suelo', etiqueta: '2. Suelo y Agua' },
  { valor: 'cerramiento', etiqueta: '3. Cerramiento' },
]

export const OPCIONES_ORIENTACION = [
  { valor: 'ESTE_OESTE', etiqueta: 'Este - Oeste (máxima insolación)' },
  { valor: 'NORTE_SUR', etiqueta: 'Norte - Sur (iluminación uniforme)' },
]

export const OPCIONES_DISENO: OpcionVisual<DisenoPrincipal>[] = [
  { valor: 'EN_TIERRA', etiqueta: 'En Tierra', descripcion: 'Camas y surcos directos' },
  { valor: 'VERTICAL', etiqueta: 'Vertical', descripcion: 'Estructuras escalonadas' },
  { valor: 'COLGANTE', etiqueta: 'Colgante', descripcion: 'Macetas aéreas optimizadas' },
  { valor: 'EN_PISO', etiqueta: 'En Piso', descripcion: 'Contenedores sobre superficie' },
]

export const OPCIONES_SUELO: OpcionVisual<TipoSuelo>[] = [
  { valor: 'ARCILLOSO', etiqueta: 'Arcilloso', descripcion: 'Alta retención de humedad' },
  { valor: 'LIMOSO', etiqueta: 'Limoso', descripcion: 'Fértil y de textura fina' },
  { valor: 'ARENOSO', etiqueta: 'Arenoso', descripcion: 'Drenaje rápido y aireado' },
  { valor: 'MARGOSO', etiqueta: 'Margoso', descripcion: 'Equilibrio franco ideal' },
  { valor: 'GREDOSO', etiqueta: 'Gredoso', descripcion: 'Rico en minerales calcáreos' },
  { valor: 'PANTANOSO', etiqueta: 'Pantanoso', descripcion: 'Alta materia orgánica húmeda' },
]

export const OPCIONES_AGUA: OpcionVisual<FuenteAgua>[] = [
  { valor: 'RIO', etiqueta: 'Río', descripcion: 'Cauce natural cercano' },
  { valor: 'CANAL', etiqueta: 'Canal', descripcion: 'Acequia comunitaria' },
  { valor: 'GOTEO', etiqueta: 'Goteo', descripcion: 'Riego localizado eficiente' },
  { valor: 'VERTIENTE_LLUVIA', etiqueta: 'Vertiente / Lluvia', descripcion: 'Cosecha pluvial o vertiente' },
  { valor: 'GRIFO_REPOSADO', etiqueta: 'Grifo Reposado', descripcion: 'Agua declorada en tanque' },
]

export const OPCIONES_ABONO: OpcionVisual<TipoAbono>[] = [
  { valor: 'BARBECHO', etiqueta: 'Barbecho', descripcion: 'Descanso y regeneración natural' },
  { valor: 'RESTOS_VEGETALES', etiqueta: 'Restos Vegetales', descripcion: 'Acolchado orgánico vegetal' },
  { valor: 'HOJAS_NITROGENO', etiqueta: 'Hojas Nitrógeno', descripcion: 'Hojarasca verde enriquecida' },
  { valor: 'COMPOST', etiqueta: 'Compost', descripcion: 'Humus maduro aeróbico' },
  { valor: 'PURIN_LIQUIDO', etiqueta: 'Purín Líquido', descripcion: 'Biofertilizante fermentado' },
  { valor: 'ESTIERCOL_SECADO', etiqueta: 'Estiércol Secado', descripcion: 'Abono animal curado' },
]

export const OPCIONES_CERCA: OpcionVisual<TipoCerca>[] = [
  { valor: 'CERCA_VIVA', etiqueta: 'Cerca Viva', descripcion: 'Arbustos y plantas protectoras' },
  { valor: 'MATERIAL_NATURAL', etiqueta: 'Material Natural', descripcion: 'Madera, caña guadúa o piedra' },
  { valor: 'MATERIAL_RECICLADO', etiqueta: 'Material Reciclado', descripcion: 'Reutilización comunitaria' },
  { valor: 'MATERIAL_METALICO', etiqueta: 'Material Metálico', descripcion: 'Malla o cerramiento metálico' },
  { valor: 'CONVENCIONAL', etiqueta: 'Convencional', descripcion: 'Postes y alambre tradicional' },
]

const ETIQUETA_TIPO_HUERTO: Record<string, string> = {
  BASICO: 'Básico',
  INTERMEDIO: 'Intermedio',
  AVANZADO: 'Avanzado',
  MODELO: 'Modelo',
}

export function formatearTipoHuerto(tipoHuerto: string): string {
  return ETIQUETA_TIPO_HUERTO[tipoHuerto] ?? tipoHuerto
}
