import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { Boton } from '../components/Boton'
import { Notificacion } from '../components/Notificacion'
import { FiltrosRanking } from '../features/ranking/FiltrosRanking'
import { PodioComunidades } from '../features/ranking/PodioComunidades'
import { TablaRankingComunidades } from '../features/ranking/TablaRankingComunidades'
import { obtenerRankingComunidades } from '../features/ranking/rankingApi'
import type { FiltrosRankingComunidades, RankingComunidad } from '../features/ranking/types'
import { ConsejoKinti } from '../components/ConsejoKinti'
import './RankingComunidadesPage.css'

export function RankingComunidadesPage() {
  const [filtros, setFiltros] = useState<FiltrosRankingComunidades>({})
  const [comunidades, setComunidades] = useState<RankingComunidad[]>([])
  const [estado, setEstado] = useState<'cargando' | 'listo' | 'error'>('cargando')

  useEffect(() => {
    let vigente = true

    obtenerRankingComunidades(filtros)
      .then((datos) => {
        if (vigente) {
          setComunidades(datos)
          setEstado('listo')
        }
      })
      .catch(() => {
        if (vigente) {
          setEstado('error')
        }
      })

    return () => {
      vigente = false
    }
  }, [filtros])

  const cargarRanking = (nuevosFiltros: FiltrosRankingComunidades) => {
    setEstado('cargando')
    setFiltros(nuevosFiltros)
  }

  const cargando = estado === 'cargando'
  const hayComunidades = estado === 'listo' && comunidades.length > 0
  const sinComunidades = estado === 'listo' && comunidades.length === 0
  const hayFiltros = Boolean(filtros.tipoHuerto || filtros.disenoPrincipal)

  return (
    <div className="ranking-pagina">
      <header className="ranking-pagina-cabecera">
        <h1 className="ranking-pagina-titulo">Ranking General de Comunidades</h1>
        <p className="ranking-pagina-subtitulo">
          Tabla de posiciones de comunidades de huertos medicinales en Ecuador, visualizando los puntos acumulados por actividades oficiales y saberes ancestrales.
        </p>
        <p className="ranking-pagina-formula">
          El puntaje se calcula dividiendo los puntos acumulados de la comunidad entre sus voluntarios activos (mínimo 1) para comparar de forma justa a huertos pequeños y grandes.
        </p>
      </header>

      <ConsejoKinti
        variante="celebracion"
        mensaje="¡Cada labor en el huerto suma! Así van las comunidades más activas del país."
      />

      <nav className="ranking-pestanas" aria-label="Selector de ranking">
        <Link to="/ranking/comunidades" className="ranking-pestana ranking-pestana-activa">
          🏡 Ranking de Comunidades
        </Link>
        <Link to="/ranking/voluntarios" className="ranking-pestana">
          🏅 Ranking de Voluntarios
        </Link>
      </nav>

      <FiltrosRanking
        filtros={filtros}
        alCambiar={cargarRanking}
        total={estado === 'listo' ? comunidades.length : null}
      />

      {cargando && (
        <p className="ranking-pagina-estado" role="status">
          Cargando ranking…
        </p>
      )}

      {estado === 'error' && (
        <div className="ranking-pagina-error">
          <Notificacion tipo="error" mensaje="No se pudo cargar el ranking. Intenta de nuevo." />
          <Boton onClick={() => cargarRanking({ ...filtros })}>Reintentar</Boton>
        </div>
      )}

      {sinComunidades && (
        <p className="ranking-pagina-estado" role="status">
          {hayFiltros ? 'No hay comunidades con esos filtros.' : 'Aún no hay comunidades en el ranking.'}
        </p>
      )}

      {(cargando || hayComunidades) && (
        <div className="ranking-pagina-contenido">
          {hayComunidades && <PodioComunidades comunidades={comunidades} />}
          <TablaRankingComunidades comunidades={comunidades} cargando={cargando} />
        </div>
      )}
    </div>
  )
}
