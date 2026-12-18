import { Tabla, type ColumnaTabla } from '../../components/Tabla'
import type { CategoriaHerramienta, HerramientaResponse } from './types'
import './TablaHerramientas.css'

const ETIQUETA_CATEGORIA: Record<CategoriaHerramienta, string> = {
  HERRAMIENTA: 'Herramienta',
  IMPLEMENTO: 'Implemento',
}

const formatoFecha = new Intl.DateTimeFormat('es-EC', {
  day: '2-digit',
  month: '2-digit',
  year: 'numeric',
})

const COLUMNAS: ColumnaTabla<HerramientaResponse>[] = [
  { titulo: 'Nombre', celda: (herramienta) => herramienta.nombre },
  { titulo: 'Categoría', celda: (herramienta) => ETIQUETA_CATEGORIA[herramienta.categoria] },
  {
    titulo: 'Cantidad actual',
    celda: (herramienta) => (
      <span className="tabla-herramientas-cantidad">
        <span>{herramienta.cantidad}</span>
        {herramienta.cantidad === 0 && <span className="tabla-herramientas-sin-stock">Sin stock</span>}
      </span>
    ),
  },
  {
    titulo: 'Última actualización',
    celda: (herramienta) => (
      <time dateTime={herramienta.actualizadoEn}>{formatoFecha.format(new Date(herramienta.actualizadoEn))}</time>
    ),
  },
]

export interface TablaHerramientasProps {
  herramientas: HerramientaResponse[]
}

export function TablaHerramientas({ herramientas }: TablaHerramientasProps) {
  return (
    <div className="tabla-herramientas">
      <Tabla columnas={COLUMNAS} filas={herramientas} claveFila={(herramienta) => herramienta.id} />
    </div>
  )
}
