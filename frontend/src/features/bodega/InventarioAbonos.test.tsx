import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router'
import { describe, expect, it } from 'vitest'
import { server } from '../../test/mocks/server'
import { abonosConErrorHandler } from './bodegaMockHandlers'
import { InventarioAbonos, type InventarioAbonosProps } from './InventarioAbonos'

const TODOS_LOS_NOMBRES = ['Biol de alfalfa', 'Bokashi', 'Compost de cocina', 'Compost húmedo', 'Humus de lombriz']

function arbol(props: InventarioAbonosProps) {
  return (
    <MemoryRouter initialEntries={['/bodega/inventario']}>
      <Routes>
        <Route path="/bodega/inventario" element={<InventarioAbonos {...props} />} />
        <Route path="/bodega/ingreso-abono" element={<p>Formulario de ingreso de abono</p>} />
        <Route path="/bodega/reducir-abono" element={<p>Formulario de reducción de abono</p>} />
      </Routes>
    </MemoryRouter>
  )
}

function renderizar(props: InventarioAbonosProps) {
  return render(arbol(props))
}

function nombresEnTabla() {
  const filas = within(screen.getByRole('table')).getAllByRole('row').slice(1)
  return filas.map((fila) => within(fila).getAllByRole('cell')[0].firstChild?.textContent)
}

function buscador() {
  return screen.getByRole('textbox', { name: 'Buscar abono por nombre' })
}

