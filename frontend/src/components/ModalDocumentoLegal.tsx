import {
  useEffect,
  useEffectEvent,
  useId,
  useRef,
  useSyncExternalStore,
  type MouseEvent,
} from 'react'
import { Boton } from './Boton'
import { BottomSheet } from './BottomSheet'
import { DOCUMENTOS_LEGALES, type DocumentoLegal, type TipoDocumentoLegal } from './documentosLegales'
import './ModalDocumentoLegal.css'

export type { TipoDocumentoLegal } from './documentosLegales'

export interface ModalDocumentoLegalProps {
  abierto: boolean
  tipoDocumento: TipoDocumentoLegal | null
  alCerrar: () => void
}

function suscribirPantallaMovil(alCambiar: () => void): () => void {
  if (typeof window === 'undefined' || typeof window.matchMedia !== 'function') {
    return () => {}
  }
  const consulta = window.matchMedia('(max-width: 767px)')
  consulta.addEventListener('change', alCambiar)
  return () => consulta.removeEventListener('change', alCambiar)
}

function esPantallaMovil(): boolean {
  if (typeof window === 'undefined' || typeof window.matchMedia !== 'function') {
    return false
  }
  return window.matchMedia('(max-width: 767px)').matches
}

function ContenidoDocumento({ documento }: { documento: DocumentoLegal }) {
  return (
    <div className="modal-documento-contenido">
      <p className="modal-documento-vigencia">{documento.vigencia}</p>
      {documento.introduccion && <p className="modal-documento-intro">{documento.introduccion}</p>}
      {documento.secciones.map((seccion) => (
        <section key={seccion.subtitulo} className="modal-documento-seccion">
          <h3 className="modal-documento-subtitulo">{seccion.subtitulo}</h3>
          {seccion.parrafos?.map((parrafo) => (
            <p key={parrafo} className="modal-documento-parrafo">
              {parrafo}
            </p>
          ))}
          {seccion.elementos && (
            <ul className="modal-documento-lista">
              {seccion.elementos.map((elemento) => (
                <li key={elemento}>{elemento}</li>
              ))}
            </ul>
          )}
          {seccion.parrafosFinales?.map((parrafo) => (
            <p key={parrafo} className="modal-documento-parrafo">
              {parrafo}
            </p>
          ))}
        </section>
      ))}
      {documento.pieContacto && <p className="modal-documento-contacto">{documento.pieContacto}</p>}
    </div>
  )
}

export function ModalDocumentoLegal({
  abierto,
  tipoDocumento,
  alCerrar,
}: ModalDocumentoLegalProps) {
  const idTitulo = useId()
  const panelRef = useRef<HTMLDivElement>(null)
  const enMovil = useSyncExternalStore(suscribirPantallaMovil, esPantallaMovil, () => false)

  const alPresionarTecla = useEffectEvent((evento: KeyboardEvent) => {
    if (evento.key === 'Escape') {
      alCerrar()
      return
    }
    if (evento.key !== 'Tab' || !panelRef.current) {
      return
    }
    const enfocables = Array.from(
      panelRef.current.querySelectorAll<HTMLElement>(
        'button:not([disabled]), [href], [tabindex]:not([tabindex="-1"])',
      ),
    )
    if (enfocables.length === 0) {
      evento.preventDefault()
      panelRef.current.focus()
      return
    }
    const primero = enfocables[0]
    const ultimo = enfocables[enfocables.length - 1]
    if (evento.shiftKey && (document.activeElement === primero || document.activeElement === panelRef.current)) {
      evento.preventDefault()
      ultimo.focus()
    } else if (!evento.shiftKey && document.activeElement === ultimo) {
      evento.preventDefault()
      primero.focus()
    }
  })

  useEffect(() => {
    if (!abierto || !tipoDocumento || enMovil) {
      return
    }
    const enfocadoAntes = document.activeElement
    const desplazamientoAntes = document.body.style.overflow
    document.body.style.overflow = 'hidden'
    panelRef.current?.focus()
    function manejarTeclado(evento: KeyboardEvent) {
      alPresionarTecla(evento)
    }
    document.addEventListener('keydown', manejarTeclado)
    return () => {
      document.removeEventListener('keydown', manejarTeclado)
      document.body.style.overflow = desplazamientoAntes
      if (enfocadoAntes instanceof HTMLElement) {
        enfocadoAntes.focus()
      }
    }
  }, [abierto, tipoDocumento, enMovil])

  if (!abierto || !tipoDocumento) {
    return null
  }

  const documento = DOCUMENTOS_LEGALES[tipoDocumento]

  if (enMovil) {
    return (
      <BottomSheet
        abierto={abierto}
        titulo={documento.titulo}
        alCerrar={alCerrar}
        pie={
          <Boton variante="secundario" onClick={alCerrar}>
            Cerrar
          </Boton>
        }
      >
        <ContenidoDocumento documento={documento} />
      </BottomSheet>
    )
  }

  function cerrarAlTocarFondo(evento: MouseEvent<HTMLDivElement>) {
    if (evento.target === evento.currentTarget) {
      alCerrar()
    }
  }

  return (
    <div className="modal-documento-fondo" onClick={cerrarAlTocarFondo}>
      <div
        ref={panelRef}
        role="dialog"
        aria-modal="true"
        aria-labelledby={idTitulo}
        tabIndex={-1}
        className="modal-documento"
      >
        <h2 id={idTitulo} className="modal-documento-titulo">
          {documento.titulo}
        </h2>
        <div className="modal-documento-cuerpo" tabIndex={0}>
          <ContenidoDocumento documento={documento} />
        </div>
        <div className="modal-documento-acciones">
          <Boton variante="secundario" onClick={alCerrar}>
            Cerrar
          </Boton>
        </div>
      </div>
    </div>
  )
}
