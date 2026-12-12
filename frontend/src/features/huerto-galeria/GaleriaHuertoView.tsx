import { useCallback, useEffect, useId, useState, type FormEvent } from 'react'
import { ApiError } from '../../api/client'
import { urlFoto } from '../../api/fotos'
import { Boton } from '../../components/Boton'
import { CargadorImagen } from '../../components/CargadorImagen'
import { KintiGuia } from '../../components/KintiGuia'
import { Modal } from '../../components/Modal'
import { Notificacion } from '../../components/Notificacion'
import { VisorGaleriaHuerto, type MedioGaleriaItem } from '../../components/VisorGaleriaHuerto'
import {
  eliminarMedioHuerto,
  listarMiGaleriaHuerto,
  registrarVideoHuerto,
  subirFotoHuerto,
} from './huertoGaleriaApi'
import type { MedioGaleriaHuertoResponse } from './types'
import './GaleriaHuertoView.css'

const MAXIMO_ELEMENTOS = 10

type ModoCarga = 'foto' | 'video'

function aItemsVisor(medios: MedioGaleriaHuertoResponse[]): MedioGaleriaItem[] {
  return medios.map((medio) => ({
    id: medio.id,
    tipo: medio.tipo,
    rutaFoto: medio.rutaFoto,
    youtubeVideoId: medio.youtubeVideoId,
    descripcion: medio.descripcion,
    orden: medio.orden,
  }))
}

