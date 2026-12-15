import { useEffect, useState } from 'react'
import { ApiError } from '../../api/client'
import { AVISO_FUERA_DE_ECUADOR, buscarUbicacion } from '../../api/ubicacionApi'
import { Boton } from '../../components/Boton'
import { Notificacion } from '../../components/Notificacion'
import {
  actualizarDatosOperativos,
  obtenerHuertoComunidad,
  type ActualizarHuertoRequest,
  type DisenoPrincipal,
  type FuenteAgua,
  type HuertoDetalleResponse,
  type TipoAbono,
  type TipoCerca,
  type TipoSuelo,
} from './huertoApi'
import { formatearTipoHuerto, PESTANAS_MOVIL, type PestanaMovil } from './huertoOpciones'
import { SeccionCerramiento } from './SeccionCerramiento'
import { SeccionSuelo } from './SeccionSuelo'
import { SeccionTerreno } from './SeccionTerreno'
import './ConfiguracionHuertoView.css'

export function ConfiguracionHuertoView() {
  const [cargando, setCargando] = useState(true)
  const [guardando, setGuardando] = useState(false)
  const [pestanaActiva, setPestanaActiva] = useState<PestanaMovil>('terreno')
  const [huerto, setHuerto] = useState<HuertoDetalleResponse | null>(null)
  const [notificacion, setNotificacion] = useState<{ tipo: 'exito' | 'error'; mensaje: string } | null>(null)

  const [latitud, setLatitud] = useState('-0.180653')
  const [longitud, setLongitud] = useState('-78.467834')
  const [altitudMsnm, setAltitudMsnm] = useState('2800')
  const [orientacion, setOrientacion] = useState('ESTE_OESTE')
  const [areaTotalM2, setAreaTotalM2] = useState('150')
  const [disenoPrincipal, setDisenoPrincipal] = useState<DisenoPrincipal>('EN_TIERRA')
  const [tipoSuelo, setTipoSuelo] = useState<TipoSuelo | null>(null)
  const [fuenteAgua, setFuenteAgua] = useState<FuenteAgua | null>(null)
  const [tipoAbono, setTipoAbono] = useState<TipoAbono | null>(null)
  const [tipoCerca, setTipoCerca] = useState<TipoCerca | null>(null)
  const [detalleCerca, setDetalleCerca] = useState('')

  useEffect(() => {
    let activo = true
    obtenerHuertoComunidad()
      .then((datos) => {
        if (!activo) return
        setHuerto(datos)
        if (datos.latitud !== null) setLatitud(String(datos.latitud))
        if (datos.longitud !== null) setLongitud(String(datos.longitud))
        if (datos.altitudMsnm !== null) setAltitudMsnm(String(datos.altitudMsnm))
        if (datos.orientacion) setOrientacion(datos.orientacion)
        if (datos.areaTotalM2 !== null) setAreaTotalM2(String(datos.areaTotalM2))
        if (datos.disenoPrincipal) setDisenoPrincipal(datos.disenoPrincipal)
        setTipoSuelo(datos.tipoSuelo)
        setFuenteAgua(datos.fuenteAgua)
        setTipoAbono(datos.tipoAbono)
        setTipoCerca(datos.tipoCerca)
        setDetalleCerca(datos.detalleCerca ?? '')
      })
      .catch((error: unknown) => {
        if (!activo) return
        const mensaje =
          error instanceof ApiError && error.detalle
            ? error.detalle
            : 'No se pudo cargar la configuración del huerto'
        setNotificacion({ tipo: 'error', mensaje })
      })
      .finally(() => {
        if (activo) setCargando(false)
      })

    return () => {
      activo = false
    }
  }, [])

  const areaNumerica = Number(areaTotalM2)
  const areaOcupada = huerto?.areaOcupadaSubhuertosM2 ?? 0
  const areaEnRangoMsp = !Number.isNaN(areaNumerica) && areaNumerica >= 16 && areaNumerica <= 400
  const areaCompatibleSubhuertos = !Number.isNaN(areaNumerica) && areaNumerica >= areaOcupada
  const porcentajeMedidor = Number.isNaN(areaNumerica)
    ? 0
    : Math.min(100, Math.max(0, (areaNumerica / 400) * 100))

  async function marcarEnMapa(nuevaLatitud: number, nuevaLongitud: number) {
    try {
      const { codigoPais } = await buscarUbicacion(nuevaLatitud, nuevaLongitud)
      if (codigoPais !== 'ec') {
        setNotificacion({ tipo: 'error', mensaje: AVISO_FUERA_DE_ECUADOR })
        return
      }
      setNotificacion(null)
      setLatitud(nuevaLatitud.toFixed(6))
      setLongitud(nuevaLongitud.toFixed(6))
    } catch {
      setNotificacion({ tipo: 'error', mensaje: 'No se pudo verificar el punto elegido. Inténtalo de nuevo.' })
    }
  }

  function sincronizarGps() {
    if (!navigator.geolocation) {
      setNotificacion({ tipo: 'error', mensaje: 'Tu navegador no soporta geolocalización GPS' })
      return
    }
    navigator.geolocation.getCurrentPosition(
      (posicion) => {
        setLatitud(posicion.coords.latitude.toFixed(6))
        setLongitud(posicion.coords.longitude.toFixed(6))
        if (posicion.coords.altitude !== null) {
          setAltitudMsnm(String(Math.round(posicion.coords.altitude)))
        }
        setNotificacion({ tipo: 'exito', mensaje: 'Coordenadas GPS sincronizadas correctamente' })
      },
      () => {
        setNotificacion({ tipo: 'error', mensaje: 'No se pudo obtener la ubicación GPS del dispositivo' })
      },
    )
  }

  async function manejarGuardar() {
    if (!areaEnRangoMsp) {
      setNotificacion({
        tipo: 'error',
        mensaje: 'El huerto debe medir entre 16.00 m² y 400.00 m² según lineamientos MSP',
      })
      return
    }

    if (!areaCompatibleSubhuertos) {
      setNotificacion({
        tipo: 'error',
        mensaje: `No puedes reducir a ${areaNumerica} m² porque tus subhuertos ocupan ${areaOcupada} m²`,
      })
      return
    }

    const latNumero = Number(latitud)
    const lonNumero = Number(longitud)
    const altNumero = Number(altitudMsnm)

    if (Number.isNaN(latNumero) || Number.isNaN(lonNumero) || Number.isNaN(altNumero) || altNumero < 0) {
      setNotificacion({
        tipo: 'error',
        mensaje: 'Verifica que la latitud, longitud y altitud sean valores numéricos válidos',
      })
      return
    }

    const payload: ActualizarHuertoRequest = {
      latitud: latNumero,
      longitud: lonNumero,
      altitudMsnm: Math.trunc(altNumero),
      orientacion: orientacion || null,
      areaTotalM2: areaNumerica,
      disenoPrincipal,
      tipoSuelo,
      fuenteAgua,
      tipoAbono,
      tipoCerca,
      detalleCerca: detalleCerca.trim() || null,
    }

    setGuardando(true)
    setNotificacion(null)

    try {
      const actualizado = await actualizarDatosOperativos(payload)
      setHuerto(actualizado)
      setNotificacion({ tipo: 'exito', mensaje: 'Configuración del huerto actualizada con éxito' })
    } catch (error: unknown) {
      const mensaje =
        error instanceof ApiError && error.detalle
          ? error.detalle
          : 'No se pudo guardar la configuración del huerto'
      setNotificacion({ tipo: 'error', mensaje })
    } finally {
      setGuardando(false)
    }
  }

  if (cargando) {
    return (
      <section className="huerto-config" aria-busy="true">
        <p>Cargando configuración del huerto…</p>
      </section>
    )
  }

  return (
    <section className="huerto-config">
      <header className="huerto-config-cabecera">
        <div>
          <h1 className="huerto-config-titulo">
            {huerto?.nombreHuerto ? `Configuración de ${huerto.nombreHuerto}` : 'Configuración Operativa del Huerto'}
          </h1>
          <p className="huerto-config-subtitulo">
            Parámetros territoriales, agronómicos y de cerramiento según normativa MSP
          </p>
        </div>
        {huerto && (
          <span className="huerto-config-insignia">Nivel {formatearTipoHuerto(huerto.tipoHuerto)}</span>
        )}
      </header>

      {notificacion && (
        <div className="huerto-config-notificacion">
          <Notificacion tipo={notificacion.tipo} mensaje={notificacion.mensaje} />
        </div>
      )}

      <div className="huerto-tabs" role="tablist" aria-label="Secciones de configuración del huerto">
        {PESTANAS_MOVIL.map((pestana) => (
          <button
            key={pestana.valor}
            type="button"
            role="tab"
            aria-selected={pestanaActiva === pestana.valor}
            className={pestanaActiva === pestana.valor ? 'huerto-tab huerto-tab-activa' : 'huerto-tab'}
            onClick={() => setPestanaActiva(pestana.valor)}
          >
            {pestana.etiqueta}
          </button>
        ))}
      </div>

      <div className="huerto-split" data-testid="layout-split-huerto">
        <SeccionTerreno
          visible={pestanaActiva === 'terreno'}
          latitud={latitud}
          longitud={longitud}
          altitudMsnm={altitudMsnm}
          areaTotalM2={areaTotalM2}
          orientacion={orientacion}
          disenoPrincipal={disenoPrincipal}
          areaNumerica={areaNumerica}
          areaOcupada={areaOcupada}
          areaEnRangoMsp={areaEnRangoMsp}
          areaCompatibleSubhuertos={areaCompatibleSubhuertos}
          porcentajeMedidor={porcentajeMedidor}
          guardando={guardando}
          alCambiarLatitud={setLatitud}
          alCambiarLongitud={setLongitud}
          alCambiarAltitudMsnm={setAltitudMsnm}
          alCambiarAreaTotalM2={setAreaTotalM2}
          alCambiarOrientacion={setOrientacion}
          alCambiarDisenoPrincipal={setDisenoPrincipal}
          alMarcarEnMapa={marcarEnMapa}
          alSincronizarGps={sincronizarGps}
          alGuardar={manejarGuardar}
          alCambiarPestana={setPestanaActiva}
        />

        <div className="huerto-columna">
          <SeccionSuelo
            visible={pestanaActiva === 'suelo'}
            tipoSuelo={tipoSuelo}
            fuenteAgua={fuenteAgua}
            tipoAbono={tipoAbono}
            alCambiarTipoSuelo={setTipoSuelo}
            alCambiarFuenteAgua={setFuenteAgua}
            alCambiarTipoAbono={setTipoAbono}
            alCambiarPestana={setPestanaActiva}
          />
          <SeccionCerramiento
            visible={pestanaActiva === 'cerramiento'}
            tipoCerca={tipoCerca}
            detalleCerca={detalleCerca}
            areaEnRangoMsp={areaEnRangoMsp}
            areaCompatibleSubhuertos={areaCompatibleSubhuertos}
            guardando={guardando}
            alCambiarTipoCerca={setTipoCerca}
            alCambiarDetalleCerca={setDetalleCerca}
            alGuardar={manejarGuardar}
            alCambiarPestana={setPestanaActiva}
          />

          <footer className="huerto-footer-desktop">
            <Boton
              className="huerto-boton-guardar-desktop"
              disabled={!areaEnRangoMsp || !areaCompatibleSubhuertos || guardando}
              onClick={manejarGuardar}
            >
              {guardando ? 'Guardando…' : 'Guardar Configuración del Huerto'}
            </Boton>
          </footer>
        </div>
      </div>
    </section>
  )
}
