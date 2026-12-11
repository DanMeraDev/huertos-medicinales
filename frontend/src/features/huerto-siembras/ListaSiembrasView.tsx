import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { Boton } from '../../components/Boton'
import { Insignia, type InsigniaProps } from '../../components/Insignia'
import { KintiGuia } from '../../components/KintiGuia'
import { Notificacion } from '../../components/Notificacion'
import { Selector, type OpcionSelector } from '../../components/Selector'
import { Tabla, type ColumnaTabla } from '../../components/Tabla'
import {
  ETIQUETA_CAUSA_PERDIDA,
  ETIQUETA_CUALIDAD_TERMICA,
  ETIQUETA_ESTADO_CULTIVO,
  ETIQUETA_FASE_LUNAR,
  formatearFechaSiembra,
} from './etiquetasSiembras'
import { ModalActualizarEstadoSiembra } from './ModalActualizarEstadoSiembra'
import {
  actualizarEstadoSiembra,
  listarSiembrasComunidad,
  obtenerSubhuertos,
  type ActualizarEstadoSiembraRequest,
  type EstadoCultivo,
  type SiembraDetalle,
  type SubhuertoItem,
} from './siembrasApi'
import './ListaSiembrasView.css'

export interface ListaSiembrasViewProps {
  alListar?: () => Promise<SiembraDetalle[]>
  alObtenerSubhuertos?: () => Promise<SubhuertoItem[]>
  alActualizarEstado?: (
    id: number,
    datos: ActualizarEstadoSiembraRequest,
  ) => Promise<SiembraDetalle>
}

const TONO_ESTADO_CULTIVO: Record<EstadoCultivo, NonNullable<InsigniaProps['tono']>> = {
  SEMBRADO: 'advertencia',
  EN_CRECIMIENTO: 'neutro',
  COSECHADO: 'exito',
  PERDIDO: 'error',
}

const VALOR_TODOS = 'TODOS'

