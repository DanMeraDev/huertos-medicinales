import { useEffect, useRef, useState } from 'react'
import { ApiError } from '../../api/client'
import { Boton } from '../../components/Boton'
import { CampoTexto } from '../../components/CampoTexto'
import { Insignia } from '../../components/Insignia'
import { Modal } from '../../components/Modal'
import { Notificacion } from '../../components/Notificacion'
import { Selector, type OpcionSelector } from '../../components/Selector'
import {
  ETIQUETA_CAUSA_PERDIDA,
  ETIQUETA_ESTADO_CULTIVO,
  formatearFechaSiembra,
} from './etiquetasSiembras'
import {
  actualizarEstadoSiembra as actualizarEstadoSiembraApi,
  type ActualizarEstadoSiembraRequest,
  type CausaFracaso,
  type EstadoCultivo,
  type SiembraDetalle,
} from './siembrasApi'
import './ModalActualizarEstadoSiembra.css'

export interface ModalActualizarEstadoSiembraProps {
  abierto: boolean
  siembra: SiembraDetalle | null
  alCerrar: () => void
  alExito?: (siembra: SiembraDetalle) => void
  alError?: (siembraId: number) => void
  alActualizarEstado?: (
    id: number,
    datos: ActualizarEstadoSiembraRequest,
  ) => Promise<SiembraDetalle>
}

const TRANSICIONES_PERMITIDAS: Record<EstadoCultivo, EstadoCultivo[]> = {
  SEMBRADO: ['EN_CRECIMIENTO', 'COSECHADO', 'PERDIDO'],
  EN_CRECIMIENTO: ['COSECHADO', 'PERDIDO'],
  COSECHADO: [],
  PERDIDO: [],
}

const SELECTOR_ELEMENTOS_FOCO =
  'button:not([disabled]), [href], input:not([disabled]), select:not([disabled]), textarea:not([disabled]), [tabindex]:not([tabindex="-1"])'

