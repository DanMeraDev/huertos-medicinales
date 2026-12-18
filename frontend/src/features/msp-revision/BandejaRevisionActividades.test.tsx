import { render, screen } from '@testing-library/react'
import { BandejaRevisionActividades } from './BandejaRevisionActividades'
import type { ActividadRevision } from './mspRevisionApi'

const actividadEjemplo: ActividadRevision = {
  id: 21,
  comunidadId: 3,
  nombreComunidad: 'Huerto Comunitario Allpa Viva',
  tituloSaber: 'Ritual de siembra',
  fechaRealizacion: '2026-11-10',
  faseLunarEjecucion: 'PURA_KILLA_LLENA',
  descripcionBitacora: 'Ritual de siembra con sahumerio',
  evidenciaFotoUrl: 'actividades/foto.jpg',
  evidenciaVideoUrl: null,
  numeroIntento: 1,
  estado: 'PENDIENTE',
  pasosRealizados: 2,
  totalPasos: 4,
  respuestasChecklist: [
    { pasoId: 101, orden: 1, descripcionPaso: 'Paso 1', realizado: true, observacion: null },
    { pasoId: 102, orden: 2, descripcionPaso: 'Paso 2', realizado: true, observacion: null },
    { pasoId: 103, orden: 3, descripcionPaso: 'Paso 3', realizado: false, observacion: null },
    { pasoId: 104, orden: 4, descripcionPaso: 'Paso 4', realizado: false, observacion: null },
  ],
  participantes: [],
}

describe('BandejaRevisionActividades', () => {
  it('muestra a Kinti en estado vacío cuando no hay actividades por revisar', () => {
    render(
      <BandejaRevisionActividades actividades={[]} cargando={false} alAuditar={vi.fn()} />,
    )

    expect(screen.getByAltText('Kinti Guía en estado vacío')).toBeInTheDocument()
    expect(
      screen.getByText('No se han realizado actividades del saber ancestral'),
    ).toBeInTheDocument()
  })

  it('muestra a Kinti celebración cuando existen actividades por revisar', () => {
    render(
      <BandejaRevisionActividades
        actividades={[actividadEjemplo]}
        cargando={false}
        alAuditar={vi.fn()}
      />,
    )

    expect(screen.getByAltText('Kinti Guía celebrando logro')).toBeInTheDocument()
    expect(
      screen.getByText(
        'Las comunidades están aprendiendo el saber ancestral de nuestros antepasados, celébralo revisando sus actividades',
      ),
    ).toBeInTheDocument()
    expect(screen.getByText('Huerto Comunitario Allpa Viva')).toBeInTheDocument()
  })

  it('muestra el resumen de pasos MSP del saber en cada actividad', () => {
    render(
      <BandejaRevisionActividades
        actividades={[actividadEjemplo]}
        cargando={false}
        alAuditar={vi.fn()}
      />,
    )

    expect(screen.getByText('Pasos MSP: 2/4')).toBeInTheDocument()
  })

  it('oculta el mensaje de Kinti mientras está cargando', () => {
    render(<BandejaRevisionActividades actividades={[]} cargando={true} alAuditar={vi.fn()} />)

    expect(screen.queryByAltText('Kinti Guía en estado vacío')).not.toBeInTheDocument()
    expect(screen.getByText('Cargando…')).toBeInTheDocument()
  })
})
