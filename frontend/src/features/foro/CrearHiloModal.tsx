import { useId, useState, type FormEvent } from 'react'
import { ApiError } from '../../api/client'
import { Boton } from '../../components/Boton'
import { CampoTexto } from '../../components/CampoTexto'
import { Modal } from '../../components/Modal'
import { Notificacion } from '../../components/Notificacion'
import { Selector, type OpcionSelector } from '../../components/Selector'
import { crearHiloForo } from './foroApi'
import {
  ETIQUETAS_CATEGORIA_FORO,
  type CategoriaForo,
  type HiloForoDetalleResponse,
} from './types'
import './CrearHiloModal.css'

export interface CrearHiloModalProps {
  abierto: boolean
  alCerrar: () => void
  alPublicar: (hilo: HiloForoDetalleResponse) => void
}

const OPCIONES_CATEGORIA: OpcionSelector[] = [
  { valor: '', etiqueta: 'Selecciona una categoría' },
  ...(Object.keys(ETIQUETAS_CATEGORIA_FORO) as CategoriaForo[]).map((clave) => ({
    valor: clave,
    etiqueta: ETIQUETAS_CATEGORIA_FORO[clave],
  })),
]

export function CrearHiloModal({ abierto, alCerrar, alPublicar }: CrearHiloModalProps) {
  const idContenido = useId()
  const idErrorContenido = `${idContenido}-error`
  const [categoria, setCategoria] = useState('')
  const [titulo, setTitulo] = useState('')
  const [contenido, setContenido] = useState('')
  const [errores, setErrores] = useState<Record<string, string>>({})
  const [errorGeneral, setErrorGeneral] = useState<string | null>(null)
  const [enviando, setEnviando] = useState(false)

  function validarFormulario(): boolean {
    const siguientes: Record<string, string> = {}
    if (!categoria) {
      siguientes.categoria = 'La categoría es obligatoria'
    }
    const tituloLimpio = titulo.trim()
    if (!tituloLimpio) {
      siguientes.titulo = 'El título es obligatorio'
    } else if (tituloLimpio.length < 5 || tituloLimpio.length > 150) {
      siguientes.titulo = 'El título debe tener entre 5 y 150 caracteres'
    }
    const contenidoLimpio = contenido.trim()
    if (!contenidoLimpio) {
      siguientes.contenido = 'El contenido es obligatorio'
    } else if (contenidoLimpio.length < 10 || contenidoLimpio.length > 2000) {
      siguientes.contenido = 'El contenido debe tener entre 10 y 2000 caracteres'
    }
    setErrores(siguientes)
    return Object.keys(siguientes).length === 0
  }

  async function manejarEnvio(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    setErrorGeneral(null)
    if (!validarFormulario()) {
      return
    }
    setEnviando(true)
    try {
      const hilo = await crearHiloForo({
        categoria: categoria as CategoriaForo,
        titulo: titulo.trim(),
        contenido: contenido.trim(),
      })
      setCategoria('')
      setTitulo('')
      setContenido('')
      setErrores({})
      alPublicar(hilo)
    } catch (error) {
      if (error instanceof ApiError) {
        if (error.errores) {
          setErrores(error.errores)
        } else {
          setErrorGeneral(error.detalle ?? 'No se pudo publicar la consulta.')
        }
      } else {
        setErrorGeneral('No se pudo publicar la consulta.')
      }
    } finally {
      setEnviando(false)
    }
  }

  return (
    <Modal
      abierto={abierto}
      titulo="Nueva consulta"
      alCancelar={alCerrar}
      cerrarConEscape={true}
      cerrarAlTocarFondo={true}
      acciones={
        <Boton type="submit" form="formulario-crear-hilo-foro" disabled={enviando}>
          {enviando ? 'Publicando…' : 'Publicar'}
        </Boton>
      }
    >
      <form
        id="formulario-crear-hilo-foro"
        className="crear-hilo-formulario"
        onSubmit={manejarEnvio}
        noValidate
      >
        {errorGeneral && <Notificacion tipo="error" mensaje={errorGeneral} />}

        <Selector
          etiqueta="Categoría"
          opciones={OPCIONES_CATEGORIA}
          valor={categoria}
          alCambiar={setCategoria}
          error={errores.categoria}
        />

        <CampoTexto
          etiqueta="Título"
          valor={titulo}
          alCambiar={setTitulo}
          error={errores.titulo}
          maxLength={150}
        />

        <div className="campo">
          <div className="crear-hilo-etiqueta-fila">
            <label htmlFor={idContenido} className="campo-etiqueta">
              Contenido
            </label>
            <span className="crear-hilo-contador">{contenido.length} / 2000</span>
          </div>
          <textarea
            id={idContenido}
            className="campo-control crear-hilo-textarea"
            rows={5}
            maxLength={2000}
            value={contenido}
            onChange={(evento) => setContenido(evento.target.value)}
            aria-invalid={Boolean(errores.contenido)}
            aria-describedby={errores.contenido ? idErrorContenido : undefined}
          />
          {errores.contenido && (
            <span id={idErrorContenido} className="campo-error">
              {errores.contenido}
            </span>
          )}
        </div>
      </form>
    </Modal>
  )
}
