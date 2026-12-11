import { useEffect, useState, type KeyboardEvent } from 'react'
import { urlFoto } from '../../api/fotos'
import { Boton } from '../../components/Boton'
import { Insignia } from '../../components/Insignia'
import { KintiGuia } from '../../components/KintiGuia'
import { Modal } from '../../components/Modal'
import {
  obtenerGaleriaPublicaComunidad,
  type DirectorioComunidadResponse,
  type MedioGaleriaPublica,
} from './comunidadesPublicoApi'
import { etiquetaDisenoPrincipal, etiquetaTipoCerca, etiquetaTipoHuerto } from './etiquetas'
import './FichaComunidadMapaModal.css'

export interface FichaComunidadMapaModalProps {
  comunidad: DirectorioComunidadResponse | null
  alCerrar: () => void
}

function MedioVisual({
  medio,
  nombreComunidad,
}: {
  medio: MedioGaleriaPublica
  nombreComunidad: string
}) {
  const [falloImagen, setFalloImagen] = useState(false)

  if (medio.tipo === 'FOTO') {
    const src = urlFoto(medio.rutaFoto)
    if (!src || falloImagen) {
      return (
        <>
          <KintiGuia variante="alerta" tamano="md" />
          <p>Este contenido no está disponible en este momento :(</p>
        </>
      )
    }
    return (
      <>
        <img
          src={src}
          alt={medio.descripcion ?? `Fotografía del huerto de ${nombreComunidad}`}
          className="ficha-mapa-imagen"
          onError={() => setFalloImagen(true)}
        />
        {medio.descripcion && <p>{medio.descripcion}</p>}
      </>
    )
  }

  if (!medio.youtubeVideoId) {
    return (
      <>
        <KintiGuia variante="alerta" tamano="md" />
        <p>Este contenido no está disponible en este momento :(</p>
      </>
    )
  }

  return (
    <>
      <iframe
        src={`https://www.youtube-nocookie.com/embed/${medio.youtubeVideoId}`}
        title={medio.descripcion ?? `Video del huerto de ${nombreComunidad}`}
        className="ficha-mapa-video"
        allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
        allowFullScreen
      />
      {medio.descripcion && <p>{medio.descripcion}</p>}
    </>
  )
}

function ModalFichaInterno({
  comunidad,
  alCerrar,
}: {
  comunidad: DirectorioComunidadResponse
  alCerrar: () => void
}) {
  const [medios, setMedios] = useState<MedioGaleriaPublica[]>([])
  const [cargandoGaleria, setCargandoGaleria] = useState(true)
  const [errorGaleria, setErrorGaleria] = useState(false)
  const [viendoCarrusel, setViendoCarrusel] = useState(false)
  const [indiceCarrusel, setIndiceCarrusel] = useState(0)

  useEffect(() => {
    let activo = true
    obtenerGaleriaPublicaComunidad(comunidad.id)
      .then((lista) => {
        if (!activo) return
        setMedios(lista)
      })
      .catch(() => {
        if (!activo) return
        setErrorGaleria(true)
      })
      .finally(() => {
        if (!activo) return
        setCargandoGaleria(false)
      })

    return () => {
      activo = false
    }
  }, [comunidad.id])

  const cercaLegible = etiquetaTipoCerca(comunidad.tipoCerca)
  const medioDestacado = medios[0] ?? null
  const medioActual = medios[indiceCarrusel] ?? null

  function irAnterior() {
    setIndiceCarrusel((actual) => (actual === 0 ? medios.length - 1 : actual - 1))
  }

  function irSiguiente() {
    setIndiceCarrusel((actual) => (actual === medios.length - 1 ? 0 : actual + 1))
  }

  function manejarTeclasCarrusel(evento: KeyboardEvent<HTMLDivElement>) {
    if (evento.key === 'ArrowLeft') irAnterior()
    if (evento.key === 'ArrowRight') irSiguiente()
  }

  return (
    <Modal
      abierto={true}
      titulo={comunidad.nombre}
      alCancelar={alCerrar}
      textoCancelar="Cerrar"
      cerrarConEscape={true}
      cerrarAlTocarFondo={true}
      acciones={
        viendoCarrusel ? (
          <Boton variante="secundario" onClick={() => setViendoCarrusel(false)}>
            Volver a la ficha
          </Boton>
        ) : (
          <Boton
            disabled={cargandoGaleria || errorGaleria || medios.length === 0}
            onClick={() => setViendoCarrusel(true)}
          >
            Ver galería completa
          </Boton>
        )
      }
    >
      {viendoCarrusel && medioActual ? (
        <div className="ficha-mapa-carrusel" onKeyDown={manejarTeclasCarrusel}>
          <MedioVisual key={medioActual.id} medio={medioActual} nombreComunidad={comunidad.nombre} />
          <div className="ficha-mapa-carrusel-controles">
            <Boton variante="secundario" onClick={irAnterior}>
              Anterior
            </Boton>
            <span className="ficha-mapa-carrusel-contador">
              {indiceCarrusel + 1} / {medios.length}
            </span>
            <Boton variante="secundario" onClick={irSiguiente}>
              Siguiente
            </Boton>
          </div>
        </div>
      ) : (
        <div className="ficha-mapa-grid">
          <div className="ficha-mapa-multimedia">
            {cargandoGaleria ? (
              <p role="status">Cargando multimedia…</p>
            ) : errorGaleria ? (
              <>
                <KintiGuia variante="alerta" tamano="md" />
                <p>Este contenido no está disponible en este momento :(</p>
              </>
            ) : medioDestacado ? (
              <MedioVisual key={medioDestacado.id} medio={medioDestacado} nombreComunidad={comunidad.nombre} />
            ) : (
              <>
                <KintiGuia variante="vacio" tamano="md" />
                <p>Esta comunidad aún no ha subido multimedia</p>
              </>
            )}
          </div>

          <div className="ficha-mapa-datos">
            <div className="ficha-mapa-dato">
              <span className="ficha-mapa-etiqueta">Responsable:</span>
              <span>{comunidad.nombreResponsable}</span>
            </div>
            <div className="ficha-mapa-dato">
              <span className="ficha-mapa-etiqueta">Miembros activos:</span>
              <Insignia texto={String(comunidad.totalMiembros)} tono="exito" />
            </div>
            <div className="ficha-mapa-dato">
              <span className="ficha-mapa-etiqueta">Ubicación:</span>
              <span>
                {comunidad.provincia}, {comunidad.parroquia} — {comunidad.direccion} (
                {comunidad.altitudMsnm !== null ? `${comunidad.altitudMsnm} msnm` : 'Altitud no registrada'})
              </span>
            </div>
            <div className="ficha-mapa-dato">
              <span className="ficha-mapa-etiqueta">Tipo de huerto:</span>
              <span>{etiquetaTipoHuerto(comunidad.tipoHuerto)}</span>
            </div>
            <div className="ficha-mapa-dato">
              <span className="ficha-mapa-etiqueta">Diseño principal:</span>
              <span>{etiquetaDisenoPrincipal(comunidad.disenoPrincipal)}</span>
            </div>
            {cercaLegible && (
              <div className="ficha-mapa-dato">
                <span className="ficha-mapa-etiqueta">Tipo de cerca:</span>
                <span>{cercaLegible}</span>
              </div>
            )}
            <div className="ficha-mapa-dato">
              <span className="ficha-mapa-etiqueta">Teléfono:</span>
              <a href={`tel:${comunidad.telefonoContacto}`} className="ficha-mapa-enlace">
                {comunidad.telefonoContacto}
              </a>
            </div>
            <div className="ficha-mapa-dato">
              <span className="ficha-mapa-etiqueta">Correo:</span>
              <a href={`mailto:${comunidad.correoContacto}`} className="ficha-mapa-enlace">
                {comunidad.correoContacto}
              </a>
            </div>
          </div>
        </div>
      )}
    </Modal>
  )
}

export function FichaComunidadMapaModal({ comunidad, alCerrar }: FichaComunidadMapaModalProps) {
  if (!comunidad) return null
  return <ModalFichaInterno key={comunidad.id} comunidad={comunidad} alCerrar={alCerrar} />
}
