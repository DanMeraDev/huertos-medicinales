import { useId, useRef } from 'react'
import { Boton } from '../../components/Boton'
import '../../components/CampoTexto.css'
import './FiltrosInventario.css'

const LONGITUD_MAXIMA_BUSQUEDA = 100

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

export function FiltrosInventario({
  opcionesCategoria,
  categoria,
  onCambiarCategoria,
  texto,
  onCambiarTexto,
  mostrando,
  total,
  onLimpiar,
  etiquetaBusqueda,
}: FiltrosInventarioProps) {
  const id = useId()
  const idCategoria = `${id}-categoria`
  const idBusqueda = `${id}-busqueda`
  const campoBusqueda = useRef<HTMLInputElement>(null)

  function limpiarBusqueda() {
    onCambiarTexto('')
    campoBusqueda.current?.focus()
  }

  return (
    <div className="filtros-inventario">
      <div className="filtros-inventario-controles">
        <div className="filtros-inventario-grupo">
          <span id={idCategoria} className="campo-etiqueta">
            Categoría
          </span>
          <div role="radiogroup" aria-labelledby={idCategoria} className="filtros-inventario-categorias">
            {opcionesCategoria.map((opcion) => (
              <label key={opcion.valor} className="filtros-inventario-opcion">
                <input
                  type="radio"
                  name={idCategoria}
                  value={opcion.valor}
                  checked={opcion.valor === categoria}
                  onChange={() => onCambiarCategoria(opcion.valor)}
                />
                {opcion.etiqueta}
              </label>
            ))}
          </div>
        </div>

        <div className="campo filtros-inventario-busqueda">
          <label htmlFor={idBusqueda} className="campo-etiqueta">
            Buscar por nombre
          </label>
          <div className="filtros-inventario-buscador">
            <svg
              className="filtros-inventario-lupa"
              viewBox="0 0 24 24"
              width="20"
              height="20"
              fill="none"
              stroke="currentColor"
              strokeWidth="2"
              aria-hidden="true"
            >
              <circle cx="11" cy="11" r="7" />
              <line x1="16.5" y1="16.5" x2="21" y2="21" strokeLinecap="round" />
            </svg>
            <input
              ref={campoBusqueda}
              id={idBusqueda}
              type="text"
              className="campo-control filtros-inventario-campo"
              aria-label={etiquetaBusqueda}
              maxLength={LONGITUD_MAXIMA_BUSQUEDA}
              autoComplete="off"
              value={texto}
              onChange={(evento) => onCambiarTexto(evento.target.value)}
            />
            {texto && (
              <button
                type="button"
                className="filtros-inventario-limpiar-busqueda"
                aria-label="Limpiar búsqueda"
                onClick={limpiarBusqueda}
              >
                <svg
                  viewBox="0 0 24 24"
                  width="18"
                  height="18"
                  fill="none"
                  stroke="currentColor"
                  strokeWidth="2"
                  aria-hidden="true"
                >
                  <line x1="6" y1="6" x2="18" y2="18" strokeLinecap="round" />
                  <line x1="18" y1="6" x2="6" y2="18" strokeLinecap="round" />
                </svg>
              </button>
            )}
          </div>
        </div>
      </div>

      <div className="filtros-inventario-pie">
        <p aria-live="polite" className="filtros-inventario-contador">
          {`Mostrando ${mostrando} de ${total}`}
        </p>
        <Boton variante="secundario" onClick={onLimpiar}>
          Limpiar filtros
        </Boton>
      </div>
    </div>
  )
}