describe('InventarioAbonos', () => {
  it('muestra la tabla ordenada por nombre con el contador y las opciones de categoría', async () => {
    renderizar({ comunidadId: 1, esResponsable: true })

    expect(await screen.findByRole('table')).toBeInTheDocument()
    expect(nombresEnTabla()).toEqual(TODOS_LOS_NOMBRES)
    expect(screen.getByText('Mostrando 5 de 5')).toBeInTheDocument()

    const categorias = screen.getByRole('radiogroup', { name: 'Categoría' })
    expect(within(categorias).getAllByRole('radio').map((opcion) => opcion.parentElement?.textContent)).toEqual([
      'Todos',
      'Abonos orgánicos',
      'Compost',
    ])
    expect(screen.getByRole('radio', { name: 'Todos' })).toBeChecked()
    expect(buscador()).toBeInTheDocument()
  })

  it('filtra mientras se escribe sin distinguir mayúsculas ni tildes', async () => {
    renderizar({ comunidadId: 1, esResponsable: true })
    await screen.findByRole('table')

    await userEvent.type(buscador(), 'HUMUS')

    expect(nombresEnTabla()).toEqual(['Humus de lombriz'])
    expect(screen.getByText('Mostrando 1 de 5')).toBeInTheDocument()
  })

  it('combina Compost con la búsqueda sin mostrar el abono orgánico y Limpiar filtros vuelve a Todos', async () => {
    renderizar({ comunidadId: 1, esResponsable: true })
    await screen.findByRole('table')

    await userEvent.click(screen.getByRole('radio', { name: 'Compost' }))
    await userEvent.type(buscador(), 'hum')

    expect(nombresEnTabla()).toEqual(['Compost húmedo'])
    expect(screen.queryByText('Humus de lombriz')).not.toBeInTheDocument()
    expect(screen.getByText('Mostrando 1 de 5')).toBeInTheDocument()

    await userEvent.click(screen.getByRole('button', { name: 'Limpiar filtros' }))

    expect(screen.getByRole('radio', { name: 'Todos' })).toBeChecked()
    expect(buscador()).toHaveValue('')
    expect(nombresEnTabla()).toEqual(TODOS_LOS_NOMBRES)
  })

  it('muestra el mensaje sin resultados con Limpiar filtros en lugar de la tabla', async () => {
    renderizar({ comunidadId: 1, esResponsable: true })
    await screen.findByRole('table')

    await userEvent.click(screen.getByRole('radio', { name: 'Compost' }))
    await userEvent.type(buscador(), 'bokashi')

    const mensaje = screen.getByText('No se encontraron registros con esos filtros.')
    expect(mensaje).toBeInTheDocument()
    expect(screen.queryByRole('table')).not.toBeInTheDocument()
    expect(screen.getByText('Mostrando 0 de 5')).toBeInTheDocument()

    const estado = mensaje.closest('[role="status"]') as HTMLElement
    await userEvent.click(within(estado).getByRole('button', { name: 'Limpiar filtros' }))

    expect(nombresEnTabla()).toEqual(TODOS_LOS_NOMBRES)
  })

  it('muestra el mensaje de bodega vacía al Responsable con el botón Registrar ingreso', async () => {
    renderizar({ comunidadId: 2, esResponsable: true })

    expect(await screen.findByText('Aún no hay abonos ni compost registrados en esta bodega.')).toBeInTheDocument()
    expect(screen.queryByRole('table')).not.toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Registrar ingreso' })).toBeInTheDocument()
  })

  it('muestra al Técnico MSP solo el mensaje de bodega vacía', async () => {
    renderizar({ comunidadId: 2, esResponsable: false })

    expect(await screen.findByText('Aún no hay abonos ni compost registrados en esta bodega.')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Registrar ingreso' })).not.toBeInTheDocument()
  })

  it('muestra el error con Reintentar y vuelve a cargar al pulsarlo', async () => {
    server.use(abonosConErrorHandler)
    renderizar({ comunidadId: 1, esResponsable: true })

    expect(
      await screen.findByText('No se pudo cargar el inventario de abonos. Intenta de nuevo.'),
    ).toBeInTheDocument()
    expect(screen.queryByRole('table')).not.toBeInTheDocument()

    server.resetHandlers()
    await userEvent.click(screen.getByRole('button', { name: 'Reintentar' }))

    expect(await screen.findByRole('table')).toBeInTheDocument()
    expect(nombresEnTabla()).toEqual(TODOS_LOS_NOMBRES)
  })

  it('lleva al Responsable al formulario de ingreso con Registrar ingreso', async () => {
    renderizar({ comunidadId: 1, esResponsable: true })
    await screen.findByRole('table')

    await userEvent.click(screen.getByRole('button', { name: 'Registrar ingreso' }))

    expect(screen.getByText('Formulario de ingreso de abono')).toBeInTheDocument()
  })

  it('lleva al Responsable al formulario de reducción con Reducir cantidad', async () => {
    renderizar({ comunidadId: 1, esResponsable: true })
    await screen.findByRole('table')

    await userEvent.click(screen.getByRole('button', { name: 'Reducir cantidad' }))

    expect(screen.getByText('Formulario de reducción de abono')).toBeInTheDocument()
  })

  it('no muestra botones al Técnico MSP', async () => {
    renderizar({ comunidadId: 1, esResponsable: false })

    expect(await screen.findByRole('table')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Registrar ingreso' })).not.toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Reducir cantidad' })).not.toBeInTheDocument()
  })

  it('reinicia el filtro y la búsqueda y recarga al cambiar de comunidad', async () => {
    const { rerender } = renderizar({ comunidadId: 1, esResponsable: false })
    await screen.findByRole('table')

    await userEvent.click(screen.getByRole('radio', { name: 'Compost' }))
    await userEvent.type(buscador(), 'hum')
    expect(nombresEnTabla()).toEqual(['Compost húmedo'])

    rerender(arbol({ comunidadId: 4, esResponsable: false }))

    expect(await screen.findByRole('radio', { name: 'Todos' })).toBeChecked()
    expect(buscador()).toHaveValue('')
    expect(nombresEnTabla()).toEqual(TODOS_LOS_NOMBRES)

    rerender(arbol({ comunidadId: 2, esResponsable: false }))

    expect(await screen.findByText('Aún no hay abonos ni compost registrados en esta bodega.')).toBeInTheDocument()
  })
})
