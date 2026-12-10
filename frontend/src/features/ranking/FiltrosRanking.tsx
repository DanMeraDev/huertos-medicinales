import { Boton } from '../../components/Boton'
import { Selector, type OpcionSelector } from '../../components/Selector'
import {
  ETIQUETAS_DISENO_PRINCIPAL,
  ETIQUETAS_TIPO_HUERTO,
  type DisenoPrincipal,
  type FiltrosRankingComunidades,
  type TipoHuerto,
} from './types'
import './FiltrosRanking.css'

export interface FiltrosRankingProps {
  filtros: FiltrosRankingComunidades
  alCambiar: (filtros: FiltrosRankingComunidades) => void
  total: number | null
}

const TODOS = 'TODOS'

function crearOpciones(etiquetas: Record<string, string>): OpcionSelector[] {
  return [
    { valor: TODOS, etiqueta: 'Todos' },
    ...Object.entries(etiquetas).map(([valor, etiqueta]) => ({ valor, etiqueta })),
  ]
}

const OPCIONES_TIPO_HUERTO = crearOpciones(ETIQUETAS_TIPO_HUERTO)
const OPCIONES_DISENO_PRINCIPAL = crearOpciones(ETIQUETAS_DISENO_PRINCIPAL)

export function FiltrosRanking({ filtros, alCambiar, total }: FiltrosRankingProps) {
  const hayFiltros = Boolean(filtros.tipoHuerto || filtros.disenoPrincipal)

  return (
    <section className="filtros-ranking" aria-label="Filtros del ranking">
      <div className="filtros-ranking-campos">
        <Selector
          etiqueta="Tipo de huerto"
          opciones={OPCIONES_TIPO_HUERTO}
          valor={filtros.tipoHuerto ?? TODOS}
          alCambiar={(valor) =>
            alCambiar({ ...filtros, tipoHuerto: valor === TODOS ? undefined : (valor as TipoHuerto) })
          }
        />
        <Selector
          etiqueta="Diseño principal"
          opciones={OPCIONES_DISENO_PRINCIPAL}
          valor={filtros.disenoPrincipal ?? TODOS}
          alCambiar={(valor) =>
            alCambiar({ ...filtros, disenoPrincipal: valor === TODOS ? undefined : (valor as DisenoPrincipal) })
          }
        />
        {hayFiltros && (
          <Boton variante="secundario" onClick={() => alCambiar({})}>
            Limpiar filtros
          </Boton>
        )}
      </div>
      <p className="filtros-ranking-total" aria-live="polite">
        {total !== null && `Mostrando ${total} comunidades`}
      </p>
    </section>
  )
}
