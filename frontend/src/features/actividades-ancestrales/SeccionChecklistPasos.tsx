import { useEffect, useEffectEvent, useState, type Ref } from 'react'
import {
  obtenerPasosChecklistSaber,
  type PasoChecklistDto,
  type RespuestaPasoChecklistDto,
} from './actividadesAncestralesApi'
import './SeccionChecklistPasos.css'

export interface SeccionChecklistPasosProps {
  saberId: number | null
  alCambiar: (respuestas: RespuestaPasoChecklistDto[]) => void
  ref?: Ref<HTMLElement>
}

export function SeccionChecklistPasos({ saberId, alCambiar, ref }: SeccionChecklistPasosProps) {
  const [estado, setEstado] = useState<{
    saberId: number | null
    pasos: PasoChecklistDto[]
    respuestas: RespuestaPasoChecklistDto[]
  }>({ saberId: null, pasos: [], respuestas: [] })
  const publicarRespuestas = useEffectEvent((siguientes: RespuestaPasoChecklistDto[]) => {
    alCambiar(siguientes)
  })

  useEffect(() => {
    publicarRespuestas([])

    if (saberId === null) {
      return
    }

    let vigente = true

    obtenerPasosChecklistSaber(saberId)
      .then((lista) => {
        if (!vigente) return
        const nuevas = lista.map((paso) => ({
          pasoId: paso.id,
          realizado: false,
          observacion: null,
        }))
        setEstado({ saberId, pasos: lista, respuestas: nuevas })
        publicarRespuestas(nuevas)
      })
      .catch(() => {
        if (!vigente) return
        setEstado({ saberId, pasos: [], respuestas: [] })
      })

    return () => {
      vigente = false
    }
  }, [saberId])

  const pasos = estado.saberId === saberId ? estado.pasos : []
  const respuestas = estado.saberId === saberId ? estado.respuestas : []

  if (pasos.length === 0) return null

  function responder(indice: number, siguiente: RespuestaPasoChecklistDto) {
    const nuevas = respuestas.map((respuesta, posicion) =>
      posicion === indice ? siguiente : respuesta,
    )
    setEstado({ saberId, pasos, respuestas: nuevas })
    alCambiar(nuevas)
  }

  return (
    <section
      className="checklist-pasos"
      aria-label="Pasos recomendados por el MSP"
      tabIndex={-1}
      ref={ref}
    >
      <h3 className="checklist-pasos-titulo">Pasos recomendados por el MSP</h3>
      <p className="checklist-pasos-ayuda">
        Marca los pasos que tu comunidad realizó. Puedes enviar aunque falte alguno.
      </p>

      <ol className="checklist-pasos-lista">
        {pasos.map((paso, indice) => {
          const respuesta = respuestas[indice]
          if (!respuesta) return null

          const idDescripcion = `checklist-descripcion-${paso.id}`
          const idObservacion = `checklist-observacion-${paso.id}`

          return (
            <li key={paso.id} className="checklist-paso">
              <p id={idDescripcion} className="checklist-paso-descripcion">
                {paso.descripcion}
              </p>

              <label className="checklist-paso-marca">
                <input
                  type="checkbox"
                  checked={respuesta.realizado}
                  aria-describedby={idDescripcion}
                  onChange={(evento) =>
                    responder(indice, {
                      pasoId: paso.id,
                      realizado: evento.target.checked,
                      observacion: evento.target.checked ? null : respuesta.observacion,
                    })
                  }
                />
                Lo realizamos
              </label>

              {!respuesta.realizado && (
                <div className="campo">
                  <label className="campo-etiqueta" htmlFor={idObservacion}>
                    ¿Por qué no se realizó?
                  </label>
                  <input
                    id={idObservacion}
                    className="campo-control"
                    type="text"
                    maxLength={300}
                    aria-describedby={idDescripcion}
                    value={respuesta.observacion ?? ''}
                    placeholder="Opcional: cuenta qué impidió realizar este paso"
                    onChange={(evento) =>
                      responder(indice, {
                        pasoId: paso.id,
                        realizado: false,
                        observacion: evento.target.value || null,
                      })
                    }
                  />
                </div>
              )}
            </li>
          )
        })}
      </ol>

      <p className="checklist-pasos-fuente">
        Fuente: MSP (2017). Implementación de huertos medicinales en los establecimientos de salud del
        primer nivel de atención. Lineamientos.
      </p>
    </section>
  )
}
