import { Boton } from '../../components/Boton'
import type { FuenteAgua, TipoAbono, TipoSuelo } from './huertoApi'
import { OPCIONES_ABONO, OPCIONES_AGUA, OPCIONES_SUELO, type PestanaMovil } from './huertoOpciones'
import { OpcionVisualBoton } from './OpcionVisualBoton'

export interface SeccionSueloProps {
  visible: boolean
  tipoSuelo: TipoSuelo | null
  fuenteAgua: FuenteAgua | null
  tipoAbono: TipoAbono | null
  alCambiarTipoSuelo: (valor: TipoSuelo | null) => void
  alCambiarFuenteAgua: (valor: FuenteAgua | null) => void
  alCambiarTipoAbono: (valor: TipoAbono | null) => void
  alCambiarPestana: (valor: PestanaMovil) => void
}

export function SeccionSuelo({
  visible,
  tipoSuelo,
  fuenteAgua,
  tipoAbono,
  alCambiarTipoSuelo,
  alCambiarFuenteAgua,
  alCambiarTipoAbono,
  alCambiarPestana,
}: SeccionSueloProps) {
  return (
    <div className={visible ? 'huerto-columna' : 'huerto-columna huerto-seccion-oculta'}>
      <article className="huerto-tarjeta">
        <span className="huerto-seccion-paso">Sección 03 · Edafología y Riego</span>
        <h2 className="huerto-tarjeta-titulo">Suelo y Fuentes de Agua</h2>
        <p className="huerto-tarjeta-descripcion">
          Selecciona las condiciones edáficas y el sistema de riego predominante
        </p>

        <div className="huerto-grupo">
          <span className="huerto-grupo-etiqueta">Tipo de Suelo</span>
          <div className="huerto-chips-grid">
            {OPCIONES_SUELO.map((opcion) => (
              <OpcionVisualBoton
                key={opcion.valor}
                opcion={opcion}
                activo={tipoSuelo === opcion.valor}
                alSeleccionar={(valor) => alCambiarTipoSuelo(tipoSuelo === valor ? null : valor)}
              />
            ))}
          </div>
        </div>

        <div className="huerto-grupo">
          <span className="huerto-grupo-etiqueta">Fuente de Agua</span>
          <div className="huerto-chips-grid">
            {OPCIONES_AGUA.map((opcion) => (
              <OpcionVisualBoton
                key={opcion.valor}
                opcion={opcion}
                activo={fuenteAgua === opcion.valor}
                alSeleccionar={(valor) => alCambiarFuenteAgua(fuenteAgua === valor ? null : valor)}
              />
            ))}
          </div>
        </div>
      </article>

      <article className="huerto-tarjeta">
        <span className="huerto-seccion-paso">Sección 04 · Nutrición Orgánica</span>
        <h2 className="huerto-tarjeta-titulo">Abonos Naturales</h2>
        <p className="huerto-tarjeta-descripcion">
          Prácticas ancestrales y orgánicas de nutrición del suelo
        </p>

        <div className="huerto-chips-grid">
          {OPCIONES_ABONO.map((opcion) => (
            <OpcionVisualBoton
              key={opcion.valor}
              opcion={opcion}
              activo={tipoAbono === opcion.valor}
              alSeleccionar={(valor) => alCambiarTipoAbono(tipoAbono === valor ? null : valor)}
            />
          ))}
        </div>
      </article>

      <div className="huerto-acciones-movil">
        <Boton variante="secundario" onClick={() => alCambiarPestana('terreno')}>
          Anterior
        </Boton>
        <Boton onClick={() => alCambiarPestana('cerramiento')}>Siguiente</Boton>
      </div>
    </div>
  )
}
