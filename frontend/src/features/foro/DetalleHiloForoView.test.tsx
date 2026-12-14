import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { http, HttpResponse } from 'msw'
import { MemoryRouter, Route, Routes } from 'react-router'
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

  it('no muestra controles de moderación ni Nota Oficial MSP a usuarios sin rol TECNICO_MSP', async () => {
    guardarSesion({
      token: 'token-ciudadano',
      rol: 'USUARIO_FORO',
      nombreCompleto: 'Ana Torres',
    })

    render(
      <MemoryRouter>
        <DetalleHiloForoView hiloId={1} />
      </MemoryRouter>,
    )

    expect(await screen.findByText(/Riego recomendado para manzanilla/i)).toBeInTheDocument()
    expect(screen.queryByLabelText('Publicar como Nota Oficial MSP')).not.toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Ocultar' })).not.toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Suspender usuario del foro' })).not.toBeInTheDocument()
  })

  it('permite al TECNICO_MSP publicar una respuesta marcada como Nota Oficial MSP', async () => {
    const user = userEvent.setup()
    guardarSesion({
      token: 'token-msp',
      rol: 'TECNICO_MSP',
      nombreCompleto: 'Carlos García',
    })

    render(
      <MemoryRouter>
        <DetalleHiloForoView hiloId={1} />
      </MemoryRouter>,
    )

    expect(await screen.findByText(/Riego recomendado para manzanilla/i)).toBeInTheDocument()

    const casillaOficial = screen.getByLabelText('Publicar como Nota Oficial MSP')
    expect(casillaOficial).not.toBeChecked()
    await user.click(casillaOficial)
    expect(casillaOficial).toBeChecked()

    await user.type(screen.getByLabelText('Responder'), 'Acudir al centro de salud si hay fiebre persistente.')
    await user.click(screen.getByRole('button', { name: 'Publicar respuesta' }))

    expect(await screen.findByText(/Acudir al centro de salud si hay fiebre persistente\./i)).toBeInTheDocument()
    expect(screen.getAllByText('Nota Oficial MSP').length).toBeGreaterThanOrEqual(2)
  })

  it('permite al TECNICO_MSP ocultar una respuesta desde el detalle del hilo', async () => {
    const user = userEvent.setup()
    guardarSesion({
      token: 'token-msp',
      rol: 'TECNICO_MSP',
      nombreCompleto: 'Carlos García',
    })

    render(
      <MemoryRouter>
        <DetalleHiloForoView hiloId={1} />
      </MemoryRouter>,
    )

    expect(
      await screen.findByText('En nuestro huerto nos funcionó regar cada tres días en época seca.'),
    ).toBeInTheDocument()

    const botonesOcultar = screen.getAllByRole('button', { name: 'Ocultar' })
    await user.click(botonesOcultar[botonesOcultar.length - 1])

    await user.type(screen.getByLabelText('Motivo'), 'Información sin respaldo técnico')
    await user.click(screen.getByRole('button', { name: 'Ocultar publicación' }))

    expect(await screen.findByText('Publicación ocultada.')).toBeInTheDocument()
    expect(
      screen.queryByText('En nuestro huerto nos funcionó regar cada tres días en época seca.'),
    ).not.toBeInTheDocument()
  })

  it('permite al TECNICO_MSP suspender una cuenta USUARIO_FORO desde el detalle del hilo', async () => {
    const user = userEvent.setup()
    guardarSesion({
      token: 'token-msp',
      rol: 'TECNICO_MSP',
      nombreCompleto: 'Carlos García',
    })

    render(
      <MemoryRouter>
        <DetalleHiloForoView hiloId={1} />
      </MemoryRouter>,
    )

    expect(await screen.findByText('Rosa L.')).toBeInTheDocument()
    await user.click(screen.getByRole('button', { name: 'Suspender usuario del foro' }))

    await user.type(screen.getByLabelText('Motivo'), 'Uso indebido del espacio')
    await user.click(screen.getByRole('button', { name: 'Suspender cuenta' }))

    expect(await screen.findByText('Cuenta suspendida: Rosa L.')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Suspender usuario del foro' })).not.toBeInTheDocument()
  })

  it('permite al TECNICO_MSP ocultar el hilo completo y vuelve a /foro con la notificación', async () => {
    const user = userEvent.setup()
    guardarSesion({
      token: 'token-msp',
      rol: 'TECNICO_MSP',
      nombreCompleto: 'Carlos García',
    })

    render(
      <MemoryRouter initialEntries={['/foro/1']}>
        <Routes>
          <Route path="/foro/:id" element={<DetalleHiloForoView hiloId={1} />} />
          <Route path="/foro" element={<div>Lista del foro</div>} />
        </Routes>
      </MemoryRouter>,
    )

    expect(await screen.findByText(/Riego recomendado para manzanilla/i)).toBeInTheDocument()

    const botonesOcultar = screen.getAllByRole('button', { name: 'Ocultar' })
    await user.click(botonesOcultar[0])

    await user.type(screen.getByLabelText('Motivo'), 'Hilo duplicado sin consulta válida')
    await user.click(screen.getByRole('button', { name: 'Ocultar publicación' }))

    expect(await screen.findByText('Lista del foro')).toBeInTheDocument()
  })
})
