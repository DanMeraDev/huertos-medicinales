export interface InventarioAbonosProps {
  comunidadId: number
  esResponsable: boolean
}

export function InventarioAbonos({ comunidadId, esResponsable }: InventarioAbonosProps) {
  return <section className="inventario-abonos" data-comunidad-id={comunidadId} data-responsable={esResponsable} />
}
