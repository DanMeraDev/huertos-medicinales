import { Tabla } from '../../components/Tabla'
import type { AbonoResponse } from './types'

export interface TablaAbonosProps {
  abonos: AbonoResponse[]
}

export function TablaAbonos({ abonos }: TablaAbonosProps) {
  return <Tabla columnas={[]} filas={abonos} claveFila={(abono) => abono.id} />
}
