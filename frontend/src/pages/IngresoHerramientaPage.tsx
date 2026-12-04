import { FormularioMovimientoHerramienta } from '../features/bodega/FormularioMovimientoHerramienta'

export function IngresoHerramientaPage() {
  return (
    <div className="pagina-ingreso-herramienta">
      <h1>Ingreso de herramientas e implementos</h1>
      <FormularioMovimientoHerramienta modo="INGRESO" />
    </div>
  )
}
