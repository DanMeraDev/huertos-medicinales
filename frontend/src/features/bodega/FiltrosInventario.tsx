export interface OpcionCategoriaInventario {
  valor: string
  etiqueta: string
}

export interface FiltrosInventarioProps {
  opcionesCategoria: OpcionCategoriaInventario[]
  categoria: string
  onCambiarCategoria: (categoria: string) => void
  texto: string
  onCambiarTexto: (texto: string) => void
  mostrando: number
  total: number
  onLimpiar: () => void
  etiquetaBusqueda: string
}

export function FiltrosInventario(_props: FiltrosInventarioProps) {
  return null
}
