import { render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { delay, http, HttpResponse } from 'msw'
import { MemoryRouter } from 'react-router'
import { describe, expect, it } from 'vitest'
import { rankingMock } from '../features/ranking/rankingMockHandlers'
import { server } from '../test/mocks/server'
import { RankingComunidadesPage } from './RankingComunidadesPage'

const RUTA_RANKING = '*/api/publico/ranking/comunidades'
const NOTA_FORMULA =
  'El puntaje se calcula dividiendo los puntos acumulados de la comunidad entre sus voluntarios activos (mínimo 1) para comparar de forma justa a huertos pequeños y grandes.'
const MENSAJE_ERROR = 'No se pudo cargar el ranking. Intenta de nuevo.'

function renderizarPagina() {
  render(
    <MemoryRouter>
      <RankingComunidadesPage />
    </MemoryRouter>,
  )
  return userEvent.setup()
}

function registrarPeticiones() {
  const peticiones: string[] = []
  server.use(
    http.get(RUTA_RANKING, ({ request }) => {
      peticiones.push(new URL(request.url).search)
    }),
  )
  return peticiones
}

function obtenerPodio() {
  return screen.queryByRole('region', { name: 'Cuadro de honor de comunidades' })
}

function obtenerTabla() {
  return screen.queryByRole('region', { name: 'Tabla de posiciones de comunidades' })
}

function nombresDelPodio() {
  const podio = obtenerPodio()
  return podio
    ? within(podio).getAllByRole('heading', { level: 3 }).map((titulo) => titulo.textContent)
    : []
}

function posicionesDeLaTabla() {
  return screen
    .getAllByRole('row')
    .slice(1)
    .map((fila) => within(fila).getAllByRole('cell')[0].textContent)
}

describe('RankingComunidadesPage', () => {
  it('muestra la nota con la fórmula del puntaje', () => {
    renderizarPagina()

    expect(screen.getByText(NOTA_FORMULA)).toBeInTheDocument()
  })

  it('muestra las comunidades en el orden normalizado del servidor en el podio y la tabla', async () => {
    renderizarPagina()

    await waitFor(() =>
      expect(nombresDelPodio()).toEqual(rankingMock.slice(0, 3).map((comunidad) => comunidad.nombreComunidad)),
    )
    expect(posicionesDeLaTabla()).toEqual(['#1', '#2', '#3', '#4', '#5', '#6', '#7'])
    expect(screen.getByRole('row', { name: /Yaku Allpa.*20\.00/ })).toBeInTheDocument()
    expect(screen.getByRole('row', { name: /Verde Esperanza.*10\.00/ })).toBeInTheDocument()
  })

  it('muestra "Cargando ranking…" en cada petición', async () => {
    server.use(
      http.get(RUTA_RANKING, async () => {
        await delay(100)
      }),
    )
    const usuario = renderizarPagina()

    expect(screen.getByText('Cargando ranking…')).toBeInTheDocument()
    await waitFor(() => expect(screen.queryByText('Cargando ranking…')).not.toBeInTheDocument())

    await usuario.selectOptions(screen.getByLabelText('Tipo de huerto'), 'Integral')

    expect(screen.getByText('Cargando ranking…')).toBeInTheDocument()
    await waitFor(() => expect(screen.queryByText('Cargando ranking…')).not.toBeInTheDocument())
  })

  it('anuncia la cantidad de comunidades con aria-live', async () => {
    const usuario = renderizarPagina()

    expect(await screen.findByText('Mostrando 7 comunidades')).toHaveAttribute('aria-live', 'polite')

    await usuario.selectOptions(screen.getByLabelText('Tipo de huerto'), 'Integral')

    expect(await screen.findByText('Mostrando 3 comunidades')).toHaveAttribute('aria-live', 'polite')
  })

  it('ofrece las opciones de tipo y diseño de huerto con "Todos" por defecto', async () => {
    renderizarPagina()

    const opciones = (etiqueta: string) =>
      within(screen.getByLabelText(etiqueta))
        .getAllByRole<HTMLOptionElement>('option')
        .filter((opcion) => !opcion.disabled)
        .map((opcion) => opcion.textContent)

    await screen.findByText('Mostrando 7 comunidades')
    expect(opciones('Tipo de huerto')).toEqual(['Todos', 'Básico', 'Integral'])
    expect(opciones('Diseño principal')).toEqual(['Todos', 'En tierra', 'Vertical', 'Colgante', 'En piso'])
    expect(screen.getByLabelText('Tipo de huerto')).toHaveDisplayValue('Todos')
    expect(screen.getByLabelText('Diseño principal')).toHaveDisplayValue('Todos')
  })

  it('actualiza el podio y la tabla con posiciones desde 1 al filtrar por tipo de huerto', async () => {
    const peticiones = registrarPeticiones()
    const usuario = renderizarPagina()
    await screen.findByText('Mostrando 7 comunidades')

    await usuario.selectOptions(screen.getByLabelText('Tipo de huerto'), 'Integral')

    await screen.findByText('Mostrando 3 comunidades')
    expect(nombresDelPodio()).toEqual([
      'Huerto Comunitario Allpa Kawsay',
      'Huerto Medicinal Yaku Allpa',
      'Jardín Medicinal Chibuleo',
    ])
    expect(posicionesDeLaTabla()).toEqual(['#1', '#2', '#3'])
    expect(peticiones).toEqual(['', '?tipoHuerto=INTEGRAL'])
  })

  it('combina los filtros de tipo y diseño y quita el parámetro al volver a "Todos"', async () => {
    const peticiones = registrarPeticiones()
    const usuario = renderizarPagina()
    await screen.findByText('Mostrando 7 comunidades')

    await usuario.selectOptions(screen.getByLabelText('Tipo de huerto'), 'Integral')
    await usuario.selectOptions(screen.getByLabelText('Diseño principal'), 'Vertical')
    await screen.findByText('Mostrando 2 comunidades')
    await usuario.selectOptions(screen.getByLabelText('Tipo de huerto'), 'Todos')

    await waitFor(() =>
      expect(peticiones).toEqual([
        '',
        '?tipoHuerto=INTEGRAL',
        '?tipoHuerto=INTEGRAL&disenoPrincipal=VERTICAL',
        '?disenoPrincipal=VERTICAL',
      ]),
    )
  })

  it('descarta la respuesta de una petición anterior que llega tarde', async () => {
    let respuestasTardias = 0
    server.use(
      http.get(RUTA_RANKING, async ({ request }) => {
        if (new URL(request.url).searchParams.get('tipoHuerto') === 'INTEGRAL') {
          await delay(300)
          respuestasTardias += 1
        }
      }),
    )
    const usuario = renderizarPagina()
    await screen.findByText('Mostrando 7 comunidades')

    await usuario.selectOptions(screen.getByLabelText('Tipo de huerto'), 'Integral')
    await usuario.selectOptions(screen.getByLabelText('Tipo de huerto'), 'Todos')
    await usuario.selectOptions(screen.getByLabelText('Diseño principal'), 'Colgante')
    await screen.findByText('Mostrando 1 comunidades')
    await waitFor(() => expect(respuestasTardias).toBe(1))
    await delay(100)

    expect(screen.getByText('Mostrando 1 comunidades')).toBeInTheDocument()
    expect(nombresDelPodio()).toEqual(['Huerto Verde Esperanza'])
    expect(posicionesDeLaTabla()).toEqual(['#1'])
  })

  it('muestra "Limpiar filtros" solo con filtros activos y restablece únicamente tipo y diseño', async () => {
    const usuario = renderizarPagina()
    await screen.findByText('Mostrando 7 comunidades')
    expect(screen.queryByRole('button', { name: 'Limpiar filtros' })).not.toBeInTheDocument()

    await usuario.type(screen.getByLabelText(/buscar/i), 'Allpa')
    await usuario.selectOptions(screen.getByLabelText('Filtrar por provincia'), 'Pichincha')
    await usuario.selectOptions(screen.getByLabelText('Tipo de huerto'), 'Integral')
    await usuario.selectOptions(screen.getByLabelText('Diseño principal'), 'Vertical')
    await screen.findByText('Mostrando 2 comunidades')
    expect(screen.getByLabelText(/buscar/i)).toHaveValue('Allpa')
    expect(screen.getByLabelText('Filtrar por provincia')).toHaveValue('Pichincha')
    await usuario.click(screen.getByRole('button', { name: 'Limpiar filtros' }))

    await screen.findByText('Mostrando 7 comunidades')
    expect(screen.getByLabelText('Tipo de huerto')).toHaveDisplayValue('Todos')
    expect(screen.getByLabelText('Diseño principal')).toHaveDisplayValue('Todos')
    expect(screen.getByLabelText(/buscar/i)).toHaveValue('Allpa')
    expect(screen.getByLabelText('Filtrar por provincia')).toHaveValue('Pichincha')
    expect(screen.queryByRole('button', { name: 'Limpiar filtros' })).not.toBeInTheDocument()
  })

  it('muestra el estado vacío sin "Limpiar filtros" cuando no hay comunidades', async () => {
    server.use(http.get(RUTA_RANKING, () => HttpResponse.json([])))
    renderizarPagina()

    expect(await screen.findByText('Aún no hay comunidades en el ranking.')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Limpiar filtros' })).not.toBeInTheDocument()
    expect(obtenerPodio()).not.toBeInTheDocument()
    expect(obtenerTabla()).not.toBeInTheDocument()
  })

  it('muestra el estado sin resultados con filtros y recupera el ranking al limpiarlos', async () => {
    const usuario = renderizarPagina()
    await screen.findByText('Mostrando 7 comunidades')

    await usuario.selectOptions(screen.getByLabelText('Tipo de huerto'), 'Básico')
    await usuario.selectOptions(screen.getByLabelText('Diseño principal'), 'Vertical')

    expect(await screen.findByText('No hay comunidades con esos filtros.')).toBeInTheDocument()
    expect(obtenerPodio()).not.toBeInTheDocument()
    expect(obtenerTabla()).not.toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: 'Limpiar filtros' }))

    await screen.findByText('Mostrando 7 comunidades')
    expect(screen.queryByText('No hay comunidades con esos filtros.')).not.toBeInTheDocument()
    expect(nombresDelPodio()).toHaveLength(3)
    expect(obtenerTabla()).toBeInTheDocument()
  })

  it('muestra el error fijo y reintenta con los filtros actuales', async () => {
    const usuario = renderizarPagina()
    await screen.findByText('Mostrando 7 comunidades')
    server.use(
      http.get(RUTA_RANKING, () => HttpResponse.json({ detail: 'Detalle técnico' }, { status: 500 }), {
        once: true,
      }),
    )
    const peticiones = registrarPeticiones()

    await usuario.selectOptions(screen.getByLabelText('Tipo de huerto'), 'Integral')

    expect(await screen.findByRole('alert')).toHaveTextContent(MENSAJE_ERROR)
    expect(screen.queryByText('Detalle técnico')).not.toBeInTheDocument()
    expect(obtenerPodio()).not.toBeInTheDocument()
    expect(obtenerTabla()).not.toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: 'Reintentar' }))

    await screen.findByText('Mostrando 3 comunidades')
    expect(screen.queryByRole('alert')).not.toBeInTheDocument()
    expect(peticiones).toEqual(['?tipoHuerto=INTEGRAL', '?tipoHuerto=INTEGRAL'])
  })

  it('muestra 0.00 y el mensaje motivacional cuando todas las comunidades tienen 0 puntos', async () => {
    server.use(
      http.get(RUTA_RANKING, () =>
        HttpResponse.json(
          rankingMock.map((comunidad) => ({ ...comunidad, puntosComunidad: 0, puntajeNormalizado: 0 })),
        ),
      ),
    )
    renderizarPagina()

    expect(
      await screen.findByText('¡Sé parte de la primera comunidad en sumar puntos ancestrales!'),
    ).toBeInTheDocument()
    expect(nombresDelPodio()).toHaveLength(3)
    expect(screen.getAllByRole('cell', { name: '0.00' })).toHaveLength(7)
  })

  it('aplica los filtros locales sin nuevas peticiones, sin cambiar el podio y sin renumerar', async () => {
    const peticiones = registrarPeticiones()
    const usuario = renderizarPagina()
    await screen.findByText('Mostrando 7 comunidades')
    const podioInicial = nombresDelPodio()

    await usuario.type(screen.getByLabelText(/buscar/i), 'Chibuleo')
    expect(posicionesDeLaTabla()).toEqual(['#5'])

    await usuario.clear(screen.getByLabelText(/buscar/i))
    await usuario.selectOptions(screen.getByLabelText('Filtrar por provincia'), 'Loja')
    expect(posicionesDeLaTabla()).toEqual(['#7'])

    expect(nombresDelPodio()).toEqual(podioInicial)
    expect(screen.getByText('Mostrando 7 comunidades')).toBeInTheDocument()
    expect(peticiones).toEqual([''])
  })
})
