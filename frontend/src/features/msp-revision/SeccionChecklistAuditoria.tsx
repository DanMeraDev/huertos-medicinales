import type { RespuestaChecklistDetalle } from './mspRevisionApi'
import './mspRevision.css'

export interface SeccionChecklistAuditoriaProps {
  pasosRealizados: number
  totalPasos: number
  respuestasChecklist: RespuestaChecklistDetalle[]
}

export function SeccionChecklistAuditoria({
  pasosRealizados,
  totalPasos,
  respuestasChecklist,
}: SeccionChecklistAuditoriaProps) {
  if (respuestasChecklist.length === 0) {
    return (
      <>
        <h3 className="msp-auditoria-subtitulo">Checklist de pasos MSP</h3>
        <p className="msp-auditoria-checklist-vacio">
          {totalPasos > 0
            ? 'Actividad registrada antes del checklist.'
            : 'Este saber no tiene checklist registrado.'}
        </p>
      </>
    )
  }

  return (
    <>
      <h3 className="msp-auditoria-subtitulo">
        Checklist de pasos MSP · {pasosRealizados} de {totalPasos} realizados
      </h3>
      <ul className="msp-auditoria-checklist">
        {respuestasChecklist.map((respuesta) => (
          <li key={respuesta.pasoId} className="msp-auditoria-checklist-paso">
            <span
              className={
                respuesta.realizado
                  ? 'msp-auditoria-checklist-estado msp-auditoria-checklist-estado--realizado'
                  : 'msp-auditoria-checklist-estado msp-auditoria-checklist-estado--pendiente'
              }
            >
              {respuesta.realizado ? '✓ Realizado' : '✗ No realizado'}
            </span>
            <span className="msp-auditoria-checklist-descripcion">{respuesta.descripcionPaso}</span>
            {respuesta.observacion && (
              <span className="msp-auditoria-checklist-observacion">
                Observación: {respuesta.observacion}
              </span>
            )}
          </li>
        ))}
      </ul>
    </>
  )
}
