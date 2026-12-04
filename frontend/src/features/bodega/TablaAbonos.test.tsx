import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it } from 'vitest'
import { DESCRIPCION_LARGA_ABONO, mockInventarioAbonos } from './bodegaMockHandlers'
import { TablaAbonos } from './TablaAbonos'
import type { AbonoResponse } from './types'

function fila(nombre: string) {
  return screen.getByRole('row', { name: new RegExp(nombre) })
}

describe('TablaAbonos', () => {
  it('muestra las columnas Nombre, Categoría, Cantidad actual y Última actualización', () => {
    render(<TablaAbonos abonos={mockInventarioAbonos} />)

    expect(screen.getAllByRole('columnheader').map((celda) => celda.textContent)).toEqual([
      'Nombre',
      'Categoría',
      'Cantidad actual',
      'Última actualización',
    ])
  })

  it('muestra la cantidad con su unidad, la categoría y la fecha en dd/mm/aaaa', () => {
    render(<TablaAbonos abonos={mockInventarioAbonos} />)

    const humus = fila('Humus de lombriz')
    expect(within(humus).getByText('Abono orgánico')).toBeInTheDocument()
    expect(within(humus).getByText('35.5 kg')).toBeInTheDocument()
    expect(within(humus).getByText('03/12/2026')).toBeInTheDocument()
    expect(within(humus).queryByText('Sin stock')).not.toBeInTheDocument()

    const biol = fila('Biol de alfalfa')
    expect(within(biol).getByText('20 L')).toBeInTheDocument()
    expect(within(biol).getByText('02/12/2026')).toBeInTheDocument()

    const compost = fila('Compost de cocina')
    expect(within(compost).getByText('Compost')).toBeInTheDocument()
    expect(within(compost).getByText('12.75 kg')).toBeInTheDocument()
  })

  it('muestra "Sin stock" junto a la cantidad de los registros en 0', () => {
    render(<TablaAbonos abonos={mockInventarioAbonos} />)

    const bokashi = fila('Bokashi')
    expect(within(bokashi).getByText('0 kg')).toBeInTheDocument()
    expect(within(bokashi).getByText('Sin stock')).toBeInTheDocument()
  })

  it('muestra la descripción corta bajo el nombre sin el botón Ver más', () => {
    render(<TablaAbonos abonos={mockInventarioAbonos} />)

    const humus = fila('Humus de lombriz')
    expect(within(humus).getByText('Humus sólido tamizado')).toBeInTheDocument()
    expect(within(humus).queryByRole('button', { name: 'Ver más' })).not.toBeInTheDocument()
  })

  it('corta la descripción larga con "…" y el botón Ver más la muestra completa', async () => {
    render(<TablaAbonos abonos={mockInventarioAbonos} />)

    const compost = fila('Compost de cocina')
    const descripcion = within(compost).getByTitle(DESCRIPCION_LARGA_ABONO)
    expect(descripcion.tagName).not.toBe('BUTTON')
    expect(descripcion.textContent?.endsWith('…')).toBe(true)
    expect(descripcion).not.toHaveTextContent(DESCRIPCION_LARGA_ABONO)

    const verMas = within(compost).getByRole('button', { name: 'Ver más' })
    expect(verMas).toHaveAttribute('aria-expanded', 'false')
    expect(descripcion.id).not.toBe('')
    expect(verMas).toHaveAttribute('aria-controls', descripcion.id)

    await userEvent.click(verMas)

    const verMenos = within(compost).getByRole('button', { name: 'Ver menos' })
    expect(verMenos).toHaveAttribute('aria-expanded', 'true')
    expect(verMenos).toHaveAttribute('aria-controls', descripcion.id)
    expect(descripcion).toHaveTextContent(DESCRIPCION_LARGA_ABONO)
  })

  it('muestra como texto una descripción con HTML sin interpretarla', () => {
    const abonoConHtml: AbonoResponse = {
      ...mockInventarioAbonos[0],
      descripcion: '<script>alert(1)</script>',
    }
    const { container } = render(<TablaAbonos abonos={[abonoConHtml]} />)

    expect(screen.getByText('<script>alert(1)</script>')).toBeInTheDocument()
    expect(container.querySelector('script')).toBeNull()
  })
})
