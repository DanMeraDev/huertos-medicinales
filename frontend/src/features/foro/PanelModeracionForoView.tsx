import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router'
import { ApiError } from '../../api/client'
import { Boton } from '../../components/Boton'
import { Insignia } from '../../components/Insignia'
import { Notificacion } from '../../components/Notificacion'
import { Paginador } from '../../components/Paginador'
import {
  listarPublicacionesModeracion,
  ocultarHiloForo,
  ocultarMensajeForo,
  suspenderUsuarioForo,
} from './foroApi'
import { ModalMotivoModeracion } from './ModalMotivoModeracion'
import {
  ETIQUETAS_ROL_FORO,
  TONO_ROL_FORO,
  formatearFechaForo,
  type EstadoModeracionForo,
  type PublicacionModeracionResponse,
} from './types'
import './PanelModeracionForoView.css'

const FILTROS_ESTADO: { valor: EstadoModeracionForo; etiqueta: string }[] = [
  { valor: 'TODAS', etiqueta: 'Todas' },
  { valor: 'VISIBLES', etiqueta: 'Visibles' },
  { valor: 'OCULTAS', etiqueta: 'Ocultas' },
]

type AccionModeracion =
  | { tipo: 'OCULTAR'; publicacion: PublicacionModeracionResponse }
  | { tipo: 'SUSPENDER'; publicacion: PublicacionModeracionResponse }

