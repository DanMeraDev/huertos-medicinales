import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router'
import { Boton } from '../../components/Boton'
import { Notificacion } from '../../components/Notificacion'
import { obtenerAbonosPorComunidad } from './bodegaApi'
import { filtrarInventario, TODAS_LAS_CATEGORIAS } from './filtrarInventario'
import { FiltrosInventario, type OpcionCategoriaInventario } from './FiltrosInventario'
import { TablaAbonos } from './TablaAbonos'
import type { AbonoResponse } from './types'
import './InventarioAbonos.css'

const OPCIONES_CATEGORIA: OpcionCategoriaInventario[] = [
  { valor: TODAS_LAS_CATEGORIAS, etiqueta: 'Todos' },
  { valor: 'ABONO_ORGANICO', etiqueta: 'Abonos orgánicos' },
  { valor: 'COMPOST', etiqueta: 'Compost' },
]

interface CargaAbonos {
  comunidadId: number
  intento: number
  abonos: AbonoResponse[]
  error: boolean
}

export interface InventarioAbonosProps {
  comunidadId: number
  esResponsable: boolean
}

export function InventarioAbonos({ comunidadId, esResponsable }: InventarioAbonosProps) {
  const navigate = useNavigate()
  const [carga, setCarga] = useState<CargaAbonos | null>(null)
  const [intento, setIntento] = useState(0)
  const [categoria, setCategoria] = useState(TODAS_LAS_CATEGORIAS)
  const [texto, setTexto] = useState('')
  const [comunidadFiltrada, setComunidadFiltrada] = useState(comunidadId)

  function limpiarFiltros() {
    setCategoria(TODAS_LAS_CATEGORIAS)
    setTexto('')
  }

  if (comunidadFiltrada !== comunidadId) {
    setComunidadFiltrada(comunidadId)
    limpiarFiltros()
  }

  useEffect(() => {
    let vigente = true
    obtenerAbonosPorComunidad(comunidadId)
      .then((abonos) => {
        if (vigente) {
          setCarga({ comunidadId, intento, abonos, error: false })
        }
      })
      .catch(() => {
        if (vigente) {
          setCarga({ comunidadId, intento, abonos: [], error: true })
        }
      })
    return () => {
      vigente = false
    }
  }, [comunidadId, intento])

  const cargando = !carga || carga.comunidadId !== comunidadId || carga.intento !== intento

  function renderizarContenido() {
    if (cargando) {
      return (
        <p role="status" className="inventario-abonos-mensaje">
          Cargando inventario de abonos…
        </p>
      )
    }
    if (carga.error) {
      return (
        <div className="inventario-abonos-error">
          <Notificacion tipo="error" mensaje="No se pudo cargar el inventario de abonos. Intenta de nuevo." />
          <Boton variante="secundario" onClick={() => setIntento((anterior) => anterior + 1)}>
            Reintentar
          </Boton>
        </div>
      )
    }
    if (carga.abonos.length === 0) {
      return (
        <p role="status" className="inventario-abonos-mensaje">
          Aún no hay abonos ni compost registrados en esta bodega.
        </p>
      )
    }

    const filtrados = filtrarInventario(carga.abonos, categoria, texto)
    return (
      <>
        <FiltrosInventario
          opcionesCategoria={OPCIONES_CATEGORIA}
          categoria={categoria}
          onCambiarCategoria={setCategoria}
          texto={texto}
          onCambiarTexto={setTexto}
          mostrando={filtrados.length}
          total={carga.abonos.length}
          onLimpiar={limpiarFiltros}
          etiquetaBusqueda="Buscar abono por nombre"
        />
        {filtrados.length === 0 ? (
          <div role="status" className="inventario-abonos-mensaje">
            <p>No se encontraron registros con esos filtros.</p>
            <Boton variante="secundario" onClick={limpiarFiltros}>
              Limpiar filtros
            </Boton>
          </div>
        ) : (
          <TablaAbonos abonos={filtrados} />
        )}
      </>
    )
  }

  return (
    <section className="inventario-abonos">
      {esResponsable && (
        <div className="inventario-abonos-acciones">
          <Boton onClick={() => navigate('/bodega/ingreso-abono')}>Registrar ingreso</Boton>
          <Boton variante="secundario" onClick={() => navigate('/bodega/reducir-abono')}>
            Reducir cantidad
          </Boton>
        </div>
      )}
      {renderizarContenido()}
    </section>
  )
}
