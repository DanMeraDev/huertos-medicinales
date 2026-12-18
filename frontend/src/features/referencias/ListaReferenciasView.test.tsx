import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { http, HttpResponse } from 'msw'
import { server } from '../../test/mocks/server'
import { ListaReferenciasView } from './ListaReferenciasView'

describe('ListaReferenciasView', () => {
  it('muestra las referencias ordenadas alfabéticamente y su detalle de uso', async () => {
    server.use(
      http.get('*/api/publico/referencias', () =>
        HttpResponse.json([
          {
            referenciaApa: 'Zorrilla, A. (2020). Flora andina. Quito: Editorial.',
            totalPlantas: 2,
            totalSaberes: 0,
            usadoEnCalendarioLunar: false,
            detalleUso: 'Se usa en: 2 plantas',
          },
          {
            referenciaApa: 'Andrade, M. (2019). Saberes del páramo. Quito: MSP.',
            totalPlantas: 20,
            totalSaberes: 11,
            usadoEnCalendarioLunar: true,
            detalleUso: 'Se usa en: 20 plantas · 11 saberes ancestrales · Calendario lunar',
          },
        ]),
      ),
    )

    render(<ListaReferenciasView />)

    expect(await screen.findByRole('heading', { level: 1, name: 'Referencias bibliográficas' })).toBeInTheDocument()

    const items = screen.getAllByRole('listitem')
    expect(items[0]).toHaveTextContent('Andrade, M. (2019). Saberes del páramo. Quito: MSP.')
    expect(items[0]).toHaveTextContent('Se usa en: 20 plantas · 11 saberes ancestrales · Calendario lunar')
    expect(items[1]).toHaveTextContent('Zorrilla, A. (2020). Flora andina. Quito: Editorial.')
    expect(items[1]).toHaveTextContent('Se usa en: 2 plantas')
  })

  it('muestra mensaje cuando aún no hay referencias registradas', async () => {
    server.use(http.get('*/api/publico/referencias', () => HttpResponse.json([])))

    render(<ListaReferenciasView />)

    expect(await screen.findByText('Aún no hay referencias registradas.')).toBeInTheDocument()
  })

  it('muestra error y permite reintentar cuando falla la carga', async () => {
    let intentos = 0
    server.use(
      http.get('*/api/publico/referencias', () => {
        intentos += 1
        if (intentos === 1) {
          return HttpResponse.json({ detail: 'Error interno' }, { status: 500 })
        }
        return HttpResponse.json([
          {
            referenciaApa: 'Ministerio de Salud Pública del Ecuador. (2017). Implementación de huertos medicinales en los establecimientos de salud del primer nivel de atención. Lineamientos. Quito: MSP.',
            totalPlantas: 20,
            totalSaberes: 0,
            usadoEnCalendarioLunar: false,
            detalleUso: 'Se usa en: 20 plantas',
          },
        ])
      }),
    )

    const usuario = userEvent.setup()
    render(<ListaReferenciasView />)

    expect(await screen.findByText('No se pudieron cargar las referencias. Intenta de nuevo.')).toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: 'Reintentar' }))

    await waitFor(() => {
      expect(
        screen.getByText('Ministerio de Salud Pública del Ecuador. (2017). Implementación de huertos medicinales en los establecimientos de salud del primer nivel de atención. Lineamientos. Quito: MSP.'),
      ).toBeInTheDocument()
    })
  })
})