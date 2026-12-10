import type { FiltrosRankingComunidades } from './types'

export interface FiltrosRankingProps {
  filtros: FiltrosRankingComunidades
  alCambiar: (filtros: FiltrosRankingComunidades) => void
  total: number | null
}

export function FiltrosRanking(_props: FiltrosRankingProps) {
  return null
}
