import { useCallback, useEffect, useId, useState, type FormEvent } from 'react'
import { Link, useLocation, useNavigate } from 'react-router'
import { ApiError } from '../../api/client'
import { useSesion } from '../../api/sesion'
import { Boton } from '../../components/Boton'
import { Insignia } from '../../components/Insignia'
import { KintiGuia } from '../../components/KintiGuia'
import { Notificacion } from '../../components/Notificacion'
import {
  obtenerHiloForo,
  obtenerHiloForoModeracion,
  ocultarHiloForo,
  ocultarMensajeForo,
  publicarRespuestaForo,
  suspenderUsuarioForo,
} from './foroApi'
import { ModalMotivoModeracion } from './ModalMotivoModeracion'
import {
  AVISO_EDUCATIVO_FORO,
  ETIQUETAS_CATEGORIA_FORO,
  ETIQUETAS_ROL_FORO,
  TONO_ROL_FORO,
  formatearFechaForo,
  type HiloForoDetalleResponse,
  type MensajeForoResponse,
} from './types'
import './DetalleHiloForoView.css'

type MensajeVistaDetalle = MensajeForoResponse & {
  autorId?: number
  autorActivo?: boolean
}

type HiloVistaDetalle = Omit<HiloForoDetalleResponse, 'mensajes'> & {
  autorId?: number
  autorActivo?: boolean
  mensajes: MensajeVistaDetalle[]
}

export interface DetalleHiloForoViewProps {
  hiloId: number
}

