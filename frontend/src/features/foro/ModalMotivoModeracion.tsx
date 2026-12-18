import { useId, useState, type FormEvent } from 'react'
import { Boton } from '../../components/Boton'
import { Modal } from '../../components/Modal'
import './ModalMotivoModeracion.css'

export interface ModalMotivoModeracionProps {
  abierto: boolean
  titulo: string
  mensajeConfirmacion: string
  extracto?: string
  textoConfirmar: string
  enviando: boolean
  errorServidor: string | null
  alCancelar: () => void
  alConfirmar: (motivo: string) => void | Promise<void>
}

const MAX_MOTIVO = 300

export function ModalMotivoModeracion({
  abierto,
  titulo,
  mensajeConfirmacion,
  extracto,
  textoConfirmar,
  enviando,
  errorServidor,
  alCancelar,
  alConfirmar,
}: ModalMotivoModeracionProps) {
  const idMotivo = useId()
  const [motivo, setMotivo] = useState('')
  const [errorLocal, setErrorLocal] = useState<string | null>(null)

  const [abiertoAnterior, setAbiertoAnterior] = useState(abierto)

  if (abierto !== abiertoAnterior) {
    setAbiertoAnterior(abierto)
    if (abierto) {
      setMotivo('')
      setErrorLocal(null)
    }
  }

  function manejarEnvio(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    const limpio = motivo.trim()
    if (!limpio) {
      setErrorLocal('El motivo es obligatorio')
      return
    }
    if (limpio.length > MAX_MOTIVO) {
      setErrorLocal('El motivo no puede superar los 300 caracteres')
      return
    }
    setErrorLocal(null)
    void alConfirmar(limpio)
  }

  const errorVisible = errorLocal ?? errorServidor

  return (
    <Modal
      abierto={abierto}
      titulo={titulo}
      alCancelar={alCancelar}
      cerrarConEscape={!enviando}
      cerrarAlTocarFondo={!enviando}
      acciones={
        <Boton type="submit" variante="peligro" form={`form-${idMotivo}`} disabled={enviando}>
          {enviando ? 'Procesando...' : textoConfirmar}
        </Boton>
      }
    >
      <form id={`form-${idMotivo}`} className="modal-moderacion-form" onSubmit={manejarEnvio} noValidate>
        <p className="modal-moderacion-texto">{mensajeConfirmacion}</p>
        {extracto ? <blockquote className="modal-moderacion-extracto">{extracto}</blockquote> : null}
        <div className="modal-moderacion-campo">
          <label htmlFor={idMotivo} className="modal-moderacion-etiqueta">
            Motivo
          </label>
          <textarea
            id={idMotivo}
            className="modal-moderacion-textarea"
            rows={3}
            maxLength={MAX_MOTIVO}
            value={motivo}
            onChange={(evento) => {
              setMotivo(evento.target.value)
              if (errorLocal) setErrorLocal(null)
            }}
            disabled={enviando}
            placeholder="Describe el motivo de la acción de moderación..."
          />
          <div className="modal-moderacion-pie">
            {errorVisible ? (
              <span role="alert" className="modal-moderacion-error">
                {errorVisible}
              </span>
            ) : (
              <span className="modal-moderacion-ayuda">Acción auditable y definitiva en esta versión.</span>
            )}
            <span className="modal-moderacion-contador">
              {motivo.length}/{MAX_MOTIVO}
            </span>
          </div>
        </div>
      </form>
    </Modal>
  )
}
