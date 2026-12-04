import { http, HttpResponse } from 'msw'
import type { ReferenciaBibliograficaResponse } from './referenciasApi'

export const mockReferenciasBibliograficas: ReferenciaBibliograficaResponse[] = [
  {
    referenciaApa: 'Meeus, J. (1998). Astronomical Algorithms. Willmann-Bell.',
    totalPlantas: 0,
    totalSaberes: 0,
    usadoEnCalendarioLunar: true,
    detalleUso: 'Se usa en: Calendario lunar',
  },
  {
    referenciaApa: 'Ministerio de Salud Pública del Ecuador. (2017). Plantas Medicinales del Ecuador. Quito: MSP.',
    totalPlantas: 20,
    totalSaberes: 0,
    usadoEnCalendarioLunar: false,
    detalleUso: 'Se usa en: 20 plantas',
  },
  {
    referenciaApa:
      'Ministerio de Salud Pública del Ecuador. (2017). Saberes y Prácticas Tradicionales de Salud Ancestral. Quito: MSP.',
    totalPlantas: 0,
    totalSaberes: 11,
    usadoEnCalendarioLunar: true,
    detalleUso: 'Se usa en: 11 saberes ancestrales · Calendario lunar',
  },
]

export const referenciasMockHandlers = [
  http.get('*/api/publico/referencias', () => HttpResponse.json(mockReferenciasBibliograficas)),
  http.get('*/api/publico/referencias/sugerencias', () =>
    HttpResponse.json(mockReferenciasBibliograficas.map((r) => r.referenciaApa)),
  ),
]