export function GaleriaHuertoView() {
  const idYoutube = useId()
  const idDescripcion = useId()

  const [medios, setMedios] = useState<MedioGaleriaHuertoResponse[]>([])
  const [cargando, setCargando] = useState(true)
  const [errorCarga, setErrorCarga] = useState<string | null>(null)
  const [modo, setModo] = useState<ModoCarga>('foto')
  const [archivo, setArchivo] = useState<File | null>(null)
  const [youtubeUrl, setYoutubeUrl] = useState('')
  const [descripcion, setDescripcion] = useState('')
  const [enviando, setEnviando] = useState(false)
  const [eliminando, setEliminando] = useState(false)
  const [notificacion, setNotificacion] = useState<{ tipo: 'exito' | 'error'; mensaje: string } | null>(null)
  const [indiceCarrusel, setIndiceCarrusel] = useState<number | null>(null)
  const [medioAEliminar, setMedioAEliminar] = useState<MedioGaleriaHuertoResponse | null>(null)

  const cargarGaleria = useCallback(async () => {
    setCargando(true)
    setErrorCarga(null)
    try {
      const lista = await listarMiGaleriaHuerto()
      setMedios(lista)
    } catch {
      setErrorCarga('No se pudo cargar la multimedia del huerto. Intenta de nuevo.')
    } finally {
      setCargando(false)
    }
  }, [])

  useEffect(() => {
    let activo = true
    listarMiGaleriaHuerto()
      .then((lista) => {
        if (activo) {
          setMedios(lista)
          setErrorCarga(null)
        }
      })
      .catch(() => {
        if (activo) {
          setErrorCarga('No se pudo cargar la multimedia del huerto. Intenta de nuevo.')
        }
      })
      .finally(() => {
        if (activo) {
          setCargando(false)
        }
      })
    return () => {
      activo = false
    }
  }, [])

  const estaLlena = medios.length >= MAXIMO_ELEMENTOS

  async function manejarSubidaFoto(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    if (!archivo || estaLlena || enviando) return

    setEnviando(true)
    setNotificacion(null)
    try {
      const creado = await subirFotoHuerto(archivo, descripcion)
      setMedios((previo) => [...previo, creado])
      setArchivo(null)
      setDescripcion('')
      setNotificacion({ tipo: 'exito', mensaje: 'Fotografía agregada a la galería.' })
    } catch (error) {
      const mensaje =
        error instanceof ApiError && error.detalle
          ? error.detalle
          : 'No se pudo subir la fotografía.'
      setNotificacion({ tipo: 'error', mensaje })
    } finally {
      setEnviando(false)
    }
  }

  async function manejarRegistroVideo(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    if (!youtubeUrl.trim() || estaLlena || enviando) return

    setEnviando(true)
    setNotificacion(null)
    try {
      const creado = await registrarVideoHuerto({
        youtubeUrl: youtubeUrl.trim(),
        descripcion: descripcion.trim() || undefined,
      })
      setMedios((previo) => [...previo, creado])
      setYoutubeUrl('')
      setDescripcion('')
      setNotificacion({ tipo: 'exito', mensaje: 'Video agregado a la galería.' })
    } catch (error) {
      const mensaje =
        error instanceof ApiError && error.detalle
          ? error.detalle
          : 'No se pudo registrar el video de YouTube.'
      setNotificacion({ tipo: 'error', mensaje })
    } finally {
      setEnviando(false)
    }
  }

  async function confirmarEliminacion() {
    if (!medioAEliminar || eliminando) return

    setEliminando(true)
    setNotificacion(null)
    try {
      await eliminarMedioHuerto(medioAEliminar.id)
      setMedios((previo) => previo.filter((item) => item.id !== medioAEliminar.id))
      setMedioAEliminar(null)
      setNotificacion({ tipo: 'exito', mensaje: 'Elemento eliminado de la galería.' })
    } catch (error) {
      const mensaje =
        error instanceof ApiError && error.detalle
          ? error.detalle
          : 'No se pudo eliminar el elemento.'
      setNotificacion({ tipo: 'error', mensaje })
    } finally {
      setEliminando(false)
    }
  }

  if (cargando) {
    return (
      <section className="galeria-huerto-estado" aria-live="polite">
        <p>Cargando multimedia del huerto...</p>
      </section>
    )
  }

  if (errorCarga) {
    return (
      <section className="galeria-huerto-estado" role="alert">
        <p>{errorCarga}</p>
        <Boton onClick={() => void cargarGaleria()}>Reintentar</Boton>
      </section>
    )
  }

  return (
    <div className="galeria-huerto-view">
      <div className="galeria-huerto-resumen">
        <h2 className="galeria-huerto-titulo">Multimedia del huerto</h2>
        <span className="galeria-huerto-contador">
          {medios.length} de {MAXIMO_ELEMENTOS} elementos multimedia
        </span>
      </div>

      {notificacion && <Notificacion tipo={notificacion.tipo} mensaje={notificacion.mensaje} />}

      {estaLlena && (
        <div role="status" className="galeria-huerto-limite">
          La galería está completa. Elimina un elemento para agregar otro.
        </div>
      )}

      <div className="galeria-huerto-selector" role="tablist" aria-label="Tipo de multimedia a agregar">
        <button
          type="button"
          role="tab"
          aria-selected={modo === 'foto'}
          className={`galeria-huerto-selector-boton${modo === 'foto' ? ' activo' : ''}`}
          onClick={() => setModo('foto')}
        >
          Subir fotografía
        </button>
        <button
          type="button"
          role="tab"
          aria-selected={modo === 'video'}
          className={`galeria-huerto-selector-boton${modo === 'video' ? ' activo' : ''}`}
          onClick={() => setModo('video')}
        >
          Agregar video de YouTube
        </button>
      </div>

      {modo === 'foto' ? (
        <form className="galeria-huerto-formulario" onSubmit={manejarSubidaFoto}>
          <CargadorImagen
            etiqueta="Fotografía del huerto"
            archivo={archivo}
            alCambiar={setArchivo}
          />
          <div className="galeria-huerto-campo">
            <label htmlFor={idDescripcion}>Descripción (opcional)</label>
            <input
              id={idDescripcion}
              type="text"
              maxLength={250}
              value={descripcion}
              onChange={(evento) => setDescripcion(evento.target.value)}
              placeholder="Ej. Bancales de manzanilla en floración"
              disabled={estaLlena || enviando}
            />
          </div>
          <Boton type="submit" disabled={!archivo || estaLlena || enviando}>
            {enviando ? 'Subiendo...' : 'Subir fotografía'}
          </Boton>
        </form>
      ) : (
        <form className="galeria-huerto-formulario" onSubmit={manejarRegistroVideo}>
          <div className="galeria-huerto-campo">
            <label htmlFor={idYoutube}>Enlace de YouTube</label>
            <input
              id={idYoutube}
              type="url"
              value={youtubeUrl}
              onChange={(evento) => setYoutubeUrl(evento.target.value)}
              placeholder="https://www.youtube.com/watch?v=..."
              disabled={estaLlena || enviando}
              required
            />
          </div>
          <div className="galeria-huerto-campo">
            <label htmlFor={idDescripcion}>Descripción (opcional)</label>
            <input
              id={idDescripcion}
              type="text"
              maxLength={250}
              value={descripcion}
              onChange={(evento) => setDescripcion(evento.target.value)}
              placeholder="Ej. Recorrido por el huerto comunitario"
              disabled={estaLlena || enviando}
            />
          </div>
          <Boton type="submit" disabled={!youtubeUrl.trim() || estaLlena || enviando}>
            {enviando ? 'Guardando...' : 'Agregar video'}
          </Boton>
        </form>
      )}

      {medios.length === 0 ? (
        <div className="galeria-huerto-vacio">
          <KintiGuia variante="vacio" tamano="md" />
          <p>Aún no hay fotos ni videos de este huerto.</p>
        </div>
      ) : (
        <ul className="galeria-huerto-rejilla">
          {medios.map((medio, indice) => {
            const rutaImagen = medio.tipo === 'FOTO' ? urlFoto(medio.rutaFoto) : null
            return (
              <li key={medio.id} className="galeria-huerto-tarjeta">
                <div className="galeria-huerto-miniatura">
                  {medio.tipo === 'FOTO' && rutaImagen ? (
                    <img
                      src={rutaImagen}
                      alt={medio.descripcion?.trim() || `Fotografía ${indice + 1}`}
                      className="galeria-huerto-miniatura-img"
                    />
                  ) : (
                    <div className="galeria-huerto-miniatura-video">
                      <span>Video de YouTube</span>
                    </div>
                  )}
                </div>
                <div className="galeria-huerto-tarjeta-cuerpo">
                  <span className="galeria-huerto-etiqueta">
                    {medio.tipo === 'FOTO' ? 'Fotografía' : 'Video de YouTube'}
                  </span>
                  {medio.descripcion && (
                    <p className="galeria-huerto-tarjeta-desc">{medio.descripcion}</p>
                  )}
                  <div className="galeria-huerto-tarjeta-acciones">
                    <Boton variante="secundario" onClick={() => setIndiceCarrusel(indice)}>
                      Ver en carrusel
                    </Boton>
                    <Boton variante="peligro" onClick={() => setMedioAEliminar(medio)}>
                      Eliminar
                    </Boton>
                  </div>
                </div>
              </li>
            )
          })}
        </ul>
      )}

      <Modal
        abierto={indiceCarrusel !== null}
        titulo="Galería multimedia del huerto"
        alCancelar={() => setIndiceCarrusel(null)}
        textoCancelar="Cerrar"
        cerrarConEscape
        cerrarAlTocarFondo
      >
        {indiceCarrusel !== null && (
          <VisorGaleriaHuerto items={aItemsVisor(medios)} indiceInicial={indiceCarrusel} />
        )}
      </Modal>

      <Modal
        abierto={medioAEliminar !== null}
        titulo="Eliminar elemento multimedia"
        alCancelar={() => setMedioAEliminar(null)}
        cerrarConEscape
        acciones={
          <Boton variante="peligro" onClick={() => void confirmarEliminacion()} disabled={eliminando}>
            {eliminando ? 'Eliminando...' : 'Confirmar eliminación'}
          </Boton>
        }
      >
        <p>¿Deseas eliminar este elemento de la galería del huerto?</p>
      </Modal>
    </div>
  )
}
