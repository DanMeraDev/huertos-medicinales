import { ListaForoView } from '../features/foro/ListaForoView'

export function ForoPage() {
  return (
    <div
      className="pagina-foro"
      style={{
        maxWidth: 'var(--ancho-maximo, 1200px)',
        margin: '0 auto',
        width: '100%',
        padding: 'var(--espacio-4)',
      }}
    >
      <h1
        style={{
          fontSize: '1.75rem',
          fontWeight: 700,
          color: 'var(--color-texto)',
          marginBottom: 'var(--espacio-4)',
        }}
      >
        Foro Comunitario
      </h1>
      <ListaForoView />
    </div>
  )
}
