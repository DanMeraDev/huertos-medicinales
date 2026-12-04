import type { UnidadAbono } from './types'

const SIMBOLO_UNIDAD: Record<UnidadAbono, string> = {
  KILOGRAMOS: 'kg',
  LITROS: 'L',
}

export function simboloUnidadAbono(unidad: UnidadAbono): string {
  return SIMBOLO_UNIDAD[unidad]
}

export function formatearCantidadAbono(cantidad: number, unidad: UnidadAbono): string {
  const numero = Number(cantidad.toFixed(2))
  return `${numero} ${SIMBOLO_UNIDAD[unidad]}`
}

export function leerCantidadDecimal(texto: string): number | null {
  const limpio = texto.trim().replace(',', '.')
  if (!limpio) return null
  const numero = Number(limpio)
  return Number.isFinite(numero) ? numero : null
}