export function ModalActualizarEstadoSiembra({
  abierto,
  siembra,
  alCerrar,
  alExito,
  alError,
  alActualizarEstado = actualizarEstadoSiembraApi,
}: ModalActualizarEstadoSiembraProps) {
  const contenedorRef = useRef<HTMLDivElement>(null)
  const [estadoNuevo, setEstadoNuevo] = useState<string>('')
  const [causaPerdida, setCausaPerdida] = useState<string>('')
  const [observacionPerdida, setObservacionPerdida] = useState('')
  const [errorCausa, setErrorCausa] = useState<string | undefined>(undefined)
  const [errorEnvio, setErrorEnvio] = useState<string | null>(null)
  const [enviando, setEnviando] = useState(false)

  const siembraId = siembra?.id
  const [claveAnterior, setClaveAnterior] = useState<string | null>(null)
  const claveActual = abierto && siembraId ? String(siembraId) : null

  if (claveActual !== claveAnterior) {
    setClaveAnterior(claveActual)
    setEstadoNuevo('')
    setCausaPerdida('')
    setObservacionPerdida('')
    setErrorCausa(undefined)
    setErrorEnvio(null)
    setEnviando(false)
  }

  useEffect(() => {
    if (!abierto || !siembraId) {
      return
    }

    const elementoPrevio =
      document.activeElement instanceof HTMLElement ? document.activeElement : null

    function elementosEnfocables(): HTMLElement[] {
      const dialogo = contenedorRef.current?.closest('[role="dialog"]')
      if (!dialogo) {
        return []
      }
      return Array.from(dialogo.querySelectorAll<HTMLElement>(SELECTOR_ELEMENTOS_FOCO))
    }

    const primero = elementosEnfocables()[0]
    primero?.focus()

    function manejarTab(evento: KeyboardEvent) {
      if (evento.key !== 'Tab') {
        return
      }
      const elementos = elementosEnfocables()
      if (elementos.length === 0) {
        return
      }
      const primeroElemento = elementos[0]
      const ultimoElemento = elementos[elementos.length - 1]
      const activo = document.activeElement
      if (evento.shiftKey && activo === primeroElemento) {
        evento.preventDefault()
        ultimoElemento.focus()
      } else if (!evento.shiftKey && activo === ultimoElemento) {
        evento.preventDefault()
        primeroElemento.focus()
      }
    }

    document.addEventListener('keydown', manejarTab)
    return () => {
      document.removeEventListener('keydown', manejarTab)
      elementoPrevio?.focus()
    }
  }, [abierto, siembraId])

  if (!siembra) {
    return null
  }

  const siembraActual: SiembraDetalle = siembra

  const opcionesEstado: OpcionSelector[] = TRANSICIONES_PERMITIDAS[siembra.estadoCultivo].map(
    (estado) => ({ valor: estado, etiqueta: ETIQUETA_ESTADO_CULTIVO[estado] }),
  )

  const opcionesCausa: OpcionSelector[] = (
    Object.keys(ETIQUETA_CAUSA_PERDIDA) as CausaFracaso[]
  ).map((causa) => ({ valor: causa, etiqueta: ETIQUETA_CAUSA_PERDIDA[causa] }))

  const esPerdido = estadoNuevo === 'PERDIDO'
  const esEstadoFinal = estadoNuevo === 'COSECHADO' || estadoNuevo === 'PERDIDO'

  function manejarCancelar() {
    setErrorEnvio(null)
    setErrorCausa(undefined)
    alCerrar()
  }

  async function manejarGuardar() {
    if (!estadoNuevo) {
      return
    }

    if (esPerdido && !causaPerdida) {
      setErrorCausa('La causa de pérdida es obligatoria cuando el cultivo se marca como perdido')
      return
    }

    const datos: ActualizarEstadoSiembraRequest = esPerdido
      ? {
          estadoCultivo: estadoNuevo as EstadoCultivo,
          causaPerdida: causaPerdida as CausaFracaso,
          observacionPerdida: observacionPerdida.trim() ? observacionPerdida.trim() : null,
        }
      : {
          estadoCultivo: estadoNuevo as EstadoCultivo,
          causaPerdida: null,
          observacionPerdida: null,
        }

    setEnviando(true)
    setErrorEnvio(null)
    try {
      const actualizada = await alActualizarEstado(siembraActual.id, datos)
      alExito?.(actualizada)
      alCerrar()
    } catch (err) {
      const mensaje =
        err instanceof ApiError
          ? (err.detalle ?? err.message)
          : 'Ocurrió un error inesperado al actualizar el estado'
      setErrorEnvio(mensaje)
      if (err instanceof ApiError && (err.status === 400 || err.status === 404)) {
        alError?.(siembraActual.id)
      }
    } finally {
      setEnviando(false)
    }
  }

  return (
    <Modal
      abierto={abierto}
      titulo="Actualizar estado del cultivo"
      alCancelar={manejarCancelar}
      cerrarConEscape
      acciones={
        <Boton
          variante="primario"
          type="button"
          onClick={() => void manejarGuardar()}
          disabled={!estadoNuevo || enviando}
        >
          {enviando ? 'Guardando…' : 'Guardar estado'}
        </Boton>
      }
    >
      <div ref={contenedorRef} className="siembra-estado-modal">
        <dl className="siembra-estado-resumen">
          <div>
            <dt>Planta</dt>
            <dd>{siembra.nombreComunPlanta}</dd>
          </div>
          <div>
            <dt>Subhuerto</dt>
            <dd>{siembra.nombreSubhuerto}</dd>
          </div>
          <div>
            <dt>Fecha de siembra</dt>
            <dd>{formatearFechaSiembra(siembra.fechaSiembra)}</dd>
          </div>
          <div>
            <dt>Estado actual</dt>
            <dd>
              <Insignia texto={ETIQUETA_ESTADO_CULTIVO[siembra.estadoCultivo]} tono="neutro" />
            </dd>
          </div>
        </dl>

        {errorEnvio && <Notificacion tipo="error" mensaje={errorEnvio} />}

        <Selector
          etiqueta="Nuevo estado"
          opciones={opcionesEstado}
          valor={estadoNuevo}
          alCambiar={(valor) => {
            setEstadoNuevo(valor)
            setErrorCausa(undefined)
          }}
          required
        />

        {esPerdido && (
          <>
            <Selector
              etiqueta="Causa de pérdida"
              opciones={opcionesCausa}
              valor={causaPerdida}
              alCambiar={(valor) => {
                setCausaPerdida(valor)
                setErrorCausa(undefined)
              }}
              error={errorCausa}
              required
            />
            <CampoTexto
              etiqueta="Observación (opcional)"
              valor={observacionPerdida}
              alCambiar={setObservacionPerdida}
              maxLength={300}
              placeholder="Detalle opcional de la pérdida"
            />
            <p className="siembra-estado-contador">{observacionPerdida.length}/300 caracteres</p>
          </>
        )}

        {esEstadoFinal && (
          <p className="siembra-estado-aviso">
            Este es un estado final: la siembra ya no podrá cambiar de estado.
          </p>
        )}
      </div>
    </Modal>
  )
}
