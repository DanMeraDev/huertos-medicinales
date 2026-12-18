import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { http, HttpResponse } from 'msw'
import { MemoryRouter } from 'react-router'
import { server } from '../../test/mocks/server'
import { DirectorioComunidadesTabla } from './DirectorioComunidadesTabla'

describe('DirectorioComunidadesTabla', () => {
  it('renderiza la cabecera con Kinti, el mapa del Ecuador y el listado accesible', async () => {
    render(
      <MemoryRouter>
        <DirectorioComunidadesTabla />
      </MemoryRouter>,
    )

    expect(
      await screen.findByText(/Todos estos huertos están sembrando sus plantas, mira sus cultivos/i),
    ).toBeInTheDocument()
    expect(screen.getByRole('link', { name: /solicitar crear mi comunidad/i })).toHaveAttribute(
      'href',
      '/solicitar-comunidad',
    )
    expect(
      screen.getByRole('application', { name: 'Mapa interactivo de huertos comunitarios del Ecuador' }),
    ).toBeInTheDocument()
    expect(screen.getByText('Huerto Comunitario Allpa Viva')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Ver ficha' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Ver en el mapa' })).toBeInTheDocument()
  })

  it('abre FichaComunidadMapaModal al pulsar Ver ficha y MapaComunidadModal al pulsar Ver en el mapa', async () => {
    const user = userEvent.setup()
    render(
      <MemoryRouter>
        <DirectorioComunidadesTabla />
      </MemoryRouter>,
    )

    await user.click(await screen.findByRole('button', { name: 'Ver ficha' }))
    expect(
      await screen.findByRole('heading', { name: 'Huerto Comunitario Allpa Viva' }),
    ).toBeInTheDocument()
    await user.click(screen.getByRole('button', { name: 'Cerrar' }))

    await user.click(screen.getByRole('button', { name: 'Ver en el mapa' }))
    expect(
      await screen.findByRole('heading', { name: /ubicación territorial - huerto comunitario allpa viva/i }),
    ).toBeInTheDocument()
  })

  it('muestra el estado vacío con Kinti cuando no existen comunidades registradas', async () => {
    server.use(http.get('*/api/publico/comunidades', () => HttpResponse.json([])))

    render(
      <MemoryRouter>
        <DirectorioComunidadesTabla />
      </MemoryRouter>,
    )

    expect(
      await screen.findByText(/aún no se han registrado comunidades en la red\. ¡sé el primero en sembrar la tuya!/i),
    ).toBeInTheDocument()
  })

  it('muestra el error con botón Reintentar cuando falla la carga del directorio', async () => {
    const user = userEvent.setup()
    server.use(
      http.get('*/api/publico/comunidades', () =>
        HttpResponse.json({ detail: 'Error de red' }, { status: 500 }),
      ),
    )

    render(
      <MemoryRouter>
        <DirectorioComunidadesTabla />
      </MemoryRouter>,
    )

    expect(
      await screen.findByText('No se pudieron cargar las comunidades. Intenta de nuevo.'),
    ).toBeInTheDocument()
    server.resetHandlers()
    await user.click(screen.getByRole('button', { name: 'Reintentar' }))
    expect(await screen.findByText('Huerto Comunitario Allpa Viva')).toBeInTheDocument()
  })
})
