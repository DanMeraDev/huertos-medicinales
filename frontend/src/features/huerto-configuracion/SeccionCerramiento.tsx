import { Boton } from '../../components/Boton'
import { CampoTexto } from '../../components/CampoTexto'
import type { TipoCerca } from './huertoApi'
import { OPCIONES_CERCA, type PestanaMovil } from './huertoOpciones'
import { OpcionVisualBoton } from './OpcionVisualBoton'

export interface SeccionCerramientoProps {
  visible: boolean
  tipoCerca: TipoCerca | null
  detalleCerca: string
  areaEnRangoMsp: boolean
  areaCompatibleSubhuertos: boolean
  guardando: boolean
  alCambiarTipoCerca: (valor: TipoCerca | null) => void
  alCambiarDetalleCerca: (valor: string) => void
  alGuardar: () => void
  alCambiarPestana: (valor: PestanaMovil) => void
}

export function SeccionCerramiento({
  visible,
  tipoCerca,
  detalleCerca,
  areaEnRangoMsp,
  areaCompatibleSubhuertos,
  guardando,
  alCambiarTipoCerca,
  alCambiarDetalleCerca,
  alGuardar,
  alCambiarPestana,
}: SeccionCerramientoProps) {
  return (
    <div className={visible ? 'huerto-columna' : 'huerto-columna huerto-seccion-oculta'}>
      <article className="huerto-tarjeta">
        <span className="huerto-seccion-paso">Sección 05 · Protección Física</span>
        <h2 className="huerto-tarjeta-titulo">Cerramiento Perimetral</h2>
        <p className="huerto-tarjeta-descripcion">
          Protección física del huerto frente a animales o factores externos
        </p>

        <div className="huerto-chips-grid">
          {OPCIONES_CERCA.map((opcion) => (
            <OpcionVisualBoton
              key={opcion.valor}
              opcion={opcion}
              activo={tipoCerca === opcion.valor}
              alSeleccionar={(valor) => alCambiarTipoCerca(tipoCerca === valor ? null : valor)}
            />
          ))}
        </div>

        <div className="huerto-grupo">
          <CampoTexto
            etiqueta="Detalle de Cerca o Especies Protectoras"
            maxLength={255}
            placeholder="Ej: Cerco vivo de cabuya, chilca y postes de eucalipto"
            valor={detalleCerca}
            alCambiar={alCambiarDetalleCerca}
          />
        </div>
      </article>

      <div className="huerto-acciones-movil">
        <Boton variante="secundario" onClick={() => alCambiarPestana('suelo')}>
          Anterior
        </Boton>
        <Boton disabled={!areaEnRangoMsp || !areaCompatibleSubhuertos || guardando} onClick={alGuardar}>
          {guardando ? 'Guardando…' : 'Guardar Datos del Huerto'}
        </Boton>
      </div>
    </div>
  )
}
