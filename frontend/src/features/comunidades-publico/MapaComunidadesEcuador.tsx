import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import { useEffect, useMemo, useRef, useState } from 'react'
import { Boton } from '../../components/Boton'
import { Selector, type OpcionSelector } from '../../components/Selector'
import type { DirectorioComunidadResponse } from './comunidadesPublicoApi'
import {
  CENTRO_ECUADOR,
  LIMITES_ECUADOR,
  ZOOM_ECUADOR,
  ZOOM_MINIMO_ECUADOR,
  tieneCoordenadasEnEcuador,
} from './coordenadasEcuador'
import './MapaComunidadesEcuador.css'

export interface MapaComunidadesEcuadorProps {
  comunidades: DirectorioComunidadResponse[]
  comunidadesFiltradas: DirectorioComunidadResponse[]
  provincia: string
  tipoHuerto: string
  alCambiarProvincia: (provincia: string) => void
  alCambiarTipoHuerto: (tipo: string) => void
  alLimpiarFiltros: () => void
  alSeleccionarComunidad: (comunidad: DirectorioComunidadResponse) => void
}

const OPCIONES_TIPO_HUERTO: OpcionSelector[] = [
  { valor: 'TODOS', etiqueta: 'Todos' },
  { valor: 'BASICO', etiqueta: 'Básico' },
  { valor: 'INTEGRAL', etiqueta: 'Integral' },
]

const ICONO_BOMBITA = L.divIcon({
  className: 'mapa-ecuador-bombita',
  html: '<span aria-hidden="true"></span>',
  iconSize: [28, 28],
})

export function MapaComunidadesEcuador({
  comunidades,
  comunidadesFiltradas,
  provincia,
  tipoHuerto,
  alCambiarProvincia,
  alCambiarTipoHuerto,
  alLimpiarFiltros,
  alSeleccionarComunidad,
}: MapaComunidadesEcuadorProps) {
  const contenedorRef = useRef<HTMLDivElement>(null)
  const mapaRef = useRef<L.Map | null>(null)
  const capaMarcadoresRef = useRef<L.LayerGroup | null>(null)
  const alSeleccionarRef = useRef(alSeleccionarComunidad)
  const [errorTeselas, setErrorTeselas] = useState(false)

  useEffect(() => {
    alSeleccionarRef.current = alSeleccionarComunidad
  }, [alSeleccionarComunidad])

  const opcionesProvincia = useMemo<OpcionSelector[]>(() => {
    const unicas = Array.from(new Set(comunidades.map((c) => c.provincia).filter(Boolean))).sort((a, b) =>
      a.localeCompare(b, 'es'),
    )
    return [{ valor: 'TODAS', etiqueta: 'Todas las provincias' }, ...unicas.map((p) => ({ valor: p, etiqueta: p }))]
  }, [comunidades])

  useEffect(() => {
    if (!contenedorRef.current) return

    const mapa = L.map(contenedorRef.current, {
      center: CENTRO_ECUADOR,
      zoom: ZOOM_ECUADOR,
      minZoom: ZOOM_MINIMO_ECUADOR,
      maxBounds: LIMITES_ECUADOR,
      maxBoundsViscosity: 1,
    })

    const capaTeselas = L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution: '&copy; OpenStreetMap',
    })

    capaTeselas.on('tileerror', () => setErrorTeselas(true))
    capaTeselas.on('load', () => setErrorTeselas(false))
    capaTeselas.addTo(mapa)

    const capaMarcadores = L.layerGroup().addTo(mapa)
    mapaRef.current = mapa
    capaMarcadoresRef.current = capaMarcadores

    return () => {
      mapa.remove()
      mapaRef.current = null
      capaMarcadoresRef.current = null
    }
  }, [])

  useEffect(() => {
    const capa = capaMarcadoresRef.current
    if (!capa) return

    capa.clearLayers()

    comunidadesFiltradas.forEach((comunidad) => {
      if (!tieneCoordenadasEnEcuador(comunidad.latitud, comunidad.longitud)) {
        return
      }
      const marcador = L.marker([comunidad.latitud, comunidad.longitud!], {
        icon: ICONO_BOMBITA,
        title: comunidad.nombre,
        alt: comunidad.nombre,
        keyboard: true,
      })
      marcador.bindTooltip(comunidad.nombre)
      marcador.on('click', () => alSeleccionarRef.current(comunidad))
      marcador.addTo(capa)
      const elemento = marcador.getElement()
      if (elemento) {
        elemento.setAttribute('aria-label', comunidad.nombre)
        elemento.setAttribute('role', 'button')
        elemento.addEventListener('keydown', (evento) => {
          if (evento.key === 'Enter' || evento.key === ' ') {
            evento.preventDefault()
            alSeleccionarRef.current(comunidad)
          }
        })
      }
    })
  }, [comunidadesFiltradas])

  const hayFiltrosActivos = provincia !== 'TODAS' || tipoHuerto !== 'TODOS'

  return (
    <section className="mapa-ecuador-seccion" aria-label="Mapa interactivo de huertos en Ecuador">
      <div className="mapa-ecuador-filtros">
        <Selector
          etiqueta="Provincia"
          opciones={opcionesProvincia}
          valor={provincia}
          alCambiar={alCambiarProvincia}
        />
        <Selector
          etiqueta="Tipo de huerto"
          opciones={OPCIONES_TIPO_HUERTO}
          valor={tipoHuerto}
          alCambiar={alCambiarTipoHuerto}
        />
      </div>

      <div className="mapa-ecuador-estado-barra">
        <p className="mapa-ecuador-contador" aria-live="polite">
          Mostrando {comunidadesFiltradas.length} de {comunidades.length} huertos
        </p>
        {hayFiltrosActivos && (
          <Boton variante="secundario" onClick={alLimpiarFiltros}>
            Limpiar filtros
          </Boton>
        )}
      </div>

      {comunidadesFiltradas.length === 0 && (
        <div role="status" className="mapa-ecuador-aviso">
          <span>No se encontraron comunidades con los filtros seleccionados</span>
          <Boton variante="secundario" onClick={alLimpiarFiltros}>
            Limpiar filtros
          </Boton>
        </div>
      )}

      <div className="mapa-ecuador-contenedor-mapa">
        {errorTeselas && (
          <p role="status" className="mapa-ecuador-error-teselas">
            No se pudo cargar el mapa. Puedes ver las comunidades en el listado.
          </p>
        )}
        <div
          ref={contenedorRef}
          className="mapa-ecuador-lienzo"
          role="application"
          aria-label="Mapa interactivo de huertos comunitarios del Ecuador"
        />
      </div>
    </section>
  )
}
