import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router'
import { describe, expect, it } from 'vitest'
import { server } from '../../test/mocks/server'
import { herramientasConErrorHandler } from './bodegaMockHandlers'
import { InventarioHerramientas, type InventarioHerramientasProps } from './InventarioHerramientas'

function arbol(props: InventarioHerramientasProps) {
  return (
    <MemoryRouter initialEntries={['/bodega/inventario']}>
      <Routes>
        <Route path="/bodega/inventario" element={<InventarioHerramientas {...props} />} />
        <Route path="/bodega/ingreso-herramienta" element={<p>Formulario de ingreso de herramienta</p>} />
        <Route path="/bodega/reducir-herramienta" element={<p>Formulario de reducción de herramienta</p>} />
      </Routes>
    </MemoryRouter>
  )
}

function renderizar(props: InventarioHerramientasProps) {
  return render(arbol(props))
}

function nombresEnTabla() {
  const filas = within(screen.getByRole('table')).getAllByRole('row').slice(1)
  return filas.map((fila) => within(fila).getAllByRole('cell')[0].textContent)
}

function buscador() {
  return screen.getByRole('textbox', { name: 'Buscar por nombre de herramienta' })
}

describe('InventarioHerramientas', () => {
  it('muestra la tabla ordenada por nombre con categoría, cantidad, fecha y "Sin stock" en los registros en 0', async () => {
    renderizar({ comunidadId: 1, esResponsable: true })

    expect(await screen.findByRole('table')).toBeInTheDocument()
    expect(nombresEnTabla()).toEqual(['Azadón', 'Machete', 'Manguera', 'Pala', 'Tornillo'])

    const machete = screen.getByRole('row', { name: /Machete/ })
    expect(within(machete).getByText('Herramienta')).toBeInTheDocument()
    expect(within(machete).getByText('Sin stock')).toBeInTheDocument()
    expect(within(machete).getByText('28/11/2026')).toBeInTheDocument()

    const tornillo = screen.getByRole('row', { name: /Tornillo/ })
    expect(within(tornillo).getByText('Implemento')).toBeInTheDocument()
    expect(within(tornillo).getByText('120')).toBeInTheDocument()
    expect(within(tornillo).getByText('01/12/2026')).toBeInTheDocument()
    expect(within(tornillo).queryByText('Sin stock')).not.toBeInTheDocument()

    expect(screen.getByText('Mostrando 5 de 5')).toBeInTheDocument()
  })

  it('filtra mientras se escribe sin distinguir mayúsculas ni tildes', async () => {
    renderizar({ comunidadId: 1, esResponsable: true })
    await screen.findByRole('table')

    await userEvent.type(buscador(), 'AZADON')

    expect(nombresEnTabla()).toEqual(['Azadón'])
    expect(screen.getByText('Mostrando 1 de 5')).toBeInTheDocument()
  })

  it('combina la categoría con la búsqueda y Limpiar filtros vuelve a mostrar todo', async () => {
    renderizar({ comunidadId: 1, esResponsable: true })
    await screen.findByRole('table')

    await userEvent.click(screen.getByRole('radio', { name: 'Herramientas' }))
    await userEvent.type(buscador(), 'pa')

    expect(nombresEnTabla()).toEqual(['Pala'])
    expect(screen.getByText('Mostrando 1 de 5')).toBeInTheDocument()

    await userEvent.click(screen.getByRole('button', { name: 'Limpiar filtros' }))

    expect(screen.getByRole('radio', { name: 'Todas' })).toBeChecked()
    expect(buscador()).toHaveValue('')
    expect(nombresEnTabla()).toEqual(['Azadón', 'Machete', 'Manguera', 'Pala', 'Tornillo'])
  })

  it('muestra el mensaje sin resultados con Limpiar filtros en lugar de la tabla', async () => {
    renderizar({ comunidadId: 1, esResponsable: true })
    await screen.findByRole('table')

    await userEvent.click(screen.getByRole('radio', { name: 'Implementos' }))
    await userEvent.type(buscador(), 'pala')

    const mensaje = screen.getByText('No se encontraron registros con esos filtros.')
    expect(mensaje).toBeInTheDocument()
    expect(screen.queryByRole('table')).not.toBeInTheDocument()
    expect(screen.queryByText('No hay registros.')).not.toBeInTheDocument()

    const estado = mensaje.closest('[role="status"]') as HTMLElement
    await userEvent.click(within(estado).getByRole('button', { name: 'Limpiar filtros' }))

    expect(nombresEnTabla()).toHaveLength(5)
  })

  it('muestra el mensaje de bodega vacía al Responsable con el botón Registrar ingreso', async () => {
    renderizar({ comunidadId: 2, esResponsable: true })

    expect(
      await screen.findByText('Aún no hay herramientas ni implementos registrados en esta bodega.'),
    ).toBeInTheDocument()
    expect(screen.queryByRole('table')).not.toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Registrar ingreso' })).toBeInTheDocument()
  })

  it('muestra al Técnico MSP solo el mensaje de bodega vacía', async () => {
    renderizar({ comunidadId: 2, esResponsable: false })

    expect(
      await screen.findByText('Aún no hay herramientas ni implementos registrados en esta bodega.'),
    ).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Registrar ingreso' })).not.toBeInTheDocument()
  })

  it('muestra el error con Reintentar y vuelve a cargar al pulsarlo', async () => {
    server.use(herramientasConErrorHandler)
    renderizar({ comunidadId: 1, esResponsable: true })

    expect(
      await screen.findByText('No se pudo cargar el inventario de herramientas. Intenta de nuevo.'),
    ).toBeInTheDocument()
    expect(screen.queryByRole('table')).not.toBeInTheDocument()

    server.resetHandlers()
    await userEvent.click(screen.getByRole('button', { name: 'Reintentar' }))

    expect(await screen.findByRole('table')).toBeInTheDocument()
    expect(nombresEnTabla()).toHaveLength(5)
  })

  it('lleva al Responsable al formulario de ingreso con Registrar ingreso', async () => {
    renderizar({ comunidadId: 1, esResponsable: true })
    await screen.findByRole('table')

    await userEvent.click(screen.getByRole('button', { name: 'Registrar ingreso' }))

    expect(screen.getByText('Formulario de ingreso de herramienta')).toBeInTheDocument()
  })

  it('no muestra Registrar ingreso al Técnico MSP', async () => {
    renderizar({ comunidadId: 1, esResponsable: false })

    expect(await screen.findByRole('table')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Registrar ingreso' })).not.toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Reducir cantidad' })).not.toBeInTheDocument()
  })

  it('lleva al Responsable al formulario de reducción con Reducir cantidad', async () => {
    renderizar({ comunidadId: 1, esResponsable: true })
    await screen.findByRole('table')

    await userEvent.click(screen.getByRole('button', { name: 'Reducir cantidad' }))

    expect(screen.getByText('Formulario de reducción de herramienta')).toBeInTheDocument()
  })

  it('reinicia el filtro y la búsqueda y recarga al cambiar de comunidad', async () => {
    const { rerender } = renderizar({ comunidadId: 1, esResponsable: false })
    await screen.findByRole('table')

    await userEvent.click(screen.getByRole('radio', { name: 'Implementos' }))
    await userEvent.type(buscador(), 'man')
    expect(nombresEnTabla()).toEqual(['Manguera'])

    rerender(arbol({ comunidadId: 4, esResponsable: false }))

    expect(await screen.findByRole('radio', { name: 'Todas' })).toBeChecked()
    expect(buscador()).toHaveValue('')
    expect(nombresEnTabla()).toHaveLength(5)

    rerender(arbol({ comunidadId: 2, esResponsable: false }))

    expect(
      await screen.findByText('Aún no hay herramientas ni implementos registrados en esta bodega.'),
    ).toBeInTheDocument()
  })
})
