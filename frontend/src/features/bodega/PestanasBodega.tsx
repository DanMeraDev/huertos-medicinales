import type { ReactNode } from 'react'

export type IdPestana = 'material' | 'herramientas' | 'abonos'

export interface PestanaBodega {
  id: IdPestana
  etiqueta: string
  contenido: ReactNode
}

export interface PestanasBodegaProps {
  pestanas: PestanaBodega[]
  activa: IdPestana
  onCambiar: (id: IdPestana) => void
}

export function PestanasBodega(_props: PestanasBodegaProps) {
  return null
}
