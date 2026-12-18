import { FormularioMovimientoAbono } from '../features/bodega/FormularioMovimientoAbono'

export function ReducirAbonoPage() {
  return (
    <div className="pagina-reducir-abono">
      <h1>Reducir cantidad de abonos y compost</h1>
      <FormularioMovimientoAbono modo="REDUCCION" />
    </div>
  )
}
