import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router'
import { Boton } from '../../components/Boton'
import { Notificacion } from '../../components/Notificacion'
import { obtenerHerramientasPorComunidad } from './bodegaApi'
import { filtrarInventario, TODAS_LAS_CATEGORIAS } from './filtrarInventario'
import { FiltrosInventario, type OpcionCategoriaInventario } from './FiltrosInventario'
import { TablaHerramientas } from './TablaHerramientas'
import type { HerramientaResponse } from './types'
import './InventarioHerramientas.css'

const OPCIONES_CATEGORIA: OpcionCategoriaInventario[] = [
  { valor: TODAS_LAS_CATEGORIAS, etiqueta: 'Todas' },
  { valor: 'HERRAMIENTA', etiqueta: 'Herramientas' },
  { valor: 'IMPLEMENTO', etiqueta: 'Implementos' },
]

interface CargaHerramientas {
  comunidadId: number
  intento: number
  herramientas: HerramientaResponse[]
  error: boolean
}

export interface InventarioHerramientasProps {
  comunidadId: number
  esResponsable: boolean
}

export function InventarioHerramientas({ comunidadId, esResponsable }: InventarioHerramientasProps) {
  const navigate = useNavigate()
  const [carga, setCarga] = useState<CargaHerramientas | null>(null)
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
    obtenerHerramientasPorComunidad(comunidadId)
      .then((herramientas) => {
        if (vigente) {
          setCarga({ comunidadId, intento, herramientas, error: false })
        }
      })
      .catch(() => {
        if (vigente) {
          setCarga({ comunidadId, intento, herramientas: [], error: true })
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
        <p role="status" className="inventario-herramientas-mensaje">
          Cargando inventario de herramientas…
        </p>
      )
    }
    if (carga.error) {
      return (
        <div className="inventario-herramientas-error">
          <Notificacion tipo="error" mensaje="No se pudo cargar el inventario de herramientas. Intenta de nuevo." />
          <Boton variante="secundario" onClick={() => setIntento((anterior) => anterior + 1)}>
            Reintentar
          </Boton>
        </div>
      )
    }
    if (carga.herramientas.length === 0) {
      return (
        <p role="status" className="inventario-herramientas-mensaje">
          Aún no hay herramientas ni implementos registrados en esta bodega.
        </p>
      )
    }

    const filtradas = filtrarInventario(carga.herramientas, categoria, texto)
    return (
      <>
        <FiltrosInventario
          opcionesCategoria={OPCIONES_CATEGORIA}
          categoria={categoria}
          onCambiarCategoria={setCategoria}
          texto={texto}
          onCambiarTexto={setTexto}
          mostrando={filtradas.length}
          total={carga.herramientas.length}
          onLimpiar={limpiarFiltros}
          etiquetaBusqueda="Buscar por nombre de herramienta"
        />
        {filtradas.length === 0 ? (
          <div role="status" className="inventario-herramientas-mensaje">
            <p>No se encontraron registros con esos filtros.</p>
            <Boton variante="secundario" onClick={limpiarFiltros}>
              Limpiar filtros
            </Boton>
          </div>
        ) : (
          <TablaHerramientas herramientas={filtradas} />
        )}
      </>
    )
  }

  return (
    <section className="inventario-herramientas">
      {esResponsable && (
        <div className="inventario-herramientas-acciones">
          <Boton onClick={() => navigate('/bodega/ingreso-herramienta')}>Registrar ingreso</Boton>
          <Boton variante="secundario" onClick={() => navigate('/bodega/reducir-herramienta')}>
            Reducir cantidad
          </Boton>
        </div>
      )}
      {renderizarContenido()}
    </section>
  )
}
