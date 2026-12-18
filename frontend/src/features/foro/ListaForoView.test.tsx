import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { http, HttpResponse } from 'msw'
import { MemoryRouter, Route, Routes } from 'react-router'
import { guardarSesion, cerrarSesion } from '../../api/sesion'
import { server } from '../../test/mocks/server'
import { reiniciarMocksForo } from './foroMockHandlers'
import { ListaForoView } from './ListaForoView'

describe('ListaForoView', () => {
  beforeEach(() => {
    reiniciarMocksForo()
    cerrarSesion()
  })

  afterEach(() => {
    cerrarSesion()
  })

  it('muestra el aviso educativo fijo, los hilos paginados con badge de rol y permite buscar y filtrar', async () => {
    const user = userEvent.setup()
    render(
      <MemoryRouter>
        <ListaForoView />
      </MemoryRouter>,
    )

    expect(
      await screen.findByText(/este foro es un espacio educativo comunitario y no reemplaza la consulta médica/i),
    ).toBeInTheDocument()
    expect(screen.getByText('Riego recomendado para manzanilla en sierra alta')).toBeInTheDocument()
    expect(screen.getByText('María P.')).toBeInTheDocument()
    expect(screen.getByText('Responsable de Comunidad')).toBeInTheDocument()
    expect(screen.getByText('2 respuestas')).toBeInTheDocument()
    expect(screen.getByRole('navigation', { name: 'Paginación' })).toBeInTheDocument()

    await user.type(screen.getByLabelText('Buscar en el foro'), 'hierba')
    expect(await screen.findByText('Cuidados de cosecha en luna menguante')).toBeInTheDocument()
    expect(screen.queryByText('Riego recomendado para manzanilla en sierra alta')).not.toBeInTheDocument()

    await user.clear(screen.getByLabelText('Buscar en el foro'))
    await user.selectOptions(screen.getByLabelText('Categoría'), 'CULTIVO')
    expect(await screen.findByText('Riego recomendado para manzanilla en sierra alta')).toBeInTheDocument()
  })

  it('muestra aviso con enlaces cuando un visitante pulsa Nueva consulta sin llamar al back', async () => {
    const user = userEvent.setup()
    render(
      <MemoryRouter>
        <ListaForoView />
      </MemoryRouter>,
    )

    await screen.findByText('Riego recomendado para manzanilla en sierra alta')
    await user.click(screen.getByRole('button', { name: 'Nueva consulta' }))

    expect(screen.getByText(/para publicar en el foro inicia sesión o crea tu cuenta/i)).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Iniciar sesión' })).toHaveAttribute('href', '/login')
    expect(screen.getByRole('link', { name: 'Crear cuenta para el Foro' })).toHaveAttribute(
      'href',
      '/foro/registro',
    )
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
  })

  it('muestra estados vacío, sin resultados y error con botón Reintentar', async () => {
    const user = userEvent.setup()
    server.use(
      http.get('*/api/publico/foro/hilos', () =>
        HttpResponse.json({
          contenido: [],
          pagina: 0,
          tamanio: 10,
          totalElementos: 0,
          totalPaginas: 0,
        }),
      ),
    )

    const { unmount } = render(
      <MemoryRouter>
        <ListaForoView />
      </MemoryRouter>,
    )
    expect(await screen.findByText('Aún no hay consultas en el foro.')).toBeInTheDocument()
    unmount()

    server.use(
      http.get('*/api/publico/foro/hilos', () =>
        HttpResponse.json({ detail: 'Falla de servidor' }, { status: 500 }),
      ),
    )
    render(
      <MemoryRouter>
        <ListaForoView />
      </MemoryRouter>,
    )
    expect(await screen.findByText('No se pudo cargar el foro.')).toBeInTheDocument()

    server.resetHandlers()
    await user.click(screen.getByRole('button', { name: 'Reintentar' }))
    expect(await screen.findByText('Riego recomendado para manzanilla en sierra alta')).toBeInTheDocument()

    await user.type(screen.getByLabelText('Buscar en el foro'), 'inexistente-xyz')
    expect(await screen.findByText('No se encontraron consultas con esos filtros.')).toBeInTheDocument()
  })

  it('permite a un usuario autenticado validar, crear una consulta y navegar a su detalle', async () => {
    const user = userEvent.setup({ delay: null })
    guardarSesion({
      token: 'token-demo',
      rol: 'RESPONSABLE_COMUNIDAD',
      nombreCompleto: 'Ana Torres',
    })

    render(
      <MemoryRouter initialEntries={['/foro']}>
        <Routes>
          <Route path="/foro" element={<ListaForoView />} />
          <Route path="/foro/:id" element={<div>Detalle del nuevo hilo</div>} />
        </Routes>
      </MemoryRouter>,
    )

    await screen.findByText('Riego recomendado para manzanilla en sierra alta')
    await user.click(screen.getByRole('button', { name: 'Nueva consulta' }))
    const dialogo = screen.getByRole('dialog', { name: 'Nueva consulta' })
    expect(dialogo).toBeInTheDocument()

    await user.click(within(dialogo).getByRole('button', { name: 'Publicar' }))
    expect(within(dialogo).getByText('La categoría es obligatoria')).toBeInTheDocument()
    expect(within(dialogo).getByText('El título es obligatorio')).toBeInTheDocument()
    expect(within(dialogo).getByText('El contenido es obligatorio')).toBeInTheDocument()

    await user.selectOptions(within(dialogo).getByLabelText('Categoría'), 'PLANTAS_MEDICINALES')
    await user.type(within(dialogo).getByLabelText('Título'), 'Uso tradicional del toronjil')
    await user.type(
      within(dialogo).getByLabelText('Contenido'),
      'Quisiera conocer recomendaciones de cultivo en maceta.',
    )
    await user.click(within(dialogo).getByRole('button', { name: 'Publicar' }))

    expect(await screen.findByText('Detalle del nuevo hilo')).toBeInTheDocument()
  })
})
