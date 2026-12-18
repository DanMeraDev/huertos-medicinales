import { Boton } from '../../components/Boton'
import { KintiGuia } from '../../components/KintiGuia'
import { Modal } from '../../components/Modal'
import './ModalAvisoChecklistIncompleto.css'

export interface ModalAvisoChecklistIncompletoProps {
  abierto: boolean
  realizados: number
  total: number
  alRevisarPasos: () => void
  alEnviarIgual: () => void
}

export function ModalAvisoChecklistIncompleto({
  abierto,
  realizados,
  total,
  alRevisarPasos,
  alEnviarIgual,
}: ModalAvisoChecklistIncompletoProps) {
  return (
    <Modal
      abierto={abierto}
      titulo="Checklist de pasos incompleto"
      alCancelar={alRevisarPasos}
      textoCancelar="Revisar pasos"
      cerrarConEscape
      className="modal-aviso-checklist"
      acciones={
        <Boton variante="primario" onClick={alEnviarIgual}>
          Enviar igual
        </Boton>
      }
    >
      <div className="modal-aviso-checklist-contenido">
        <KintiGuia variante="sabiduria" tamano={96} />
        <p>
          Marcaste {realizados} de {total} pasos. Puedes enviar igual: el Técnico MSP verá qué
          pasos no se realizaron. La próxima vez, intenta seguir todos los pasos del saber.
        </p>
      </div>
    </Modal>
  )
}
