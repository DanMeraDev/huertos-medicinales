import { useId, useRef, type KeyboardEvent, type ReactNode } from 'react'
import './PestanasBodega.css'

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

export function PestanasBodega({ pestanas, activa, onCambiar }: PestanasBodegaProps) {
  const prefijo = useId()
  const botones = useRef<Partial<Record<IdPestana, HTMLButtonElement | null>>>({})

  const idPestana = (id: IdPestana) => `${prefijo}-pestana-${id}`
  const idPanel = (id: IdPestana) => `${prefijo}-panel-${id}`

  function irA(indice: number) {
    const destino = pestanas[(indice + pestanas.length) % pestanas.length]
    onCambiar(destino.id)
    botones.current[destino.id]?.focus()
  }

  function alPresionarTecla(evento: KeyboardEvent<HTMLButtonElement>, indice: number) {
    const destinos: Record<string, number> = {
      ArrowRight: indice + 1,
      ArrowLeft: indice - 1,
      Home: 0,
      End: pestanas.length - 1,
    }
    const destino = destinos[evento.key]
    if (destino === undefined) {
      return
    }
    evento.preventDefault()
    irA(destino)
  }

  return (
    <div className="pestanas-bodega">
      <div role="tablist" className="pestanas-bodega-lista">
        {pestanas.map((pestana, indice) => {
          const seleccionada = pestana.id === activa
          return (
            <button
              key={pestana.id}
              ref={(boton) => {
                botones.current[pestana.id] = boton
              }}
              type="button"
              role="tab"
              id={idPestana(pestana.id)}
              aria-selected={seleccionada}
              aria-controls={idPanel(pestana.id)}
              tabIndex={seleccionada ? 0 : -1}
              className="pestanas-bodega-pestana"
              onClick={() => onCambiar(pestana.id)}
              onKeyDown={(evento) => alPresionarTecla(evento, indice)}
            >
              {pestana.etiqueta}
            </button>
          )
        })}
      </div>
      {pestanas.map((pestana) => (
        <div
          key={pestana.id}
          role="tabpanel"
          id={idPanel(pestana.id)}
          aria-labelledby={idPestana(pestana.id)}
          hidden={pestana.id !== activa}
          className="pestanas-bodega-panel"
        >
          {pestana.id === activa && pestana.contenido}
        </div>
      ))}
    </div>
  )
}