export function DetalleHiloForoView({ hiloId }: DetalleHiloForoViewProps) {
  const sesion = useSesion()
  const ubicacion = useLocation()
  const navegar = useNavigate()
  const idResponder = useId()
  const idErrorResponder = `${idResponder}-error`
  const idNotaOficial = `${idResponder}-nota-oficial`
  const esTecnicoMsp = sesion?.rol === 'TECNICO_MSP'

  const estadoRuta = ubicacion.state as { mensajeExito?: string } | null
  const [mensajeExito, setMensajeExito] = useState<string | null>(estadoRuta?.mensajeExito ?? null)
  const [hilo, setHilo] = useState<HiloVistaDetalle | null>(null)
  const [cargando, setCargando] = useState(true)
  const [noEncontrado, setNoEncontrado] = useState(false)
  const [errorCarga, setErrorCarga] = useState(false)

  const [contenidoRespuesta, setContenidoRespuesta] = useState('')
  const [errorRespuesta, setErrorRespuesta] = useState<string | null>(null)
  const [errorEnvio, setErrorEnvio] = useState<string | null>(null)
  const [enviando, setEnviando] = useState(false)
  const [avisoVisitante, setAvisoVisitante] = useState(false)
  const [esNotaOficialMsp, setEsNotaOficialMsp] = useState(false)
  const [accionModeracion, setAccionModeracion] = useState<
    | { tipo: 'OCULTAR_HILO'; id: number; extracto: string }
    | { tipo: 'OCULTAR_MENSAJE'; id: number; extracto: string }
    | { tipo: 'SUSPENDER'; autorId: number; autorNombre: string }
    | null
  >(null)
  const [enviandoModeracion, setEnviandoModeracion] = useState(false)
  const [errorModeracion, setErrorModeracion] = useState<string | null>(null)

  const cargarHilo = useCallback((activoRef?: { current: boolean }) => {
    const solicitud = esTecnicoMsp ? obtenerHiloForoModeracion(hiloId) : obtenerHiloForo(hiloId)
    solicitud
      .then((datos) => {
        if (activoRef && !activoRef.current) return
        setHilo(datos)
        setErrorCarga(false)
        setNoEncontrado(false)
      })
      .catch((error) => {
        if (activoRef && !activoRef.current) return
        if (error instanceof ApiError && error.status === 404) {
          setNoEncontrado(true)
        } else {
          setErrorCarga(true)
        }
      })
      .finally(() => {
        if (activoRef && !activoRef.current) return
        setCargando(false)
      })
  }, [hiloId, esTecnicoMsp])

  useEffect(() => {
    const activoRef = { current: true }
    cargarHilo(activoRef)
  
  return () => {
      activoRef.current = false
    }
  }, [cargarHilo])

  function reintentarCarga() {
    setCargando(true)
    setErrorCarga(false)
    setNoEncontrado(false)
    cargarHilo()
  }

  async function manejarEnvioRespuesta(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    setErrorRespuesta(null)
    setErrorEnvio(null)

    if (!sesion) {
      setAvisoVisitante(true)
      return
    }

    const limpio = contenidoRespuesta.trim()
    if (!limpio) {
      setErrorRespuesta('El contenido es obligatorio')
      return
    }
    if (limpio.length < 10 || limpio.length > 2000) {
      setErrorRespuesta('El contenido debe tener entre 10 y 2000 caracteres')
      return
    }

    setEnviando(true)
    try {
      const nueva = await publicarRespuestaForo(hiloId, {
        contenido: limpio,
        ...(esTecnicoMsp ? { esNotaOficialMsp } : {}),
      })
      setHilo((actual) => (actual ? { ...actual, mensajes: [...actual.mensajes, nueva] } : actual))
      setContenidoRespuesta('')
      setEsNotaOficialMsp(false)
      setMensajeExito('Tu respuesta fue publicada.')
    } catch (error) {
      if (error instanceof ApiError) {
        if (error.errores?.contenido) {
          setErrorRespuesta(error.errores.contenido)
        } else {
          setErrorEnvio(error.detalle ?? 'No se pudo publicar la respuesta.')
        }
      } else {
        setErrorEnvio('No se pudo publicar la respuesta.')
      }
    } finally {
      setEnviando(false)
    }
  }

  async function confirmarModeracion(motivo: string) {
    if (!accionModeracion) return
    setEnviandoModeracion(true)
    setErrorModeracion(null)
    try {
      if (accionModeracion.tipo === 'OCULTAR_HILO') {
        await ocultarHiloForo(accionModeracion.id, { motivo })
        setAccionModeracion(null)
        navegar('/foro', { state: { mensajeExito: 'Publicación ocultada.' } })
        return
      } else if (accionModeracion.tipo === 'OCULTAR_MENSAJE') {
        const idOculto = accionModeracion.id
        await ocultarMensajeForo(idOculto, { motivo })
        setHilo((actual) =>
          actual
            ? { ...actual, mensajes: actual.mensajes.filter((m) => m.id !== idOculto) }
            : actual,
        )
        setMensajeExito('Publicación ocultada.')
      } else {
        const { autorId, autorNombre } = accionModeracion
        await suspenderUsuarioForo(autorId, { motivo })
        setHilo((actual) =>
          actual
            ? {
                ...actual,
                autorActivo: actual.autorId === autorId ? false : actual.autorActivo,
                mensajes: actual.mensajes.map((m) =>
                  m.autorId === autorId ? { ...m, autorActivo: false } : m,
                ),
              }
            : actual,
        )
        const sufijo = autorNombre.endsWith('.') ? '' : '.'
        setMensajeExito(`Cuenta suspendida: ${autorNombre}${sufijo}`)
      }
      setAccionModeracion(null)
    } catch (error) {
      if (error instanceof ApiError) {
        setErrorModeracion(error.errores?.motivo ?? error.detalle ?? error.message)
      } else {
        setErrorModeracion('No se pudo completar la acción de moderación.')
      }
    } finally {
      setEnviandoModeracion(false)
    }
  }

  return (
    <div className="detalle-foro-contenedor">
      <div className="foro-aviso-educativo" role="note">
        <KintiGuia variante="dia" tamano="sm" />
        <p className="foro-aviso-educativo-texto">{AVISO_EDUCATIVO_FORO}</p>
      </div>

      <Link to="/foro" className="detalle-foro-volver">
        Volver al foro
      </Link>

      {mensajeExito && <Notificacion tipo="exito" mensaje={mensajeExito} />}

      {cargando ? (
        <div role="status" className="foro-estado-caja">
          Cargando consulta…
        </div>
      ) : noEncontrado ? (
        <div className="foro-estado-caja">
          <KintiGuia variante="vacio" tamano="md" />
          <p className="foro-estado-texto">El hilo indicado no existe</p>
        </div>
      ) : errorCarga || !hilo ? (
        <div className="foro-estado-caja">
          <Notificacion tipo="error" mensaje="No se pudo cargar el foro." />
          <Boton variante="secundario" onClick={reintentarCarga}>
            Reintentar
          </Boton>
        </div>
      ) : (
        <>
          <article className="detalle-foro-hilo">
            <div className="detalle-foro-metadatos">
              <Insignia texto={ETIQUETAS_CATEGORIA_FORO[hilo.categoria]} tono="neutro" />
              <time dateTime={hilo.creadoEn} className="foro-fecha">
                {formatearFechaForo(hilo.creadoEn)}
              </time>
            </div>

            <h1 className="detalle-foro-titulo">{hilo.titulo}</h1>

            <div className="detalle-foro-autor-fila">
              <div className="foro-autor-bloque">
                <span>{hilo.autorNombre}</span>
                <Insignia
                  texto={ETIQUETAS_ROL_FORO[hilo.autorRol]}
                  tono={TONO_ROL_FORO[hilo.autorRol]}
                />
                {esTecnicoMsp && hilo.autorActivo === false && (
                  <Insignia texto="Cuenta suspendida" tono="error" />
                )}
              </div>
              {esTecnicoMsp && (
                <div className="detalle-foro-acciones-msp">
                  <Boton
                    variante="secundario"
                    onClick={() => {
                      setErrorModeracion(null)
                      setAccionModeracion({
                        tipo: 'OCULTAR_HILO',
                        id: hilo.id,
                        extracto: hilo.titulo,
                      })
                    }}
                  >
                    Ocultar
                  </Boton>
                  {hilo.autorRol === 'USUARIO_FORO' &&
                    hilo.autorActivo === true &&
                    hilo.autorId !== undefined && (
                      <Boton
                        variante="secundario"
                        onClick={() => {
                          setErrorModeracion(null)
                          setAccionModeracion({
                            tipo: 'SUSPENDER',
                            autorId: hilo.autorId!,
                            autorNombre: hilo.autorNombre,
                          })
                        }}
                      >
                        Suspender usuario del foro
                      </Boton>
                    )}
                </div>
              )}
            </div>

            <p className="detalle-foro-contenido">{hilo.contenido}</p>
          </article>

          <section aria-label="Respuestas" className="detalle-foro-respuestas">
            <h2 className="detalle-foro-subtitulo">
              Respuestas ({hilo.mensajes.length})
            </h2>

            {hilo.mensajes.length === 0 ? (
              <p className="detalle-foro-sin-respuestas">
                Aún no hay respuestas en esta consulta.
              </p>
            ) : (
              <ul className="detalle-foro-lista-mensajes">
                {hilo.mensajes.map((mensaje) => (
                  <li
                    key={mensaje.id}
                    className={
                      mensaje.esNotaOficialMsp
                        ? 'detalle-foro-mensaje detalle-foro-mensaje-oficial'
                        : 'detalle-foro-mensaje'
                    }
                  >
                    <div className="detalle-foro-mensaje-cabecera">
                      <div className="foro-autor-bloque">
                        <span>{mensaje.autorNombre}</span>
                        <Insignia
                          texto={ETIQUETAS_ROL_FORO[mensaje.autorRol]}
                          tono={TONO_ROL_FORO[mensaje.autorRol]}
                        />
                        {mensaje.esNotaOficialMsp && (
                          <Insignia texto="Nota Oficial MSP" tono="exito" />
                        )}
                        {esTecnicoMsp && mensaje.autorActivo === false && (
                          <Insignia texto="Cuenta suspendida" tono="error" />
                        )}
                      </div>
                      <time dateTime={mensaje.creadoEn} className="foro-fecha">
                        {formatearFechaForo(mensaje.creadoEn)}
                      </time>
                    </div>
                    <p className="detalle-foro-contenido">{mensaje.contenido}</p>
                    {esTecnicoMsp && (
                      <div className="detalle-foro-acciones-msp">
                        <Boton
                          variante="secundario"
                          onClick={() => {
                            setErrorModeracion(null)
                            setAccionModeracion({
                              tipo: 'OCULTAR_MENSAJE',
                              id: mensaje.id,
                              extracto: mensaje.contenido,
                            })
                          }}
                        >
                          Ocultar
                        </Boton>
                        {mensaje.autorRol === 'USUARIO_FORO' &&
                          mensaje.autorActivo === true &&
                          mensaje.autorId !== undefined && (
                            <Boton
                              variante="secundario"
                              onClick={() => {
                                setErrorModeracion(null)
                                setAccionModeracion({
                                  tipo: 'SUSPENDER',
                                  autorId: mensaje.autorId!,
                                  autorNombre: mensaje.autorNombre,
                                })
                              }}
                            >
                              Suspender usuario del foro
                            </Boton>
                          )}
                      </div>
                    )}
                  </li>
                ))}
              </ul>
            )}
          </section>

          <section aria-label="Responder consulta" className="detalle-foro-responder">
            <form onSubmit={manejarEnvioRespuesta} noValidate className="detalle-foro-formulario">
              {errorEnvio && <Notificacion tipo="error" mensaje={errorEnvio} />}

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

              <div className="campo">
                <div className="crear-hilo-etiqueta-fila">
                  <label htmlFor={idResponder} className="campo-etiqueta">
                    Responder
                  </label>
                  <span className="crear-hilo-contador">{contenidoRespuesta.length} / 2000</span>
                </div>
                <textarea
                  id={idResponder}
                  className="campo-control crear-hilo-textarea"
                  rows={4}
                  maxLength={2000}
                  value={contenidoRespuesta}
                  onChange={(evento) => setContenidoRespuesta(evento.target.value)}
                  aria-invalid={Boolean(errorRespuesta)}
                  aria-describedby={errorRespuesta ? idErrorResponder : undefined}
                />
                {errorRespuesta && (
                  <span id={idErrorResponder} className="campo-error">
                    {errorRespuesta}
                  </span>
                )}
              </div>

              {esTecnicoMsp && (
                <label htmlFor={idNotaOficial} className="detalle-foro-casilla-oficial">
                  <input
                    id={idNotaOficial}
                    type="checkbox"
                    checked={esNotaOficialMsp}
                    onChange={(evento) => setEsNotaOficialMsp(evento.target.checked)}
                    disabled={enviando}
                  />
                  <span>Publicar como Nota Oficial MSP</span>
                </label>
              )}

              <div>
                <Boton type="submit" disabled={enviando}>
                  {enviando ? 'Publicando…' : 'Publicar respuesta'}
                </Boton>
              </div>
            </form>
          </section>
        </>
      )}

      <ModalMotivoModeracion
        abierto={accionModeracion !== null}
        titulo={
          accionModeracion?.tipo === 'SUSPENDER'
            ? 'Suspender usuario del foro'
            : 'Ocultar publicación'
        }
        mensajeConfirmacion={
          accionModeracion?.tipo === 'SUSPENDER'
            ? `¿Suspender la cuenta de ${accionModeracion.autorNombre}? No podrá iniciar sesión ni publicar, y en V2 no se puede reactivar.`
            : '¿Ocultar esta publicación? Dejará de verse en el foro y en V2 no se puede volver a mostrar.'
        }
        extracto={
          accionModeracion && accionModeracion.tipo !== 'SUSPENDER'
            ? accionModeracion.extracto
            : undefined
        }
        textoConfirmar={
          accionModeracion?.tipo === 'SUSPENDER' ? 'Suspender cuenta' : 'Ocultar publicación'
        }
        enviando={enviandoModeracion}
        errorServidor={errorModeracion}
        alCancelar={() => {
          if (!enviandoModeracion) {
            setAccionModeracion(null)
            setErrorModeracion(null)
          }
        }}
        alConfirmar={confirmarModeracion}
      />
    </div>
  )
}
