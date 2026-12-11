import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { describe, expect, it, vi } from 'vitest'
import { ApiError } from '../../api/client'
import { ListaSiembrasView } from './ListaSiembrasView'
import type {
  ActualizarEstadoSiembraRequest,
  SiembraDetalle,
  SubhuertoItem,
} from './siembrasApi'

const subhuertosActivos: SubhuertoItem[] = [
  { id: 1, huertoId: 10, nombreZona: 'Surcos Norte', subtipo: 'SURCOS_WACHU', areaM2: 30, activo: true },
  { id: 2, huertoId: 10, nombreZona: 'Terrazas Altas', subtipo: 'TERRAZAS_ANTI', areaM2: 20, activo: true },
]

function siembraMock(cambios: Partial<SiembraDetalle>): SiembraDetalle {
  return {
    id: 1,
    subhuertoId: 1,
    nombreSubhuerto: 'Surcos Norte',
    bodegaMaterialId: 11,
    plantaId: 101,
    nombreComunPlanta: 'Manzanilla',
    cualidadTermica: 'CALIENTE',
    cantidadSembrada: 5,
    fechaSiembra: '2026-11-01',
    faseLunarSiembra: 'WINAK_KILLA_CRECIENTE',
    tuvoAlertaAltitud: false,
    estadoCultivo: 'SEMBRADO',
    causaPerdida: null,
    observacionPerdida: null,
    ...cambios,
  }
}

const siembraSembrada = siembraMock({})
const siembraCosechada = siembraMock({
  id: 2,
  subhuertoId: 2,
  nombreSubhuerto: 'Terrazas Altas',
  nombreComunPlanta: 'Cedrón',
  cualidadTermica: 'FRIA',
  estadoCultivo: 'COSECHADO',
  fechaSiembra: '2026-10-15',
  faseLunarSiembra: 'PURA_KILLA_LLENA',
})
const siembraPerdida = siembraMock({
  id: 3,
  subhuertoId: 99,
  nombreSubhuerto: 'Zona Antigua',
  nombreComunPlanta: 'Matico',
  estadoCultivo: 'PERDIDO',
  causaPerdida: 'PLAGA_ENFERMEDAD',
  observacionPerdida: 'Plaga en las hojas',
  fechaSiembra: '2026-09-20',
  faseLunarSiembra: 'WANUK_KILLA_MENGUANTE',
})

function renderLista(
  alListar: () => Promise<SiembraDetalle[]>,
  alObtenerSubhuertos: () => Promise<SubhuertoItem[]> = async () => subhuertosActivos,
  alActualizarEstado?: (
    id: number,
    datos: ActualizarEstadoSiembraRequest,
  ) => Promise<SiembraDetalle>,
) {
  return render(
    <MemoryRouter>
      <ListaSiembrasView
        alListar={alListar}
        alObtenerSubhuertos={alObtenerSubhuertos}
        alActualizarEstado={alActualizarEstado}
      />
    </MemoryRouter>,
  )
}

