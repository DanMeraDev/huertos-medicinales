import { Boton } from '../../components/Boton'
import { MapaUbicacion } from '../../components/MapaUbicacion'
import { Modal } from '../../components/Modal'
import type { DirectorioComunidadResponse } from './comunidadesPublicoApi'
import './MapaComunidadModal.css'

export interface MapaComunidadModalProps {
  comunidad: DirectorioComunidadResponse | null
  alCerrar: () => void
}

const LATITUD_MIN_ECUADOR = -5.2
const LATITUD_MAX_ECUADOR = 2
const LONGITUD_MIN_ECUADOR = -92.4
const LONGITUD_MAX_ECUADOR = -75

function tieneCoordenadasEnEcuador(latitud: number | null, longitud: number | null): boolean {
  return (
    latitud !== null &&
    longitud !== null &&
    Number.isFinite(latitud) &&
    Number.isFinite(longitud) &&
    latitud >= LATITUD_MIN_ECUADOR &&
    latitud <= LATITUD_MAX_ECUADOR &&
    longitud >= LONGITUD_MIN_ECUADOR &&
    longitud <= LONGITUD_MAX_ECUADOR
  )
}

export function MapaComunidadModal({ comunidad, alCerrar }: MapaComunidadModalProps) {
  if (!comunidad) return null

  const coordenadasValidas = tieneCoordenadasEnEcuador(comunidad.latitud, comunidad.longitud)

  return (
    <Modal
      abierto={true}
      titulo={`Ubicación Territorial - ${comunidad.nombre}`}
      alCancelar={alCerrar}
      acciones={
        <div className="mapa-modal-acciones">
          <Boton variante="secundario" onClick={alCerrar}>
            Cerrar
          </Boton>
        </div>
      }
    >
      <div className="mapa-modal-ficha">
        <div className="mapa-modal-ficha-item">
          <span className="mapa-modal-ficha-etiqueta">Provincia:</span>
          <span className="mapa-modal-ficha-valor">{comunidad.provincia}</span>
        </div>
        <div className="mapa-modal-ficha-item">
          <span className="mapa-modal-ficha-etiqueta">Parroquia:</span>
          <span className="mapa-modal-ficha-valor">{comunidad.parroquia}</span>
        </div>
        <div className="mapa-modal-ficha-item">
          <span className="mapa-modal-ficha-etiqueta">Dirección exacta:</span>
          <span className="mapa-modal-ficha-valor">{comunidad.direccion}</span>
        </div>
        <div className="mapa-modal-ficha-item">
          <span className="mapa-modal-ficha-etiqueta">Altitud:</span>
          <span className="mapa-modal-ficha-valor">
            {comunidad.altitudMsnm !== null ? `${comunidad.altitudMsnm} msnm` : 'No registrada'}
          </span>
        </div>
      </div>

      <div className="mapa-modal-visor">
        {coordenadasValidas ? (
          <MapaUbicacion
            latitud={String(comunidad.latitud)}
            longitud={String(comunidad.longitud)}
            etiqueta={`Mapa de ${comunidad.nombre}`}
          />
        ) : (
          <div className="mapa-modal-pendiente">
            Ubicación en mapa en proceso de georreferenciación
          </div>
        )}
      </div>
    </Modal>
  )
}
