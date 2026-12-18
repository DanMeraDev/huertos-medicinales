import { useCallback, useEffect, useRef, useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router'
import { useSesion } from '../../api/sesion'
import { Boton } from '../../components/Boton'
import { CampoTexto } from '../../components/CampoTexto'
import { Insignia } from '../../components/Insignia'
import { KintiGuia } from '../../components/KintiGuia'
import { Notificacion } from '../../components/Notificacion'
import { Paginador } from '../../components/Paginador'
import { Selector, type OpcionSelector } from '../../components/Selector'
import { CrearHiloModal } from './CrearHiloModal'
import { listarHilosForo } from './foroApi'
import {
  AVISO_EDUCATIVO_FORO,
  ETIQUETAS_CATEGORIA_FORO,
  ETIQUETAS_ROL_FORO,
  TONO_ROL_FORO,
  formatearFechaForo,
  type CategoriaForo,
  type HiloForoDetalleResponse,
  type HiloForoResumenResponse,
} from './types'
import './ListaForoView.css'

const OPCIONES_CATEGORIA_FILTRO: OpcionSelector[] = [
  { valor: '', etiqueta: 'Todas' },
  ...(Object.keys(ETIQUETAS_CATEGORIA_FORO) as CategoriaForo[]).map((clave) => ({
    valor: clave,
    etiqueta: ETIQUETAS_CATEGORIA_FORO[clave],
  })),
]

export function ListaForoView() {
  const sesion = useSesion()
  const navegar = useNavigate()
  const ubicacion = useLocation()
  const estadoRuta = ubicacion.state as { mensajeExito?: string } | null
  const [mensajeExito] = useState<string | null>(estadoRuta?.mensajeExito ?? null)
  const botonNuevaConsultaRef = useRef<HTMLElement | null>(null)
  const solicitudActivaRef = useRef(0)

  const [hilos, setHilos] = useState<HiloForoResumenResponse[]>([])
  const [busqueda, setBusqueda] = useState('')
  const [categoria, setCategoria] = useState<CategoriaForo | ''>('')
  const [pagina, setPagina] = useState(0)
  const [tamano, setTamano] = useState(10)
  const [totalPaginas, setTotalPaginas] = useState(0)
  const [cargando, setCargando] = useState(true)
  const [errorCarga, setErrorCarga] = useState(false)
  const [modalAbierto, setModalAbierto] = useState(false)
  const [avisoVisitante, setAvisoVisitante] = useState(false)

  const cargarHilos = useCallback(
    (qActual: string, categoriaActual: CategoriaForo | '', paginaActual: number, tamanoActual: number) => {
      const idSolicitud = ++solicitudActivaRef.current

      listarHilosForo({
        q: qActual,
        categoria: categoriaActual,
        page: paginaActual,
        size: tamanoActual,
      })
        .then((respuesta) => {
          if (idSolicitud !== solicitudActivaRef.current) return
          setHilos(respuesta.contenido)
          setTotalPaginas(respuesta.totalPaginas)
          setErrorCarga(false)
        })
        .catch(() => {
          if (idSolicitud !== solicitudActivaRef.current) return
          setErrorCarga(true)
        })
        .finally(() => {
          if (idSolicitud !== solicitudActivaRef.current) return
          setCargando(false)
        })
    },
    [],
  )

  useEffect(() => {
    const idSolicitud = ++solicitudActivaRef.current
    listarHilosForo({
      q: busqueda,
      categoria,
      page: pagina,
      size: tamano,
    })
      .then((respuesta) => {
        if (idSolicitud !== solicitudActivaRef.current) return
        setHilos(respuesta.contenido)
        setTotalPaginas(respuesta.totalPaginas)
        setErrorCarga(false)
      })
      .catch(() => {
        if (idSolicitud !== solicitudActivaRef.current) return
        setErrorCarga(true)
      })
      .finally(() => {
        if (idSolicitud !== solicitudActivaRef.current) return
        setCargando(false)
      })
  }, [busqueda, categoria, pagina, tamano])

  function manejarCambioBusqueda(valor: string) {
    setCargando(true)
    setErrorCarga(false)
    setBusqueda(valor)
    setPagina(0)
  }

  function manejarCambioCategoria(valor: string) {
    setCargando(true)
    setErrorCarga(false)
    setCategoria(valor as CategoriaForo | '')
    setPagina(0)
  }

  function manejarCambioTamano(nuevoTamano: number) {
    setCargando(true)
    setErrorCarga(false)
    setTamano(nuevoTamano)
    setPagina(0)
  }

  function reintentarCarga() {
    setCargando(true)
    setErrorCarga(false)
    cargarHilos(busqueda, categoria, pagina, tamano)
  }

  function pulsarNuevaConsulta(elemento: HTMLElement) {
    if (!sesion) {
      setAvisoVisitante(true)
      return
    }
    setAvisoVisitante(false)
    botonNuevaConsultaRef.current = elemento
    setModalAbierto(true)
  }

  function cerrarModal() {
    setModalAbierto(false)
    botonNuevaConsultaRef.current?.focus()
    botonNuevaConsultaRef.current = null
  }

  function alPublicarHilo(hilo: HiloForoDetalleResponse) {
    setModalAbierto(false)
    navegar(`/foro/${hilo.id}`, { state: { mensajeExito: 'Tu consulta fue publicada.' } })
  }

  const hayFiltrosActivos = busqueda.trim().length > 0 || categoria !== ''

  return (
    <div className="foro-contenedor">
      {mensajeExito && <Notificacion tipo="exito" mensaje={mensajeExito} />}
      <div className="foro-aviso-educativo" role="note">
        <KintiGuia variante="dia" tamano="sm" />
        <p className="foro-aviso-educativo-texto">{AVISO_EDUCATIVO_FORO}</p>
      </div>

      <div className="foro-barra-controles">
        <div className="foro-filtros">
          <CampoTexto
            etiqueta="Buscar en el foro"
            placeholder="Buscar por título o contenido…"
            valor={busqueda}
            alCambiar={manejarCambioBusqueda}
          />
          <Selector
            etiqueta="Categoría"
            opciones={OPCIONES_CATEGORIA_FILTRO}
            valor={categoria}
            alCambiar={manejarCambioCategoria}
          />
        </div>
        <div className="foro-accion-principal">
          <Boton onClick={(evento) => pulsarNuevaConsulta(evento.currentTarget)}>
            Nueva consulta
          </Boton>
        </div>
      </div>

      {avisoVisitante && (
        <div role="status" className="foro-aviso-visitante">
          <span>Para publicar en el foro inicia sesión o crea tu cuenta.</span>
          <div className="foro-aviso-enlaces">
            <Link to="/login" className="foro-enlace-accion">
              Iniciar sesión
            </Link>
            <Link to="/foro/registro" className="foro-enlace-accion">
              Crear cuenta para el Foro
            </Link>
          </div>
        </div>
      )}

      {cargando ? (
        <div role="status" className="foro-estado-caja">
          Cargando foro…
        </div>
      ) : errorCarga ? (
        <div className="foro-estado-caja">
          <Notificacion tipo="error" mensaje="No se pudo cargar el foro." />
          <Boton variante="secundario" onClick={reintentarCarga}>
            Reintentar
          </Boton>
        </div>
      ) : hilos.length === 0 ? (
        <div className="foro-estado-caja">
          <KintiGuia variante="vacio" tamano="md" />
          {hayFiltrosActivos ? (
            <p className="foro-estado-texto">No se encontraron consultas con esos filtros.</p>
          ) : (
            <>
              <p className="foro-estado-texto">Aún no hay consultas en el foro.</p>
              <Boton onClick={(evento) => pulsarNuevaConsulta(evento.currentTarget)}>
                Nueva consulta
              </Boton>
            </>
          )}
        </div>
      ) : (
        <>
          <ul className="foro-lista-hilos">
            {hilos.map((hilo) => (
              <li key={hilo.id} className="foro-tarjeta-hilo">
                <div className="foro-tarjeta-cabecera">
                  <Insignia texto={ETIQUETAS_CATEGORIA_FORO[hilo.categoria]} tono="neutro" />
                  <span className="foro-tarjeta-respuestas">
                    {hilo.numeroRespuestas}{' '}
                    {hilo.numeroRespuestas === 1 ? 'respuesta' : 'respuestas'}
                  </span>
                </div>
                <h2 className="foro-tarjeta-titulo">
                  <Link to={`/foro/${hilo.id}`} className="foro-tarjeta-enlace">
                    {hilo.titulo}
                  </Link>
                </h2>
                <div className="foro-tarjeta-pie">
                  <span className="foro-autor-bloque">
                    <span>{hilo.autorNombre}</span>
                    <Insignia
                      texto={ETIQUETAS_ROL_FORO[hilo.autorRol]}
                      tono={TONO_ROL_FORO[hilo.autorRol]}
                    />
                  </span>
                  <time dateTime={hilo.creadoEn} className="foro-fecha">
                    {formatearFechaForo(hilo.creadoEn)}
                  </time>
                </div>
              </li>
            ))}
          </ul>

          {totalPaginas > 0 && (
            <Paginador
              pagina={pagina}
              totalPaginas={totalPaginas}
              tamano={tamano}
              alCambiarPagina={setPagina}
              alCambiarTamano={manejarCambioTamano}
            />
          )}
        </>
      )}

      <CrearHiloModal
        abierto={modalAbierto}
        alCerrar={cerrarModal}
        alPublicar={alPublicarHilo}
      />
    </div>
  )
}
