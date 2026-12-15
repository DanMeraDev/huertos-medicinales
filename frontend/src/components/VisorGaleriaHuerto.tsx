import { useEffect, useEffectEvent, useState } from 'react'
import { urlFoto } from '../api/fotos'
import { Boton } from './Boton'
import { KintiGuia } from './KintiGuia'
import './VisorGaleriaHuerto.css'

export interface MedioGaleriaItem {
  id: number
  tipo: 'FOTO' | 'YOUTUBE'
  rutaFoto: string | null
  youtubeVideoId: string | null
  descripcion: string | null
  orden: number
}

export interface VisorGaleriaHuertoProps {
  items: MedioGaleriaItem[]
  indiceInicial?: number
  alCerrar?: () => void
}

function normalizarIndice(indice: number, total: number): number {
  if (total <= 0) return 0
  return ((indice % total) + total) % total
}

export function VisorGaleriaHuerto({ items, indiceInicial = 0, alCerrar }: VisorGaleriaHuertoProps) {
  const [indice, setIndice] = useState(() => normalizarIndice(indiceInicial, items.length))
  const [erroresCarga, setErroresCarga] = useState<Record<number, boolean>>({})

  const total = items.length
  const indiceActual = normalizarIndice(indice, total)
  const itemActual = total > 0 ? items[indiceActual] : null

  function irAnterior() {
    if (total <= 1) return
    setIndice((actual) => normalizarIndice(actual - 1, total))
  }

  function irSiguiente() {
    if (total <= 1) return
    setIndice((actual) => normalizarIndice(actual + 1, total))
  }

  const alPresionarTecla = useEffectEvent((evento: KeyboardEvent) => {
    if (evento.defaultPrevented || total <= 1) return
    const destino = evento.target
    if (
      destino instanceof HTMLElement &&
      (destino.tagName === 'INPUT' ||
        destino.tagName === 'TEXTAREA' ||
        destino.tagName === 'SELECT' ||
        destino.isContentEditable)
    ) {
      return
    }
    if (evento.key === 'ArrowLeft') {
      evento.preventDefault()
      irAnterior()
    } else if (evento.key === 'ArrowRight') {
      evento.preventDefault()
      irSiguiente()
    }
  })

  useEffect(() => {
    if (total <= 1) return
    function escucharTecla(evento: KeyboardEvent) {
      alPresionarTecla(evento)
    }
    window.addEventListener('keydown', escucharTecla)
    return () => window.removeEventListener('keydown', escucharTecla)
  }, [total])

  function renderizarContenido() {
    if (!itemActual) {
      return (
        <div className="visor-galeria-vacio">
          <KintiGuia variante="alerta" tamano="md" />
          <p>Este contenido no está disponible en este momento :(</p>
        </div>
      )
    }

    if (itemActual.tipo === 'FOTO') {
      const src = urlFoto(itemActual.rutaFoto)
      if (!src || erroresCarga[itemActual.id]) {
        return (
          <div className="visor-galeria-vacio">
            <KintiGuia variante="alerta" tamano="md" />
            <p>Este contenido no está disponible en este momento :(</p>
          </div>
        )
      }

      const textoAlt =
        itemActual.descripcion?.trim() || `Fotografía del huerto ${indiceActual + 1} de ${total}`

      return (
        <img
          src={src}
          alt={textoAlt}
          className="visor-galeria-imagen"
          onError={() => setErroresCarga((previo) => ({ ...previo, [itemActual.id]: true }))}
        />
      )
    }

    if (!itemActual.youtubeVideoId) {
      return (
        <div className="visor-galeria-vacio">
          <KintiGuia variante="alerta" tamano="md" />
          <p>Este contenido no está disponible en este momento :(</p>
        </div>
      )
    }

    const tituloVideo = itemActual.descripcion?.trim() || 'Video del huerto en YouTube'

    return (
      <div className="visor-galeria-video-contenedor">
        <div className="visor-galeria-video-marco">
          <iframe
            src={`https://www.youtube-nocookie.com/embed/${itemActual.youtubeVideoId}`}
            title={tituloVideo}
            allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
            allowFullScreen
            className="visor-galeria-iframe"
          />
        </div>
        <a
          href={`https://www.youtube.com/watch?v=${itemActual.youtubeVideoId}`}
          target="_blank"
          rel="noopener noreferrer"
          className="visor-galeria-enlace-youtube"
        >
          Ver en YouTube
        </a>
      </div>
    )
  }

  return (
    <section
      aria-label="Galería multimedia del huerto"
      className="visor-galeria-huerto"
      tabIndex={0}
    >
      <div className="visor-galeria-cabecera">
        {total > 0 && (
          <span className="visor-galeria-contador" aria-live="polite">
            {indiceActual + 1} / {total}
          </span>
        )}
        {alCerrar && (
          <Boton variante="secundario" onClick={alCerrar}>
            Cerrar
          </Boton>
        )}
      </div>

      <div className="visor-galeria-escenario">{renderizarContenido()}</div>

      {itemActual?.descripcion && (
        <p className="visor-galeria-descripcion">{itemActual.descripcion}</p>
      )}

      {total > 1 && (
        <div className="visor-galeria-controles">
          <Boton variante="secundario" onClick={irAnterior}>
            Anterior
          </Boton>
          <Boton variante="secundario" onClick={irSiguiente}>
            Siguiente
          </Boton>
        </div>
      )}
    </section>
  )
}
