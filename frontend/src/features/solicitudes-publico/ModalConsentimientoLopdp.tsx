import { useId, useState } from 'react'
import { Boton } from '../../components/Boton'
import { Modal } from '../../components/Modal'
import { ModalDocumentoLegal, type TipoDocumentoLegal } from '../../components/ModalDocumentoLegal'

interface ErroresLegales {
  aceptaTerminos?: string
  consentimientoDatos?: string
  aceptaReglasForo?: string
}

interface ModalConsentimientoLopdpProps {
  abierto: boolean
  alCancelar: () => void
  alAceptar: () => void
  errores?: ErroresLegales
}

export function ModalConsentimientoLopdp({
  abierto,
  alCancelar,
  alAceptar,
  errores,
}: ModalConsentimientoLopdpProps) {
  const idBase = useId()
  const [aceptaTerminos, setAceptaTerminos] = useState(false)
  const [consentimientoDatos, setConsentimientoDatos] = useState(false)
  const [aceptaReglasForo, setAceptaReglasForo] = useState(false)
  const [documentoLectura, setDocumentoLectura] = useState<TipoDocumentoLegal | null>(null)

  const todasMarcadas = aceptaTerminos && consentimientoDatos && aceptaReglasForo

  function reiniciar() {
    setAceptaTerminos(false)
    setConsentimientoDatos(false)
    setAceptaReglasForo(false)
    setDocumentoLectura(null)
  }

  function cancelar() {
    reiniciar()
    alCancelar()
  }

  function aceptar() {
    reiniciar()
    alAceptar()
  }

  const idTerminos = `${idBase}-terminos`
  const idLopdp = `${idBase}-lopdp`
  const idReglasForo = `${idBase}-foro`

  return (
    <>
      <Modal
        abierto={abierto}
        titulo="Aceptación legal obligatoria"
        alCancelar={cancelar}
        acciones={
          <Boton disabled={!todasMarcadas} onClick={aceptar}>
            Confirmar y enviar
          </Boton>
        }
      >
        <p className="lopdp-intro">
          Antes de enviar tu solicitud comunitaria, lee y acepta los siguientes documentos obligatorios:
        </p>

        <div className="lopdp-lista-casillas">
          <div className="lopdp-item">
            <div className="lopdp-casilla-fila">
              <input
                id={idTerminos}
                type="checkbox"
                checked={aceptaTerminos}
                onChange={(evento) => setAceptaTerminos(evento.target.checked)}
              />
              <label htmlFor={idTerminos} className="lopdp-etiqueta">
                Acepto los Términos y Condiciones de uso de Hampi Muyu
              </label>
              <button
                type="button"
                className="lopdp-leer"
                aria-label="Leer Términos y Condiciones"
                onClick={() => setDocumentoLectura('TERMINOS')}
              >
                Leer
              </button>
            </div>
            {errores?.aceptaTerminos && <p className="campo-error">{errores.aceptaTerminos}</p>}
          </div>

          <div className="lopdp-item">
            <div className="lopdp-casilla-fila">
              <input
                id={idLopdp}
                type="checkbox"
                checked={consentimientoDatos}
                onChange={(evento) => setConsentimientoDatos(evento.target.checked)}
              />
              <label htmlFor={idLopdp} className="lopdp-etiqueta">
                Autorizo el tratamiento de mis datos personales conforme a la LOPDP
              </label>
              <button
                type="button"
                className="lopdp-leer"
                aria-label="Leer Protección de Datos (LOPDP)"
                onClick={() => setDocumentoLectura('LOPDP')}
              >
                Leer
              </button>
            </div>
            {errores?.consentimientoDatos && <p className="campo-error">{errores.consentimientoDatos}</p>}
          </div>

          <div className="lopdp-item">
            <div className="lopdp-casilla-fila">
              <input
                id={idReglasForo}
                type="checkbox"
                checked={aceptaReglasForo}
                onChange={(evento) => setAceptaReglasForo(evento.target.checked)}
              />
              <label htmlFor={idReglasForo} className="lopdp-etiqueta">
                Acepto las Reglas de participación del Foro Comunitario
              </label>
              <button
                type="button"
                className="lopdp-leer"
                aria-label="Leer Reglas del Foro"
                onClick={() => setDocumentoLectura('REGLAS_FORO')}
              >
                Leer
              </button>
            </div>
            {errores?.aceptaReglasForo && <p className="campo-error">{errores.aceptaReglasForo}</p>}
          </div>
        </div>
      </Modal>

      <ModalDocumentoLegal
        abierto={documentoLectura !== null}
        tipoDocumento={documentoLectura}
        alCerrar={() => setDocumentoLectura(null)}
      />
    </>
  )
}
