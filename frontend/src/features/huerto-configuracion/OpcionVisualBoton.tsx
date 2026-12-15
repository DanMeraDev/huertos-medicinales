import type { OpcionVisual } from './huertoOpciones'

export interface OpcionVisualBotonProps<T extends string> {
  opcion: OpcionVisual<T>
  activo: boolean
  alSeleccionar: (valor: T) => void
}

export function OpcionVisualBoton<T extends string>({ opcion, activo, alSeleccionar }: OpcionVisualBotonProps<T>) {
  return (
    <button
      type="button"
      aria-pressed={activo}
      className={activo ? 'huerto-chip huerto-chip-activo' : 'huerto-chip'}
      onClick={() => alSeleccionar(opcion.valor)}
    >
      <span className="huerto-chip-titulo">{opcion.etiqueta}</span>
      <span className="huerto-chip-detalle">{opcion.descripcion}</span>
    </button>
  )
}