describe('ListaSiembrasView', () => {
  it('muestra el estado de carga mientras consulta las siembras', () => {
    renderLista(() => new Promise<SiembraDetalle[]>(() => {}))

    expect(screen.getByText('Cargando siembras…')).toBeInTheDocument()
  })

  it('muestra error de carga con Reintentar y vuelve a consultar al pulsarlo', async () => {
    const alListar = vi
      .fn()
      .mockRejectedValueOnce(new Error('fallo de red'))
      .mockResolvedValue([])

    renderLista(alListar)

    expect(
      await screen.findByText('No se pudieron cargar las siembras del huerto. Intenta de nuevo.'),
    ).toBeInTheDocument()

    await userEvent.click(screen.getByRole('button', { name: 'Reintentar' }))

    expect(await screen.findByText('Aún no has registrado siembras en tu huerto.')).toBeInTheDocument()
    expect(alListar).toHaveBeenCalledTimes(2)
  })

  it('sin subhuertos guia a configurar subhuertos', async () => {
    renderLista(async () => [], async () => [])

    expect(
      await screen.findByText(
        'Tu huerto aún no tiene subhuertos configurados. Crea al menos un subhuerto para poder registrar y dar seguimiento a tus siembras.',
      ),
    ).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Configurar subhuertos' })).toHaveAttribute(
      'href',
      '/huerto/subhuertos',
    )
  })

  it('con subhuertos pero sin siembras guia a registrar la primera siembra', async () => {
    renderLista(async () => [])

    expect(await screen.findByText('Aún no has registrado siembras en tu huerto.')).toBeInTheDocument()
    const enlaces = screen.getAllByRole('link', { name: 'Registrar nueva siembra' })
    expect(enlaces[0]).toHaveAttribute('href', '/huerto/siembras/nueva')
  })

  it('lista siembras con fecha, cualidad termica, estado y ciclo finalizado', async () => {
    renderLista(async () => [siembraSembrada, siembraCosechada, siembraPerdida])

    expect(await screen.findByText('Manzanilla')).toBeInTheDocument()
    expect(screen.getByText('01/11/2026')).toBeInTheDocument()
    expect(screen.getAllByText('Caliente')).toHaveLength(2)
    expect(screen.getByText('Fría')).toBeInTheDocument()
    expect(screen.getByText('Causa: Plaga o enfermedad')).toBeInTheDocument()
    expect(screen.getByText('Plaga en las hojas')).toBeInTheDocument()
    expect(screen.getAllByText('Ciclo finalizado')).toHaveLength(2)
    expect(screen.getByRole('button', { name: 'Actualizar estado' })).toBeInTheDocument()
  })

  it('filtra por subhuerto y por estado, incluyendo subhuertos desactivados con siembras', async () => {
    renderLista(async () => [siembraSembrada, siembraCosechada, siembraPerdida])

    expect(await screen.findByText('Manzanilla')).toBeInTheDocument()
    expect(screen.getByRole('option', { name: 'Zona Antigua (desactivado)' })).toBeInTheDocument()

    await userEvent.selectOptions(screen.getByLabelText('Subhuerto'), '2')
    expect(screen.queryByText('Manzanilla')).not.toBeInTheDocument()
    expect(screen.getByText('Cedrón')).toBeInTheDocument()

    await userEvent.selectOptions(screen.getByLabelText('Estado del cultivo'), 'PERDIDO')
    expect(
      await screen.findByText('No hay siembras que coincidan con los filtros seleccionados.'),
    ).toBeInTheDocument()

    await userEvent.click(screen.getByRole('button', { name: 'Limpiar filtros' }))
    expect(await screen.findByText('Manzanilla')).toBeInTheDocument()
    expect(screen.getByText('Matico')).toBeInTheDocument()

    await userEvent.selectOptions(screen.getByLabelText('Estado del cultivo'), 'PERDIDO')
    expect(screen.queryByText('Manzanilla')).not.toBeInTheDocument()
    expect(screen.getByText('Matico')).toBeInTheDocument()
  })

  it('actualiza el estado desde el modal y muestra confirmacion', async () => {
    const alActualizarEstado = vi.fn().mockResolvedValue({
      ...siembraSembrada,
      estadoCultivo: 'EN_CRECIMIENTO',
    })

    renderLista(
      async () => [siembraSembrada],
      async () => subhuertosActivos,
      alActualizarEstado,
    )

    await userEvent.click(await screen.findByRole('button', { name: 'Actualizar estado' }))
    await userEvent.selectOptions(screen.getByLabelText('Nuevo estado'), 'EN_CRECIMIENTO')
    await userEvent.click(screen.getByRole('button', { name: 'Guardar estado' }))

    expect(
      await screen.findByText('Estado de la siembra actualizado correctamente'),
    ).toBeInTheDocument()
    await waitFor(() => {
      expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
    })
    expect(alActualizarEstado).toHaveBeenCalledWith(1, {
      estadoCultivo: 'EN_CRECIMIENTO',
      causaPerdida: null,
      observacionPerdida: null,
    })
  })

  it('ante un rechazo del backend mantiene el modal abierto y refresca la fila con el estado real', async () => {
    const alListar = vi
      .fn()
      .mockResolvedValueOnce([siembraSembrada])
      .mockResolvedValue([{ ...siembraSembrada, estadoCultivo: 'COSECHADO' }])
    const alActualizarEstado = vi
      .fn()
      .mockRejectedValue(
        new ApiError(400, 'La siembra ya finalizó su ciclo y no puede cambiar de estado'),
      )

    renderLista(alListar, async () => subhuertosActivos, alActualizarEstado)

    await userEvent.click(await screen.findByRole('button', { name: 'Actualizar estado' }))
    const selectorEstado = screen.getByLabelText('Nuevo estado')
    await userEvent.selectOptions(selectorEstado, 'COSECHADO')
    await userEvent.click(screen.getByRole('button', { name: 'Guardar estado' }))

    expect(
      await screen.findByText('La siembra ya finalizó su ciclo y no puede cambiar de estado'),
    ).toBeInTheDocument()
    expect(screen.getByRole('dialog')).toBeInTheDocument()
    expect(selectorEstado).toHaveValue('COSECHADO')
    expect(await screen.findByText('Ciclo finalizado')).toBeInTheDocument()
  })
})
