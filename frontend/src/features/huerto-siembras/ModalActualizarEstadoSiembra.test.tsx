import { render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { useState } from 'react'
import { describe, expect, it, vi } from 'vitest'
import { ApiError } from '../../api/client'
import { ModalActualizarEstadoSiembra } from './ModalActualizarEstadoSiembra'
import type { ActualizarEstadoSiembraRequest, SiembraDetalle } from './siembrasApi'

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

function renderModal(
  siembra: SiembraDetalle,
  alActualizarEstado: (
    id: number,
    datos: ActualizarEstadoSiembraRequest,
  ) => Promise<SiembraDetalle>,
  alError?: (siembraId: number) => void,
) {
  const alCerrar = vi.fn()
  const alExito = vi.fn()
  render(
    <ModalActualizarEstadoSiembra
      abierto
      siembra={siembra}
      alCerrar={alCerrar}
      alExito={alExito}
      alError={alError}
      alActualizarEstado={alActualizarEstado}
    />,
  )
  return { alCerrar, alExito }
}

describe('ModalActualizarEstadoSiembra', () => {
  it('desde SEMBRADO ofrece EN_CRECIMIENTO, COSECHADO y PERDIDO', () => {
    const alActualizarEstado = vi.fn()
    renderModal(siembraMock({}), alActualizarEstado)

    const selector = screen.getByLabelText('Nuevo estado')
    expect(within(selector).getByRole('option', { name: 'En crecimiento' })).toBeInTheDocument()
    expect(within(selector).getByRole('option', { name: 'Cosechado' })).toBeInTheDocument()
    expect(within(selector).getByRole('option', { name: 'Perdido' })).toBeInTheDocument()
    expect(within(selector).queryByRole('option', { name: 'Sembrado' })).not.toBeInTheDocument()
  })

  it('desde EN_CRECIMIENTO ofrece solo COSECHADO y PERDIDO', () => {
    const alActualizarEstado = vi.fn()
    renderModal(siembraMock({ estadoCultivo: 'EN_CRECIMIENTO' }), alActualizarEstado)

    const selector = screen.getByLabelText('Nuevo estado')
    expect(within(selector).queryByRole('option', { name: 'En crecimiento' })).not.toBeInTheDocument()
    expect(within(selector).queryByRole('option', { name: 'Sembrado' })).not.toBeInTheDocument()
    expect(within(selector).getByRole('option', { name: 'Cosechado' })).toBeInTheDocument()
    expect(within(selector).getByRole('option', { name: 'Perdido' })).toBeInTheDocument()
  })

  it('al elegir PERDIDO muestra causa obligatoria y observacion; al elegir COSECHADO muestra el aviso de estado final', async () => {
    const alActualizarEstado = vi.fn()
    renderModal(siembraMock({}), alActualizarEstado)

    await userEvent.selectOptions(screen.getByLabelText('Nuevo estado'), 'PERDIDO')
    const selectorCausa = screen.getByLabelText('Causa de pérdida')
    expect(within(selectorCausa).getByRole('option', { name: 'Helada o clima extremo' })).toBeInTheDocument()
    expect(within(selectorCausa).getByRole('option', { name: 'Plaga o enfermedad' })).toBeInTheDocument()
    expect(within(selectorCausa).getByRole('option', { name: 'Sequía o falta de riego' })).toBeInTheDocument()
    expect(within(selectorCausa).getByRole('option', { name: 'Suelo inadecuado' })).toBeInTheDocument()
    expect(within(selectorCausa).getByRole('option', { name: 'Daño externo' })).toBeInTheDocument()
    expect(within(selectorCausa).getByRole('option', { name: 'Caducidad o pudrición' })).toBeInTheDocument()
    expect(screen.getByLabelText('Observación (opcional)')).toBeInTheDocument()
    expect(screen.getByText('0/300 caracteres')).toBeInTheDocument()
    expect(
      screen.getByText('Este es un estado final: la siembra ya no podrá cambiar de estado.'),
    ).toBeInTheDocument()

    await userEvent.selectOptions(screen.getByLabelText('Nuevo estado'), 'COSECHADO')
    expect(screen.queryByLabelText('Causa de pérdida')).not.toBeInTheDocument()
    expect(
      screen.getByText('Este es un estado final: la siembra ya no podrá cambiar de estado.'),
    ).toBeInTheDocument()
  })

  it('PERDIDO sin causa muestra el error exacto y no llama a la API', async () => {
    const alActualizarEstado = vi.fn().mockResolvedValue(siembraMock({ estadoCultivo: 'PERDIDO' }))
    renderModal(siembraMock({}), alActualizarEstado)

    await userEvent.selectOptions(screen.getByLabelText('Nuevo estado'), 'PERDIDO')
    await userEvent.click(screen.getByRole('button', { name: 'Guardar estado' }))

    expect(
      await screen.findByText('La causa de pérdida es obligatoria cuando el cultivo se marca como perdido'),
    ).toBeInTheDocument()
    expect(alActualizarEstado).not.toHaveBeenCalled()
    expect(screen.getByRole('dialog')).toBeInTheDocument()
  })

  it('guardar PERDIDO envia causa y observacion y avisa el exito', async () => {
    const alActualizarEstado = vi.fn().mockResolvedValue(
      siembraMock({
        estadoCultivo: 'PERDIDO',
        causaPerdida: 'SEQUIA_FALTA_RIEGO',
        observacionPerdida: 'Falta de riego',
      }),
    )
    const { alCerrar, alExito } = renderModal(siembraMock({}), alActualizarEstado)

    await userEvent.selectOptions(screen.getByLabelText('Nuevo estado'), 'PERDIDO')
    await userEvent.selectOptions(screen.getByLabelText('Causa de pérdida'), 'SEQUIA_FALTA_RIEGO')
    await userEvent.type(screen.getByLabelText('Observación (opcional)'), 'Falta de riego')
    await userEvent.click(screen.getByRole('button', { name: 'Guardar estado' }))

    await waitFor(() => {
      expect(alExito).toHaveBeenCalledWith(
        expect.objectContaining({ estadoCultivo: 'PERDIDO', causaPerdida: 'SEQUIA_FALTA_RIEGO' }),
      )
    })
    expect(alCerrar).toHaveBeenCalled()
    expect(alActualizarEstado).toHaveBeenCalledWith(1, {
      estadoCultivo: 'PERDIDO',
      causaPerdida: 'SEQUIA_FALTA_RIEGO',
      observacionPerdida: 'Falta de riego',
    })
  })

  it('ante un 400 mantiene el modal abierto, conserva la seleccion y pide refrescar la fila', async () => {
    const alActualizarEstado = vi
      .fn()
      .mockRejectedValue(
        new ApiError(400, 'La siembra ya finalizó su ciclo y no puede cambiar de estado'),
      )
    const alError = vi.fn()
    const { alCerrar } = renderModal(siembraMock({}), alActualizarEstado, alError)

    const selector = screen.getByLabelText('Nuevo estado')
    await userEvent.selectOptions(selector, 'COSECHADO')
    await userEvent.click(screen.getByRole('button', { name: 'Guardar estado' }))

    expect(
      await screen.findByText('La siembra ya finalizó su ciclo y no puede cambiar de estado'),
    ).toBeInTheDocument()
    expect(screen.getByRole('dialog')).toBeInTheDocument()
    expect(selector).toHaveValue('COSECHADO')
    expect(alError).toHaveBeenCalledWith(1)
    expect(alCerrar).not.toHaveBeenCalled()
  })

  it('ante un 404 mantiene el modal abierto y pide refrescar la fila', async () => {
    const alActualizarEstado = vi
      .fn()
      .mockRejectedValue(
        new ApiError(404, 'La siembra no existe en el huerto de tu comunidad'),
      )
    const alError = vi.fn()
    const { alCerrar } = renderModal(siembraMock({}), alActualizarEstado, alError)

    await userEvent.selectOptions(screen.getByLabelText('Nuevo estado'), 'PERDIDO')
    await userEvent.selectOptions(screen.getByLabelText('Causa de pérdida'), 'PLAGA_ENFERMEDAD')
    await userEvent.click(screen.getByRole('button', { name: 'Guardar estado' }))

    expect(
      await screen.findByText('La siembra no existe en el huerto de tu comunidad'),
    ).toBeInTheDocument()
    expect(screen.getByRole('dialog')).toBeInTheDocument()
    expect(screen.getByLabelText('Causa de pérdida')).toHaveValue('PLAGA_ENFERMEDAD')
    expect(alError).toHaveBeenCalledWith(1)
    expect(alCerrar).not.toHaveBeenCalled()
  })

  it('cierra con Escape y devuelve el foco al boton que lo abrio', async () => {
    const alActualizarEstado = vi.fn()

    function ArnesModal() {
      const [abierto, setAbierto] = useState(false)
      return (
        <>
          <button type="button" onClick={() => setAbierto(true)}>
            Abrir actualización
          </button>
          <ModalActualizarEstadoSiembra
            abierto={abierto}
            siembra={siembraMock({})}
            alCerrar={() => setAbierto(false)}
            alActualizarEstado={alActualizarEstado}
          />
        </>
      )
    }

    render(<ArnesModal />)

    const botonAbrir = screen.getByRole('button', { name: 'Abrir actualización' })
    await userEvent.click(botonAbrir)
    expect(screen.getByRole('dialog')).toBeInTheDocument()

    await userEvent.keyboard('{Escape}')

    await waitFor(() => {
      expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
    })
    expect(botonAbrir).toHaveFocus()
  })
})
