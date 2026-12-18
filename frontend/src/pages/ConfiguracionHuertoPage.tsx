import { useId, useRef, type KeyboardEvent, type ReactNode } from 'react'
import { useSearchParams } from 'react-router'
import { ConsejoKinti } from '../components/ConsejoKinti'
import { ConfiguracionHuertoView } from '../features/huerto-configuracion/ConfiguracionHuertoView'
import { GaleriaHuertoView } from '../features/huerto-galeria/GaleriaHuertoView'
import './ConfiguracionHuertoPage.css'

type SeccionConfiguracion = 'configuracion' | 'multimedia'

interface PestanaConfiguracion {
  id: SeccionConfiguracion
  etiqueta: string
  contenido: ReactNode
}

export function ConfiguracionHuertoPage() {
  const [parametros, setParametros] = useSearchParams()
  const prefijo = useId()
  const botones = useRef<Partial<Record<SeccionConfiguracion, HTMLButtonElement | null>>>({})

  const activa: SeccionConfiguracion =
    parametros.get('seccion') === 'multimedia' ? 'multimedia' : 'configuracion'

  const pestanas: PestanaConfiguracion[] = [
    {
      id: 'configuracion',
      etiqueta: 'Configuración del huerto',
      contenido: <ConfiguracionHuertoView />,
    },
    {
      id: 'multimedia',
      etiqueta: 'Multimedia del huerto',
      contenido: <GaleriaHuertoView />,
    },
  ]

  function cambiarSeccion(id: SeccionConfiguracion) {
    if (id === 'multimedia') {
      setParametros({ seccion: 'multimedia' })
    } else {
      setParametros({})
    }
  }

  function irA(indice: number) {
    const destino = pestanas[(indice + pestanas.length) % pestanas.length]
    cambiarSeccion(destino.id)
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
    if (destino === undefined) return
    evento.preventDefault()
    irA(destino)
  }

  const idPestana = (id: SeccionConfiguracion) => `${prefijo}-pestana-${id}`
  const idPanel = (id: SeccionConfiguracion) => `${prefijo}-panel-${id}`

  return (
    <>
      <ConsejoKinti
        variante="dia"
        mensaje="Registra bien la altitud y el área de tu huerto: con ellas sabremos qué plantas crecen mejor allí."
      />
      <div className="pestanas-configuracion-huerto">
        <div role="tablist" aria-label="Secciones de configuración del huerto" className="pestanas-configuracion-lista">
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
                className="pestanas-configuracion-pestana"
                onClick={() => cambiarSeccion(pestana.id)}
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
            className="pestanas-configuracion-panel"
          >
            {pestana.id === activa && pestana.contenido}
          </div>
        ))}
      </div>
    </>
  )
}
