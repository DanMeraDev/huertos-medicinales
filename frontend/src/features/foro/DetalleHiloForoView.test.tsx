import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { http, HttpResponse } from 'msw'
import { MemoryRouter } from 'react-router'
import { cerrarSesion, guardarSesion } from '../../api/sesion'
import { server } from '../../test/mocks/server'
import { DetalleHiloForoView } from './DetalleHiloForoView'
import { reiniciarMocksForo } from './foroMockHandlers'

describe('DetalleHiloForoView', () => {
  beforeEach(() => {
    reiniciarMocksForo()
    cerrarSesion()
  })

  afterEach(() => {
    cerrarSesion()
  })

  it('muestra el detalle del hilo, badges de rol y la insignia Nota Oficial MSP', async () => {
    render(
      <MemoryRouter>
        <DetalleHiloForoView hiloId={1} />
      </MemoryRouter>,
    )

    expect(await screen.findByRole('heading', { name: 'Riego recomendado para manzanilla en sierra alta' })).toBeInTheDocument()
    expect(screen.getByText('María P.')).toBeInTheDocument()
    expect(screen.getByText('Carlos G.')).toBeInTheDocument()
    expect(screen.getByText('Técnico MSP')).toBeInTheDocument()
    expect(screen.getByText('Nota Oficial MSP')).toBeInTheDocument()
    expect(screen.getByText('Rosa L.')).toBeInTheDocument()
    expect(screen.getByText('Ciudadano')).toBeInTheDocument()
  })

  it('renderiza contenido con etiquetas HTML como texto plano sin ejecutarlo', async () => {
    server.use(
      http.get('*/api/publico/foro/hilos/99', () =>
        HttpResponse.json({
          id: 99,
          titulo: 'Consulta segura <script>alert(1)</script>',
          contenido: '<img src=x onerror="alert(1)">Texto visible',
          categoria: 'GENERAL',
          autorNombre: 'Pedro R.',
          autorRol: 'USUARIO_FORO',
          creadoEn: '2026-12-12T10:00:00',
          mensajes: [],
        }),
      ),
    )

    const { container } = render(
      <MemoryRouter>
        <DetalleHiloForoView hiloId={99} />
      </MemoryRouter>,
    )

    expect(
      await screen.findByRole('heading', { name: 'Consulta segura <script>alert(1)</script>' }),
    ).toBeInTheDocument()
    expect(screen.getByText('<img src=x onerror="alert(1)">Texto visible')).toBeInTheDocument()
    expect(container.querySelector('script')).not.toBeInTheDocument()
    expect(container.querySelector('img[src="x"]')).not.toBeInTheDocument()
  })

  it('muestra aviso con enlaces cuando un visitante intenta responder', async () => {
    const user = userEvent.setup()
    render(
      <MemoryRouter>
        <DetalleHiloForoView hiloId={1} />
      </MemoryRouter>,
    )

    await screen.findByRole('heading', { name: 'Riego recomendado para manzanilla en sierra alta' })
    await user.click(screen.getByRole('button', { name: 'Publicar respuesta' }))

    expect(screen.getByText(/para publicar en el foro inicia sesión o crea tu cuenta/i)).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Iniciar sesión' })).toHaveAttribute('href', '/login')
    expect(screen.getByRole('link', { name: 'Crear cuenta para el Foro' })).toHaveAttribute(
      'href',
      '/foro/registro',
    )
  })

  it('permite a un usuario autenticado validar y publicar una respuesta', async () => {
    const user = userEvent.setup()
    guardarSesion({
      token: 'token-demo',
      rol: 'TECNICO_SIS',
      nombreCompleto: 'Ana Torres',
    })

    render(
      <MemoryRouter>
        <DetalleHiloForoView hiloId={1} />
      </MemoryRouter>,
    )

    await screen.findByRole('heading', { name: 'Riego recomendado para manzanilla en sierra alta' })
    await user.click(screen.getByRole('button', { name: 'Publicar respuesta' }))
    expect(screen.getByText('El contenido es obligatorio')).toBeInTheDocument()

    await user.type(screen.getByLabelText('Responder'), 'Agradecemos el dato compartido por la comunidad.')
    await user.click(screen.getByRole('button', { name: 'Publicar respuesta' }))

    expect(await screen.findByText('Tu respuesta fue publicada.')).toBeInTheDocument()
    expect(screen.getByText('Agradecemos el dato compartido por la comunidad.')).toBeInTheDocument()
  })

  it('muestra mensaje exacto cuando el hilo no existe (404)', async () => {
    render(
      <MemoryRouter>
        <DetalleHiloForoView hiloId={999} />
      </MemoryRouter>,
    )

    expect(await screen.findByText('El hilo indicado no existe')).toBeInTheDocument()
  })
})
