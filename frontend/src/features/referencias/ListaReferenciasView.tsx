import { useEffect, useState } from 'react'
import { Boton } from '../../components/Boton'
import { Notificacion } from '../../components/Notificacion'
import {
  listarReferenciasBibliograficas,
  type ReferenciaBibliograficaResponse,
} from './referenciasApi'
import './ListaReferenciasView.css'

type EstadoCarga =
  | { tipo: 'cargando' }
  | { tipo: 'lista'; referencias: ReferenciaBibliograficaResponse[] }
  | { tipo: 'error' }

export function ListaReferenciasView() {
  const [estado, setEstado] = useState<EstadoCarga>({ tipo: 'cargando' })
  const [intento, setIntento] = useState(0)

  useEffect(() => {
    let vigente = true
    listarReferenciasBibliograficas()
      .then((datos) => {
        if (!vigente) return
        const ordenadas = [...datos].sort((a, b) =>
          a.referenciaApa.localeCompare(b.referenciaApa, 'es', { sensitivity: 'base' }),
        )
        setEstado({ tipo: 'lista', referencias: ordenadas })
      })
      .catch(() => {
        if (!vigente) return
        setEstado({ tipo: 'error' })
      })
    return () => {
      vigente = false
    }
  }, [intento])

  function reintentar() {
    setEstado({ tipo: 'cargando' })
    setIntento((prev) => prev + 1)
  }

  return (
    <section className="referencias-vista" aria-labelledby="titulo-referencias">
      <header className="referencias-encabezado">
        <h1 id="titulo-referencias" className="referencias-titulo">
          Referencias bibliográficas
        </h1>
        <p className="referencias-subtitulo">
          Fuentes oficiales y bibliografía científica que respaldan las fichas de plantas, saberes ancestrales y calendario lunar.
        </p>
      </header>

      {estado.tipo === 'cargando' && (
        <p className="referencias-estado" role="status">
          Cargando referencias bibliográficas…
        </p>
      )}

      {estado.tipo === 'error' && (
        <div className="referencias-error">
          <Notificacion
            tipo="error"
            mensaje="No se pudieron cargar las referencias. Intenta de nuevo."
          />
          <Boton variante="secundario" onClick={reintentar}>
            Reintentar
          </Boton>
        </div>
      )}

      {estado.tipo === 'lista' && estado.referencias.length === 0 && (
        <p className="referencias-estado">Aún no hay referencias registradas.</p>
      )}

      {estado.tipo === 'lista' && estado.referencias.length > 0 && (
        <ul className="referencias-lista">
          {estado.referencias.map((referencia) => (
            <li key={referencia.referenciaApa} className="referencias-item">
              <p className="referencias-apa">{referencia.referenciaApa}</p>
              <span className="referencias-uso">{referencia.detalleUso}</span>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}