export function ListaSiembrasView({
  alListar = listarSiembrasComunidad,
  alObtenerSubhuertos = obtenerSubhuertos,
  alActualizarEstado = actualizarEstadoSiembra,
}: ListaSiembrasViewProps) {
  const [siembras, setSiembras] = useState<SiembraDetalle[]>([])
  const [subhuertos, setSubhuertos] = useState<SubhuertoItem[]>([])
  const [cargando, setCargando] = useState(true)
  const [errorCarga, setErrorCarga] = useState(false)
  const [filtroSubhuerto, setFiltroSubhuerto] = useState(VALOR_TODOS)
  const [filtroEstado, setFiltroEstado] = useState(VALOR_TODOS)
  const [siembraSeleccionada, setSiembraSeleccionada] = useState<SiembraDetalle | null>(null)
  const [modalAbierto, setModalAbierto] = useState(false)
  const [mensajeExito, setMensajeExito] = useState<string | null>(null)
  const [intentoCarga, setIntentoCarga] = useState(0)

  useEffect(() => {
    let activo = true

    async function cargarDatos() {
      try {
        const [listaSiembras, listaSubhuertos] = await Promise.all([
          alListar(),
          alObtenerSubhuertos(),
        ])
        if (!activo) {
          return
        }
        setSiembras(listaSiembras)
        setSubhuertos(listaSubhuertos)
      } catch {
        if (activo) {
          setErrorCarga(true)
        }
      } finally {
        if (activo) {
          setCargando(false)
        }
      }
    }

    void cargarDatos()
    return () => {
      activo = false
    }
  }, [alListar, alObtenerSubhuertos, intentoCarga])

  async function refrescarSiembrasTrasError() {
    try {
      const listaActualizada = await alListar()
      setSiembras(listaActualizada)
    } catch {
      return
    }
  }

  const haySubhuertos = subhuertos.length > 0

  const idsSubhuertosActivos = new Set(
    subhuertos.filter((subhuerto) => subhuerto.activo).map((subhuerto) => subhuerto.id),
  )

  const opcionesSubhuerto: OpcionSelector[] = [
    { valor: VALOR_TODOS, etiqueta: 'Todos los subhuertos' },
    ...subhuertos
      .filter((subhuerto) => subhuerto.activo)
      .map((subhuerto) => ({ valor: String(subhuerto.id), etiqueta: subhuerto.nombreZona })),
  ]

  const desactivadosConSiembras = new Map<number, string>()
  for (const siembra of siembras) {
    if (!idsSubhuertosActivos.has(siembra.subhuertoId) && !desactivadosConSiembras.has(siembra.subhuertoId)) {
      desactivadosConSiembras.set(siembra.subhuertoId, siembra.nombreSubhuerto)
    }
  }
  for (const [id, nombre] of desactivadosConSiembras) {
    opcionesSubhuerto.push({ valor: String(id), etiqueta: `${nombre} (desactivado)` })
  }

  const opcionesEstado: OpcionSelector[] = [
    { valor: VALOR_TODOS, etiqueta: 'Todos' },
    { valor: 'SEMBRADO', etiqueta: ETIQUETA_ESTADO_CULTIVO.SEMBRADO },
    { valor: 'EN_CRECIMIENTO', etiqueta: ETIQUETA_ESTADO_CULTIVO.EN_CRECIMIENTO },
    { valor: 'COSECHADO', etiqueta: ETIQUETA_ESTADO_CULTIVO.COSECHADO },
    { valor: 'PERDIDO', etiqueta: ETIQUETA_ESTADO_CULTIVO.PERDIDO },
  ]

  const siembrasFiltradas = siembras.filter((siembra) => {
    const coincideSubhuerto =
      filtroSubhuerto === VALOR_TODOS || siembra.subhuertoId === Number(filtroSubhuerto)
    const coincideEstado = filtroEstado === VALOR_TODOS || siembra.estadoCultivo === filtroEstado
    return coincideSubhuerto && coincideEstado
  })

  function limpiarFiltros() {
    setFiltroSubhuerto(VALOR_TODOS)
    setFiltroEstado(VALOR_TODOS)
  }

  function abrirModal(siembra: SiembraDetalle) {
    setSiembraSeleccionada(siembra)
    setModalAbierto(true)
  }

  function cerrarModal() {
    setModalAbierto(false)
    setSiembraSeleccionada(null)
  }

  function manejarExitoModal(actualizada: SiembraDetalle) {
    setSiembras((previas) =>
      previas.map((siembra) => (siembra.id === actualizada.id ? actualizada : siembra)),
    )
    setMensajeExito('Estado de la siembra actualizado correctamente')
  }

  const columnas: ColumnaTabla<SiembraDetalle>[] = [
    {
      titulo: 'Subhuerto',
      celda: (siembra) => siembra.nombreSubhuerto,
    },
    {
      titulo: 'Planta',
      celda: (siembra) => (
        <span className="siembras-celda-planta">
          <span>{siembra.nombreComunPlanta}</span>
          <Insignia
            texto={ETIQUETA_CUALIDAD_TERMICA[siembra.cualidadTermica]}
            tono={siembra.cualidadTermica === 'CALIENTE' ? 'advertencia' : 'exito'}
          />
        </span>
      ),
    },
    {
      titulo: 'Cantidad sembrada',
      celda: (siembra) => siembra.cantidadSembrada,
    },
    {
      titulo: 'Fecha de siembra',
      celda: (siembra) => formatearFechaSiembra(siembra.fechaSiembra),
    },
    {
      titulo: 'Fase lunar',
      celda: (siembra) => ETIQUETA_FASE_LUNAR[siembra.faseLunarSiembra],
    },
    {
      titulo: 'Estado',
      celda: (siembra) => (
        <span className="siembras-celda-estado">
          <Insignia
            texto={ETIQUETA_ESTADO_CULTIVO[siembra.estadoCultivo]}
            tono={TONO_ESTADO_CULTIVO[siembra.estadoCultivo]}
          />
          {siembra.estadoCultivo === 'PERDIDO' && siembra.causaPerdida && (
            <span>Causa: {ETIQUETA_CAUSA_PERDIDA[siembra.causaPerdida]}</span>
          )}
          {siembra.estadoCultivo === 'PERDIDO' && siembra.observacionPerdida && (
            <span>{siembra.observacionPerdida}</span>
          )}
        </span>
      ),
    },
    {
      titulo: 'Acción',
      celda: (siembra) =>
        siembra.estadoCultivo === 'COSECHADO' || siembra.estadoCultivo === 'PERDIDO' ? (
          <span>Ciclo finalizado</span>
        ) : (
          <Boton variante="secundario" onClick={() => abrirModal(siembra)}>
            Actualizar estado
          </Boton>
        ),
    },
  ]

  if (cargando) {
    return <p>Cargando siembras…</p>
  }

  if (errorCarga) {
    return (
      <div className="siembras-lista">
        <Notificacion
          tipo="error"
          mensaje="No se pudieron cargar las siembras del huerto. Intenta de nuevo."
        />
        <Boton
          variante="primario"
          onClick={() => {
            setCargando(true)
            setErrorCarga(false)
            setIntentoCarga((intento) => intento + 1)
          }}
        >
          Reintentar
        </Boton>
      </div>
    )
  }

  return (
    <div className="siembras-lista">
      {mensajeExito && <Notificacion tipo="exito" mensaje={mensajeExito} />}

      <div className="siembras-lista-cabecera">
        {haySubhuertos ? (
          <Link to="/huerto/siembras/nueva" className="boton boton-primario">
            Registrar nueva siembra
          </Link>
        ) : (
          <Boton variante="primario" disabled>
            Registrar nueva siembra
          </Boton>
        )}
      </div>

      {!haySubhuertos ? (
        <div className="siembras-vacio">
          <KintiGuia variante="vacio" tamano="md" alt="" aria-hidden="true" />
          <p>
            Tu huerto aún no tiene subhuertos configurados. Crea al menos un subhuerto para poder
            registrar y dar seguimiento a tus siembras.
          </p>
          <Link to="/huerto/subhuertos" className="boton boton-primario">
            Configurar subhuertos
          </Link>
        </div>
      ) : siembras.length === 0 ? (
        <div className="siembras-vacio">
          <KintiGuia variante="vacio" tamano="md" alt="" aria-hidden="true" />
          <p>Aún no has registrado siembras en tu huerto.</p>
          <Link to="/huerto/siembras/nueva" className="boton boton-primario">
            Registrar nueva siembra
          </Link>
        </div>
      ) : (
        <>
          <div className="siembras-filtros">
            <Selector
              etiqueta="Subhuerto"
              opciones={opcionesSubhuerto}
              valor={filtroSubhuerto}
              alCambiar={setFiltroSubhuerto}
            />
            <Selector
              etiqueta="Estado del cultivo"
              opciones={opcionesEstado}
              valor={filtroEstado}
              alCambiar={setFiltroEstado}
            />
          </div>

          {siembrasFiltradas.length === 0 ? (
            <div className="siembras-vacio">
              <p>No hay siembras que coincidan con los filtros seleccionados.</p>
              <Boton variante="secundario" onClick={limpiarFiltros}>
                Limpiar filtros
              </Boton>
            </div>
          ) : (
            <div className="siembras-tabla-contenedor">
              <Tabla columnas={columnas} filas={siembrasFiltradas} claveFila={(siembra) => siembra.id} />
            </div>
          )}
        </>
      )}

      <ModalActualizarEstadoSiembra
        abierto={modalAbierto}
        siembra={siembraSeleccionada}
        alCerrar={cerrarModal}
        alExito={manejarExitoModal}
        alError={() => void refrescarSiembrasTrasError()}
        alActualizarEstado={alActualizarEstado}
      />
    </div>
  )
}
