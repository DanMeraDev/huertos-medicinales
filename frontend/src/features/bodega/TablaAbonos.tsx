import { useId, useState } from 'react'
import { Tabla, type ColumnaTabla } from '../../components/Tabla'
import { formatearCantidadAbono } from './formatearCantidadAbono'
import type { AbonoResponse, CategoriaAbono } from './types'
import './TablaAbonos.css'

const LIMITE_DESCRIPCION_ABONO = 60

const ETIQUETA_CATEGORIA: Record<CategoriaAbono, string> = {
  ABONO_ORGANICO: 'Abono orgánico',
  COMPOST: 'Compost',
}

const formatoFecha = new Intl.DateTimeFormat('es-EC', {
  day: '2-digit',
  month: '2-digit',
  year: 'numeric',
})

function DescripcionAbono({ descripcion }: { descripcion: string }) {
  const id = useId()
  const [expandida, setExpandida] = useState(false)

  if (descripcion.length <= LIMITE_DESCRIPCION_ABONO) {
    return (
      <span className="tabla-abonos-descripcion">
        <span>{descripcion}</span>
      </span>
    )
  }

  const textoCortado = `${descripcion.slice(0, LIMITE_DESCRIPCION_ABONO).trimEnd()}…`
  return (
    <span className="tabla-abonos-descripcion">
      <span id={id} title={descripcion}>
        {expandida ? descripcion : textoCortado}
      </span>
      <button
        type="button"
        className="tabla-abonos-ver-mas"
        aria-expanded={expandida}
        aria-controls={id}
        onClick={() => setExpandida((anterior) => !anterior)}
      >
        {expandida ? 'Ver menos' : 'Ver más'}
      </button>
    </span>
  )
}

const COLUMNAS: ColumnaTabla<AbonoResponse>[] = [
  {
    titulo: 'Nombre',
    celda: (abono) => (
      <>
        <span className="tabla-abonos-nombre">{abono.nombre}</span>
        {abono.descripcion && <DescripcionAbono descripcion={abono.descripcion} />}
      </>
    ),
  },
  { titulo: 'Categoría', celda: (abono) => ETIQUETA_CATEGORIA[abono.categoria] },
  {
    titulo: 'Cantidad actual',
    celda: (abono) => (
      <span className="tabla-abonos-cantidad">
        <span>{formatearCantidadAbono(abono.cantidad, abono.unidad)}</span>
        {abono.cantidad === 0 && <span className="tabla-abonos-sin-stock">Sin stock</span>}
      </span>
    ),
  },
  {
    titulo: 'Última actualización',
    celda: (abono) => <time dateTime={abono.actualizadoEn}>{formatoFecha.format(new Date(abono.actualizadoEn))}</time>,
  },
]

export interface TablaAbonosProps {
  abonos: AbonoResponse[]
}

export function TablaAbonos({ abonos }: TablaAbonosProps) {
  return (
    <div className="tabla-abonos">
      <Tabla columnas={COLUMNAS} filas={abonos} claveFila={(abono) => abono.id} />
    </div>
  )
}
