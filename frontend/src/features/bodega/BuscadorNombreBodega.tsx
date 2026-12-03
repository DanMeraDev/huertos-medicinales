export interface Opcion {
  id: number
  nombre: string
}

export interface BuscadorNombreBodegaProps<T extends Opcion> {
  etiqueta: string
  valor: string
  onCambiarTexto: (texto: string) => void
  buscar: (texto: string) => Promise<T[]>
  onElegir: (opcion: T) => void
  deshabilitado?: boolean
}

export function BuscadorNombreBodega<T extends Opcion>(_props: BuscadorNombreBodegaProps<T>) {
  return null
}
