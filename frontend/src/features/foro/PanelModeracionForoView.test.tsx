import { afterEach, beforeEach, describe, expect, it } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { http, HttpResponse } from 'msw'
import { MemoryRouter } from 'react-router-dom'
import { servidorMock } from '../../test/servidorMock'
import { guardarSesion, limpiarSesion } from '../../api/sesion'
import { reiniciarMocksForo } from './foroMockHandlers'
import { PanelModeracionForoView } from './PanelModeracionForoView'

describe('PanelModeracionForoView', () => {
  beforeEach(() => {
    reiniciarMocksForo()
    guardarSesion({
      token: 'token-msp',
      rol: 'TECNICO_MSP',
      nombreCompleto: 'Carlos García',
    })
  })

  afterEach(() => {
    limpiarSesion()
  })

  it('lista publicaciones recientes con tipo, autor, enlace al hilo y botón suspender solo para USUARIO_FORO activo', async () => {
    render(
      <MemoryRouter>
        <PanelModeracionForoView />
      </MemoryRouter>,
    )

    expect(await screen.findByText(/Riego recomendado para manzanilla en sierra alta/i)).toBeInTheDocument()
    expect(screen.getByText('María P.')).toBeInTheDocument()
    expect(screen.getByText('Rosa L.')).toBeInTheDocument()

    const enlacesHilo = screen.getAllByRole('link', { name: 'Ver hilo' })
    expect(enlacesHilo[0]).toHaveAttribute('href', '/foro/1')

    const botonesSuspender = screen.getAllByRole('button', { name: 'Suspender usuario del foro' })
    expect(botonesSuspender).toHaveLength(1)
  })

  it('filtra por estado y muestra el mensaje vacío exacto cuando no hay publicaciones ocultas', async () => {
    const user = userEvent.setup()
    render(
      <MemoryRouter>
        <PanelModeracionForoView />
      </MemoryRouter>,
    )

    expect(await screen.findByText(/Riego recomendado para manzanilla/i)).toBeInTheDocument()

    await user.click(screen.getByRole('button', { name: 'Ocultas' }))

    expect(await screen.findByText('No hay publicaciones para mostrar.')).toBeInTheDocument()
  })

  it('valida motivo, oculta una publicación y muestra su auditoría en el filtro Ocultas', async () => {
    const user = userEvent.setup()
    render(
      <MemoryRouter>
        <PanelModeracionForoView />
      </MemoryRouter>,
    )

    expect(await screen.findByText(/Riego recomendado para manzanilla/i)).toBeInTheDocument()

    const botonesOcultar = screen.getAllByRole('button', { name: 'Ocultar' })
    await user.click(botonesOcultar[0])

    expect(
      screen.getByText(
        '¿Ocultar esta publicación? Dejará de verse en el foro y en V2 no se puede volver a mostrar.',
      ),
    ).toBeInTheDocument()

    await user.click(screen.getByRole('button', { name: 'Ocultar publicación' }))
    expect(screen.getByText('El motivo es obligatorio')).toBeInTheDocument()

    const campoMotivo = screen.getByLabelText('Motivo')
    await user.type(campoMotivo, 'Contenido fuera de tema médico')
    await user.click(screen.getByRole('button', { name: 'Ocultar publicación' }))

    expect(await screen.findByText('Publicación ocultada.')).toBeInTheDocument()

    await user.click(screen.getByRole('button', { name: 'Ocultas' }))
    expect(await screen.findByText(/Contenido fuera de tema médico/i)).toBeInTheDocument()
    expect(screen.getByText(/Carlos G\./)).toBeInTheDocument()
  })

  it('suspende una cuenta USUARIO_FORO con confirmación y actualiza el estado del autor', async () => {
    const user = userEvent.setup()
    render(
      <MemoryRouter>
        <PanelModeracionForoView />
      </MemoryRouter>,
    )

    expect(await screen.findByText('Rosa L.')).toBeInTheDocument()

    await user.click(screen.getByRole('button', { name: 'Suspender usuario del foro' }))

    expect(
      screen.getByText(
        '¿Suspender la cuenta de Rosa L.? No podrá iniciar sesión ni publicar, y en V2 no se puede reactivar.',
      ),
    ).toBeInTheDocument()

    await user.type(screen.getByLabelText('Motivo'), 'Incumplimiento reiterado de reglas')
    await user.click(screen.getByRole('button', { name: 'Suspender cuenta' }))

    expect(await screen.findByText('Cuenta suspendida: Rosa L.')).toBeInTheDocument()
    await waitFor(() => {
      expect(screen.queryByRole('button', { name: 'Suspender usuario del foro' })).not.toBeInTheDocument()
    })
    expect(screen.getByText('Cuenta suspendida')).toBeInTheDocument()
  })

  it('muestra error y permite reintentar cuando falla la carga de publicaciones', async () => {
    const user = userEvent.setup()
    servidorMock.use(
      http.get('*/api/msp/foro/publicaciones', () =>
        HttpResponse.json({ detail: 'Error interno' }, { status: 500 }),
      ),
    )

    render(
      <MemoryRouter>
        <PanelModeracionForoView />
      </MemoryRouter>,
    )

    expect(
      await screen.findByText('No se pudieron cargar las publicaciones para moderación.'),
    ).toBeInTheDocument()

    servidorMock.resetHandlers()
    await user.click(screen.getByRole('button', { name: 'Reintentar' }))

    expect(await screen.findByText(/Riego recomendado para manzanilla/i)).toBeInTheDocument()
  })
})