export function PanelModeracionForoView() {
  const [estado, setEstado] = useState<EstadoModeracionForo>('TODAS')
  const [pagina, setPagina] = useState(0)
  const [tamano, setTamano] = useState(10)
  const [publicaciones, setPublicaciones] = useState<PublicacionModeracionResponse[]>([])
  const [totalPaginas, setTotalPaginas] = useState(0)
  const [cargando, setCargando] = useState(true)
  const [errorCarga, setErrorCarga] = useState<string | null>(null)
  const [notificacion, setNotificacion] = useState<string | null>(null)
  const [accionActiva, setAccionActiva] = useState<AccionModeracion | null>(null)
  const [enviandoAccion, setEnviandoAccion] = useState(false)
  const [errorAccion, setErrorAccion] = useState<string | null>(null)

  const cargarPublicaciones = useCallback(() => {
    return listarPublicacionesModeracion({
      estado,
      page: pagina,
      size: tamano,
    })
      .then((respuesta) => {
        setPublicaciones(respuesta.contenido)
        setTotalPaginas(respuesta.totalPaginas)
        setErrorCarga(null)
      })
      .catch(() => {
        setErrorCarga('No se pudieron cargar las publicaciones para moderación.')
      })
      .finally(() => {
        setCargando(false)
      })
  }, [estado, pagina, tamano])

  useEffect(() => {
    void cargarPublicaciones()
  }, [cargarPublicaciones])

  function cambiarEstado(nuevoEstado: EstadoModeracionForo) {
    setEstado(nuevoEstado)
    setPagina(0)
  }

  async function confirmarAccion(motivo: string) {
    if (!accionActiva) return
    setEnviandoAccion(true)
    setErrorAccion(null)
    try {
      if (accionActiva.tipo === 'OCULTAR') {
        const pub = accionActiva.publicacion
        if (pub.tipo === 'HILO') {
          await ocultarHiloForo(pub.id, { motivo })
        } else {
          await ocultarMensajeForo(pub.id, { motivo })
        }
        setNotificacion('Publicación ocultada.')
      } else {
        const pub = accionActiva.publicacion
        await suspenderUsuarioForo(pub.autorId, { motivo })
        const sufijo = pub.autorNombre.endsWith('.') ? '' : '.'
        setNotificacion(`Cuenta suspendida: ${pub.autorNombre}${sufijo}`)
      }
      setAccionActiva(null)
      setCargando(true)
      await cargarPublicaciones()
    } catch (error) {
      if (error instanceof ApiError) {
        setErrorAccion(error.errores?.motivo ?? error.detalle ?? error.message)
      } else {
        setErrorAccion('No se pudo completar la acción de moderación.')
      }
    } finally {
      setEnviandoAccion(false)
    }
  }

  return (
    <section className="moderacion-foro-contenedor" aria-label="Moderación del Foro">
      {notificacion ? <Notificacion tipo="exito" mensaje={notificacion} /> : null}

      <div className="moderacion-foro-filtros" role="group" aria-label="Filtrar publicaciones">
        {FILTROS_ESTADO.map((opcion) => (
          <Boton
            key={opcion.valor}
            variante={estado === opcion.valor ? 'primario' : 'secundario'}
            aria-pressed={estado === opcion.valor}
            onClick={() => cambiarEstado(opcion.valor)}
          >
            {opcion.etiqueta}
          </Boton>
        ))}
      </div>

      {cargando ? (
        <div className="moderacion-foro-estado" aria-busy="true">
          Cargando publicaciones...
        </div>
      ) : errorCarga ? (
        <div className="moderacion-foro-estado">
          <p role="alert" className="moderacion-foro-estado-texto">
            {errorCarga}
          </p>
          <Boton
            variante="secundario"
            onClick={() => {
              setCargando(true)
              setErrorCarga(null)
              void cargarPublicaciones()
            }}
          >
            Reintentar
          </Boton>
        </div>
      ) : publicaciones.length === 0 ? (
        <div className="moderacion-foro-estado">
          <p className="moderacion-foro-estado-texto">No hay publicaciones para mostrar.</p>
        </div>
      ) : (
        <>
          <ul className="moderacion-foro-lista">
            {publicaciones.map((pub) => (
              <li
                key={`${pub.tipo}-${pub.id}`}
                className={`moderacion-foro-tarjeta${pub.oculto ? ' moderacion-foro-tarjeta-oculta' : ''}`}
              >
                <div className="moderacion-foro-cabecera">
                  <div className="moderacion-foro-insignias">
                    <Insignia texto={pub.tipo === 'HILO' ? 'Hilo' : 'Respuesta'} tono="neutro" />
                    <Insignia
                      texto={pub.oculto ? 'Oculta' : 'Visible'}
                      tono={pub.oculto ? 'advertencia' : 'exito'}
                    />
                    {!pub.autorActivo ? <Insignia texto="Cuenta suspendida" tono="error" /> : null}
                  </div>
                  <time className="moderacion-foro-fecha" dateTime={pub.creadoEn}>
                    {formatearFechaForo(pub.creadoEn)}
                  </time>
                </div>

                <h2 className="moderacion-foro-titulo">{pub.tituloHilo}</h2>
                <p className="moderacion-foro-extracto">{pub.extractoContenido}</p>

                <div className="moderacion-foro-autor">
                  <span className="moderacion-foro-autor-nombre">{pub.autorNombre}</span>
                  <Insignia texto={ETIQUETAS_ROL_FORO[pub.autorRol]} tono={TONO_ROL_FORO[pub.autorRol]} />
                </div>

                {pub.oculto ? (
                  <div className="moderacion-foro-auditoria">
                    <p>
                      <strong>Motivo de ocultación:</strong> {pub.motivoOcultacion ?? 'Sin detalle'}
                    </p>
                    <p>
                      <strong>Moderado por:</strong> {pub.moderadoPorNombre ?? 'Técnico MSP'}
                      {pub.moderadoEn ? ` · ${formatearFechaForo(pub.moderadoEn)}` : ''}
                    </p>
                  </div>
                ) : null}

                <div className="moderacion-foro-acciones">
                  {!pub.oculto ? (
                    <Link className="moderacion-foro-enlace" to={`/foro/${pub.hiloId}`}>
                      Ver hilo
                    </Link>
                  ) : null}
                  {!pub.oculto ? (
                    <Boton
                      variante="secundario"
                      onClick={() => {
                        setErrorAccion(null)
                        setAccionActiva({ tipo: 'OCULTAR', publicacion: pub })
                      }}
                    >
                      Ocultar
                    </Boton>
                  ) : null}
                  {pub.autorRol === 'USUARIO_FORO' && pub.autorActivo ? (
                    <Boton
                      variante="secundario"
                      onClick={() => {
                        setErrorAccion(null)
                        setAccionActiva({ tipo: 'SUSPENDER', publicacion: pub })
                      }}
                    >
                      Suspender usuario del foro
                    </Boton>
                  ) : null}
                </div>
              </li>
            ))}
          </ul>

          {totalPaginas > 1 ? (
            <Paginador
              pagina={pagina}
              totalPaginas={totalPaginas}
              tamano={tamano}
              alCambiarPagina={setPagina}
              alCambiarTamano={(nuevoTamano) => {
                setTamano(nuevoTamano)
                setPagina(0)
              }}
            />
          ) : null}
        </>
      )}

      <ModalMotivoModeracion
        abierto={accionActiva !== null}
        titulo={
          accionActiva?.tipo === 'SUSPENDER'
            ? 'Suspender usuario del foro'
            : 'Ocultar publicación'
        }
        mensajeConfirmacion={
          accionActiva?.tipo === 'SUSPENDER'
            ? `¿Suspender la cuenta de ${accionActiva.publicacion.autorNombre}? No podrá iniciar sesión ni publicar, y en V2 no se puede reactivar.`
            : '¿Ocultar esta publicación? Dejará de verse en el foro y en V2 no se puede volver a mostrar.'
        }
        extracto={
          accionActiva?.tipo === 'OCULTAR' ? accionActiva.publicacion.extractoContenido : undefined
        }
        textoConfirmar={
          accionActiva?.tipo === 'SUSPENDER' ? 'Suspender cuenta' : 'Ocultar publicación'
        }
        enviando={enviandoAccion}
        errorServidor={errorAccion}
        alCancelar={() => {
          if (!enviandoAccion) {
            setAccionActiva(null)
            setErrorAccion(null)
          }
        }}
        alConfirmar={confirmarAccion}
      />
    </section>
  )
}
