import { Boton } from '../../components/Boton'
import { CampoTexto } from '../../components/CampoTexto'
import { MapaUbicacion } from '../../components/MapaUbicacion'
import { Selector } from '../../components/Selector'
import type { DisenoPrincipal } from './huertoApi'
import { OPCIONES_DISENO, OPCIONES_ORIENTACION, type PestanaMovil } from './huertoOpciones'
import { OpcionVisualBoton } from './OpcionVisualBoton'

export interface SeccionTerrenoProps {
  visible: boolean
  latitud: string
  longitud: string
  altitudMsnm: string
  areaTotalM2: string
  orientacion: string
  disenoPrincipal: DisenoPrincipal
  areaNumerica: number
  areaOcupada: number
  areaEnRangoMsp: boolean
  areaCompatibleSubhuertos: boolean
  porcentajeMedidor: number
  guardando: boolean
  alCambiarLatitud: (valor: string) => void
  alCambiarLongitud: (valor: string) => void
  alCambiarAltitudMsnm: (valor: string) => void
  alCambiarAreaTotalM2: (valor: string) => void
  alCambiarOrientacion: (valor: string) => void
  alCambiarDisenoPrincipal: (valor: DisenoPrincipal) => void
  alMarcarEnMapa: (latitud: number, longitud: number) => void
  alSincronizarGps: () => void
  alGuardar: () => void
  alCambiarPestana: (valor: PestanaMovil) => void
}

export function SeccionTerreno({
  visible,
  latitud,
  longitud,
  altitudMsnm,
  areaTotalM2,
  orientacion,
  disenoPrincipal,
  areaNumerica,
  areaOcupada,
  areaEnRangoMsp,
  areaCompatibleSubhuertos,
  porcentajeMedidor,
  guardando,
  alCambiarLatitud,
  alCambiarLongitud,
  alCambiarAltitudMsnm,
  alCambiarAreaTotalM2,
  alCambiarOrientacion,
  alCambiarDisenoPrincipal,
  alMarcarEnMapa,
  alSincronizarGps,
  alGuardar,
  alCambiarPestana,
}: SeccionTerrenoProps) {
  return (
    <div className={visible ? 'huerto-columna' : 'huerto-columna huerto-seccion-oculta'}>
      <article className="huerto-tarjeta">
        <span className="huerto-seccion-paso">Sección 01 · Ubicación</span>
        <h2 className="huerto-tarjeta-titulo">Georreferenciación del Terreno</h2>
        <p className="huerto-tarjeta-descripcion">
          Marca el punto del huerto en el mapa o sincroniza el GPS en sitio
        </p>

        <div className="huerto-mapa">
          <MapaUbicacion latitud={latitud} longitud={longitud} alSeleccionar={alMarcarEnMapa} />
          <Boton variante="secundario" onClick={alSincronizarGps}>
            Capturar GPS
          </Boton>
        </div>

        <div className="huerto-coordenadas-grid">
          <CampoTexto
            etiqueta="Latitud"
            type="number"
            step="0.000001"
            valor={latitud}
            alCambiar={alCambiarLatitud}
          />
          <CampoTexto
            etiqueta="Longitud"
            type="number"
            step="0.000001"
            valor={longitud}
            alCambiar={alCambiarLongitud}
          />
          <CampoTexto
            etiqueta="Altitud (msnm)"
            type="number"
            min="0"
            valor={altitudMsnm}
            alCambiar={alCambiarAltitudMsnm}
          />
        </div>
      </article>

      <article className="huerto-tarjeta">
        <span className="huerto-seccion-paso">Sección 02 · Dimensiones y Diseño</span>
        <h2 className="huerto-tarjeta-titulo">Superficie y Diseño Principal</h2>
        <p className="huerto-tarjeta-descripcion">
          Rango normativo MSP permitido: entre 16.00 m² y 400.00 m²
        </p>

        <div className="huerto-superficie-grid">
          <div className="huerto-superficie-col">
            <CampoTexto
              etiqueta="Área Total (m²)"
              type="number"
              step="0.01"
              valor={areaTotalM2}
              alCambiar={alCambiarAreaTotalM2}
              error={
                !areaEnRangoMsp
                  ? 'El huerto debe medir entre 16.00 m² y 400.00 m² según lineamientos MSP'
                  : !areaCompatibleSubhuertos
                    ? `No puedes reducir a ${areaNumerica} m² porque tus subhuertos ocupan ${areaOcupada} m²`
                    : undefined
              }
            />

            <div className="huerto-medidor-caja">
              <div className="huerto-medidor-encabezado">
                <span>Cumplimiento Normativo MSP</span>
                <span
                  className={
                    areaEnRangoMsp && areaCompatibleSubhuertos
                      ? 'huerto-medidor-texto-valido'
                      : 'huerto-medidor-texto-invalido'
                  }
                >
                  {areaEnRangoMsp && areaCompatibleSubhuertos ? 'Dentro de norma (16 - 400 m²)' : 'Fuera de norma'}
                </span>
              </div>
              <div className="huerto-medidor-pista">
                <div
                  data-testid="barra-medidor-msp"
                  className={
                    areaEnRangoMsp && areaCompatibleSubhuertos
                      ? 'huerto-medidor-barra huerto-medidor-valido'
                      : 'huerto-medidor-barra huerto-medidor-invalido'
                  }
                  style={{ width: `${porcentajeMedidor}%` }}
                />
              </div>
              <p className="huerto-medidor-nota">
                Área ocupada actualmente por subhuertos: {areaOcupada} m²
              </p>
            </div>

            <div className="huerto-grupo">
              <Selector
                etiqueta="Orientación Solar"
                opciones={OPCIONES_ORIENTACION}
                valor={orientacion}
                alCambiar={alCambiarOrientacion}
              />
            </div>
          </div>

          <div className="huerto-superficie-col">
            <span className="huerto-grupo-etiqueta">Diseño Principal del Huerto</span>
            <div className="huerto-diseno-grid">
              {OPCIONES_DISENO.map((opcion) => (
                <OpcionVisualBoton
                  key={opcion.valor}
                  opcion={opcion}
                  activo={disenoPrincipal === opcion.valor}
                  alSeleccionar={alCambiarDisenoPrincipal}
                />
              ))}
            </div>
          </div>
        </div>
      </article>

      <div className="huerto-acciones-movil">
        <Boton onClick={() => alCambiarPestana('suelo')}>Siguiente</Boton>
        <Boton disabled={!areaEnRangoMsp || !areaCompatibleSubhuertos || guardando} onClick={alGuardar}>
          {guardando ? 'Guardando…' : 'Guardar Datos del Huerto'}
        </Boton>
      </div>
    </div>
  )
}
