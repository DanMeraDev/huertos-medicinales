import { useParams } from 'react-router'
import { DetalleHiloForoView } from '../features/foro/DetalleHiloForoView'

export function DetalleHiloForoPage() {
  const { id } = useParams()
  const hiloId = Number(id)

  return (
    <div
      className="pagina-detalle-foro"
      style={{
        maxWidth: 'var(--ancho-maximo, 1200px)',
        margin: '0 auto',
        width: '100%',
        padding: 'var(--espacio-4)',
      }}
    >
      {Number.isInteger(hiloId) && hiloId > 0 ? (
        <DetalleHiloForoView hiloId={hiloId} />
      ) : (
        <p role="alert">El hilo indicado no existe</p>
      )}
    </div>
  )
}
