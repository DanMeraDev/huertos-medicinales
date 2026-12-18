import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, useLocation } from 'react-router'
import { describe, expect, it } from 'vitest'
import { InventarioBodegaPage, type InventarioBodegaPageProps } from './InventarioBodegaPage'

function UbicacionActual() {
  const { search } = useLocation()
  return <output aria-label="Ubicación actual">{search}</output>
}

function renderizar(ruta: string, props: InventarioBodegaPageProps = { rolInicial: 'RESPONSABLE_COMUNIDAD' }) {
  render(
    <MemoryRouter initialEntries={[ruta]}>
      <InventarioBodegaPage {...props} />
      <UbicacionActual />
    </MemoryRouter>,
  )
}

function pestana(nombre: string) {
  return screen.getByRole('tab', { name: nombre })
}

const PROPS_TECNICO: InventarioBodegaPageProps = {
  rolInicial: 'TECNICO_MSP',
  comunidadesDisponibles: [
    { id: 1, nombre: 'Comunidad San Francisco' },
    { id: 2, nombre: 'Comunidad Santa Clara' },
  ],
  comunidadIdInicial: 1,
}

describe('InventarioBodegaPage', () => {
  it('muestra las 3 pestañas con Material vegetal seleccionada por defecto', async () => {
    renderizar('/bodega/inventario')

    expect(screen.getByRole('heading', { name: 'Inventario de Bodega' })).toBeInTheDocument()
    expect(
      screen.getByText('Consulta y supervisión del inventario de las bodegas comunitarias.'),
    ).toBeInTheDocument()
    expect(screen.getAllByRole('tab')).toHaveLength(3)
    expect(pestana('Material vegetal')).toHaveAttribute('aria-selected', 'true')
    expect(pestana('Herramientas e implementos')).toHaveAttribute('aria-selected', 'false')
    expect(pestana('Abonos y compost')).toHaveAttribute('aria-selected', 'false')

    const panel = screen.getByRole('tabpanel', { name: 'Material vegetal' })
    expect(await within(panel).findAllByText('Manzanilla')).toHaveLength(2)
  })

  it('mantiene la baja de material vegetal en su pestaña', async () => {
    renderizar('/bodega/inventario')

    const panel = screen.getByRole('tabpanel', { name: 'Material vegetal' })
    await within(panel).findAllByText('Manzanilla')
    await userEvent.click(within(panel).getAllByRole('button', { name: 'Dar de baja' })[0])

    expect(screen.getByRole('dialog', { name: 'Dar de Baja Material Vegetal' })).toBeInTheDocument()
  })

  it('abre directo la pestaña indicada en ?pestana=', async () => {
    renderizar('/bodega/inventario?pestana=herramientas')

    expect(pestana('Herramientas e implementos')).toHaveAttribute('aria-selected', 'true')
    const panel = screen.getByRole('tabpanel', { name: 'Herramientas e implementos' })
    expect(await within(panel).findByText('Pala')).toBeInTheDocument()
    expect(within(panel).getByRole('button', { name: 'Registrar ingreso' })).toBeInTheDocument()
  })

  it('abre Material vegetal si ?pestana= tiene un valor inválido', async () => {
    renderizar('/bodega/inventario?pestana=desconocida')

    expect(pestana('Material vegetal')).toHaveAttribute('aria-selected', 'true')
    const panel = screen.getByRole('tabpanel', { name: 'Material vegetal' })
    expect(await within(panel).findAllByText('Manzanilla')).toHaveLength(2)
  })

  it('actualiza la dirección al cambiar de pestaña', async () => {
    renderizar('/bodega/inventario')

    await userEvent.click(pestana('Herramientas e implementos'))
    expect(screen.getByRole('status', { name: 'Ubicación actual' })).toHaveTextContent('?pestana=herramientas')
    expect(pestana('Herramientas e implementos')).toHaveAttribute('aria-selected', 'true')

    await userEvent.click(pestana('Abonos y compost'))
    expect(screen.getByRole('status', { name: 'Ubicación actual' })).toHaveTextContent('?pestana=abonos')
    const panelAbonos = screen.getByRole('tabpanel', { name: 'Abonos y compost' })
    expect(await within(panelAbonos).findByText('Humus de lombriz')).toBeInTheDocument()
    expect(panelAbonos).not.toHaveTextContent('Próximamente.')
  })

  it('abre directo la pestaña de abonos con ?pestana=abonos y muestra su inventario', async () => {
    renderizar('/bodega/inventario?pestana=abonos')

    expect(pestana('Abonos y compost')).toHaveAttribute('aria-selected', 'true')
    const panel = screen.getByRole('tabpanel', { name: 'Abonos y compost' })
    expect(await within(panel).findByText('Humus de lombriz')).toBeInTheDocument()
    expect(within(panel).getByText('35.5 kg')).toBeInTheDocument()
    expect(within(panel).getByRole('button', { name: 'Registrar ingreso' })).toBeInTheDocument()
    expect(panel).not.toHaveTextContent('Próximamente.')
  })

  it('muestra al Técnico MSP las herramientas sin botones con el selector fuera de las pestañas', async () => {
    renderizar('/bodega/inventario?pestana=herramientas', PROPS_TECNICO)

    const selector = screen.getByLabelText('Seleccionar Comunidad')
    expect(screen.getByRole('tabpanel')).not.toContainElement(selector)

    const panel = screen.getByRole('tabpanel', { name: 'Herramientas e implementos' })
    expect(await within(panel).findByText('Pala')).toBeInTheDocument()
    expect(within(panel).queryByRole('button', { name: 'Registrar ingreso' })).not.toBeInTheDocument()

    await userEvent.selectOptions(selector, '2')

    expect(
      await within(panel).findByText('Aún no hay herramientas ni implementos registrados en esta bodega.'),
    ).toBeInTheDocument()
  })
})
