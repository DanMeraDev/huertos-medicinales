import { useState } from 'react'
import { Link } from 'react-router'
import { DOCUMENTOS_LEGALES, ORDEN_DOCUMENTOS_LEGALES } from './documentosLegales'
import { ModalDocumentoLegal, type TipoDocumentoLegal } from './ModalDocumentoLegal'
import './PiePaginaLegal.css'

export function PiePaginaLegal() {
  const [documentoAbierto, setDocumentoAbierto] = useState<TipoDocumentoLegal | null>(null)

  return (
    <footer className="pie-pagina-legal">
      <div className="pie-pagina-legal-contenedor">
        <p className="pie-pagina-legal-texto">© Hampi Muyu — Noctua Solutions · EPN</p>
        <nav className="pie-pagina-legal-enlaces" aria-label="Enlaces del pie de página">
          <Link to="/referencias" className="pie-pagina-legal-enlace">
            Referencias
          </Link>
          {ORDEN_DOCUMENTOS_LEGALES.map((tipo) => (
            <button
              key={tipo}
              type="button"
              className="pie-pagina-legal-enlace"
              onClick={() => setDocumentoAbierto(tipo)}
            >
              {DOCUMENTOS_LEGALES[tipo].etiquetaEnlace}
            </button>
          ))}
        </nav>
      </div>

      <ModalDocumentoLegal
        abierto={documentoAbierto !== null}
        tipoDocumento={documentoAbierto}
        alCerrar={() => setDocumentoAbierto(null)}
      />
    </footer>
  )
}
