import { FormularioMovimientoAbono } from '../features/bodega/FormularioMovimientoAbono'

export function IngresoAbonoPage() {
  return (
    <div className="pagina-ingreso-abono">
      <h1>Ingreso de abonos y compost</h1>
      <FormularioMovimientoAbono modo="INGRESO" />
    </div>
  )
}
