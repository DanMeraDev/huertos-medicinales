import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { Link } from 'react-router'
import { Boton } from '../../components/Boton'
import { Insignia } from '../../components/Insignia'
import { KintiGuia } from '../../components/KintiGuia'
import { Notificacion } from '../../components/Notificacion'
import { Tabla, type ColumnaTabla } from '../../components/Tabla'
import { obtenerDirectorioComunidades, type DirectorioComunidadResponse } from './comunidadesPublicoApi'
import { FichaComunidadMapaModal } from './FichaComunidadMapaModal'
import { MapaComunidadesEcuador } from './MapaComunidadesEcuador'
import { MapaComunidadModal } from './MapaComunidadModal'
import './DirectorioComunidadesTabla.css'

export function DirectorioComunidadesTabla() {
  const [comunidades, setComunidades] = useState<DirectorioComunidadResponse[]>([])
  const [cargando, setCargando] = useState(true)
  const [errorCarga, setErrorCarga] = useState(false)
  const [provincia, setProvincia] = useState('TODAS')
  const [tipoHuerto, setTipoHuerto] = useState('TODOS')
  const [comunidadFicha, setComunidadFicha] = useState<DirectorioComunidadResponse | null>(null)
  const [comunidadMapa, setComunidadMapa] = useState<DirectorioComunidadResponse | null>(null)
  const ultimoDisparadorRef = useRef<HTMLElement | null>(null)

  const cargarComunidades = useCallback((activoRef?: { current: boolean }) => {
    obtenerDirectorioComunidades()
      .then((datos) => {
        if (activoRef && !activoRef.current) return
        setComunidades(datos)
        setErrorCarga(false)
      })
      .catch(() => {
        if (activoRef && !activoRef.current) return
        setErrorCarga(true)
      })
      .finally(() => {
        if (activoRef && !activoRef.current) return
        setCargando(false)
      })
  }, [])

  useEffect(() => {
    const activoRef = { current: true }
    cargarComunidades(activoRef)
    return () => {
      activoRef.current = false
    }
  }, [cargarComunidades])

  function reintentar() {
    setCargando(true)
    setErrorCarga(false)
    cargarComunidades()
  }

  function abrirFicha(comunidad: DirectorioComunidadResponse, disparador?: HTMLElement | null) {
    ultimoDisparadorRef.current = disparador ?? (document.activeElement as HTMLElement | null)
    setComunidadFicha(comunidad)
  }

  function cerrarFicha() {
    setComunidadFicha(null)
    ultimoDisparadorRef.current?.focus()
    ultimoDisparadorRef.current = null
  }

  function abrirMapa(comunidad: DirectorioComunidadResponse, disparador?: HTMLElement | null) {
    ultimoDisparadorRef.current = disparador ?? (document.activeElement as HTMLElement | null)
    setComunidadMapa(comunidad)
  }

  function cerrarMapa() {
    setComunidadMapa(null)
    ultimoDisparadorRef.current?.focus()
    ultimoDisparadorRef.current = null
  }

  function limpiarFiltros() {
    setProvincia('TODAS')
    setTipoHuerto('TODOS')
  }

  const comunidadesFiltradas = useMemo(() => {
    return comunidades.filter((comunidad) => {
      const coincideProvincia = provincia === 'TODAS' || comunidad.provincia === provincia
      const coincideTipo = tipoHuerto === 'TODOS' || comunidad.tipoHuerto === tipoHuerto
      return coincideProvincia && coincideTipo
    })
  }, [comunidades, provincia, tipoHuerto])

  const columnas: ColumnaTabla<DirectorioComunidadResponse>[] = [
    {
      titulo: 'Nombre de la Comunidad',
      celda: (fila) => <strong>{fila.nombre}</strong>,
    },
    {
      titulo: 'Responsable',
      celda: (fila) => fila.nombreResponsable,
    },
    {
      titulo: 'Provincia',
      celda: (fila) => fila.provincia,
    },
    {
      titulo: 'Miembros Activos',
      celda: (fila) => <Insignia texto={String(fila.totalMiembros)} tono="exito" />,
    },
    {
      titulo: 'Acciones',
      celda: (fila) => (
        <div className="directorio-acciones-fila">
          <Boton
            variante="primario"
            onClick={(evento) => abrirFicha(fila, evento.currentTarget)}
          >
            Ver ficha
          </Boton>
          <Boton
            variante="secundario"
            onClick={(evento) => abrirMapa(fila, evento.currentTarget)}
          >
            Ver en el mapa
          </Boton>
        </div>
      ),
    },
  ]

  return (
    <div className="directorio-contenedor">
      <div className="directorio-cabecera">
        <KintiGuia variante="dia" tamano="md" />
        <div className="directorio-cabecera-cuerpo">
          <p className="directorio-cabecera-mensaje">
            Todos estos huertos están sembrando sus plantas, mira sus cultivos, enamórate y decide comenzar tu comunidad.
          </p>
          <Link to="/solicitar-comunidad" className="boton boton-primario directorio-cta-boton">
            Solicitar crear mi comunidad
          </Link>
        </div>
      </div>

      {cargando ? (
        <div role="status" className="directorio-cargando">
          Cargando directorio de comunidades…
        </div>
      ) : errorCarga ? (
        <div className="directorio-error">
          <Notificacion tipo="error" mensaje="No se pudieron cargar las comunidades. Intenta de nuevo." />
          <Boton variante="secundario" onClick={reintentar}>
            Reintentar
          </Boton>
        </div>
      ) : comunidades.length === 0 ? (
        <div className="directorio-vacio">
          <KintiGuia variante="vacio" tamano="lg" />
          <p className="directorio-vacio-mensaje">
            Aún no se han registrado comunidades en la red. ¡Sé el primero en sembrar la tuya!
          </p>
          <Link to="/solicitar-comunidad" className="boton boton-primario">
            Solicitar crear mi comunidad
          </Link>
        </div>
      ) : (
        <>
          <MapaComunidadesEcuador
            comunidades={comunidades}
            comunidadesFiltradas={comunidadesFiltradas}
            provincia={provincia}
            tipoHuerto={tipoHuerto}
            alCambiarProvincia={setProvincia}
            alCambiarTipoHuerto={setTipoHuerto}
            alLimpiarFiltros={limpiarFiltros}
            alSeleccionarComunidad={(comunidad) => abrirFicha(comunidad)}
          />

          {comunidadesFiltradas.length > 0 && (
            <div className="directorio-tabla-envoltorio">
              <Tabla
                columnas={columnas}
                filas={comunidadesFiltradas}
                claveFila={(fila) => fila.id}
              />
            </div>
          )}
        </>
      )}

      <FichaComunidadMapaModal
        comunidad={comunidadFicha}
        alCerrar={cerrarFicha}
      />

      <MapaComunidadModal
        comunidad={comunidadMapa}
        alCerrar={cerrarMapa}
      />
    </div>
  )
}
