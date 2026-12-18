import { FormularioMovimientoHerramienta } from '../features/bodega/FormularioMovimientoHerramienta'

export function ReducirHerramientaPage() {
  return (
    <div className="pagina-reducir-herramienta">
      <h1>Reducir cantidad de herramientas e implementos</h1>
      <FormularioMovimientoHerramienta modo="REDUCCION" />
    </div>
  )
}
