import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { useState } from 'react'
import { describe, expect, it, vi } from 'vitest'
import { PestanasBodega, type IdPestana } from './PestanasBodega'

const PESTANAS = [
  { id: 'material' as const, etiqueta: 'Material vegetal', contenido: <p>Contenido de material</p> },
  { id: 'herramientas' as const, etiqueta: 'Herramientas e implementos', contenido: <p>Contenido de herramientas</p> },
  { id: 'abonos' as const, etiqueta: 'Abonos y compost', contenido: <p>Contenido de abonos</p> },
]

function PestanasDePrueba({ alCambiar }: { alCambiar?: (id: IdPestana) => void }) {
  const [activa, setActiva] = useState<IdPestana>('material')
  return (
    <PestanasBodega
      pestanas={PESTANAS}
      activa={activa}
      onCambiar={(id) => {
        setActiva(id)
        alCambiar?.(id)
      }}
    />
  )
}

function pestana(nombre: string) {
  return screen.getByRole('tab', { name: nombre })
}

describe('PestanasBodega', () => {
  it('muestra las 3 pestañas y el panel de la activa', () => {
    render(<PestanasDePrueba />)

    expect(screen.getByRole('tablist')).toBeInTheDocument()
    expect(screen.getAllByRole('tab')).toHaveLength(3)
    expect(pestana('Material vegetal')).toHaveAttribute('aria-selected', 'true')
    expect(pestana('Herramientas e implementos')).toHaveAttribute('aria-selected', 'false')
    expect(pestana('Abonos y compost')).toHaveAttribute('aria-selected', 'false')

    const panel = screen.getByRole('tabpanel', { name: 'Material vegetal' })
    expect(panel).toHaveTextContent('Contenido de material')
    expect(pestana('Material vegetal')).toHaveAttribute('aria-controls', panel.id)
    expect(screen.queryByText('Contenido de herramientas')).not.toBeInTheDocument()
  })

  it('dibuja los 3 paneles y oculta los inactivos para que aria-controls apunte a elementos existentes', () => {
    render(<PestanasDePrueba />)

    for (const tab of screen.getAllByRole('tab')) {
      const panel = document.getElementById(tab.getAttribute('aria-controls') ?? '')
      expect(panel).toHaveAttribute('role', 'tabpanel')
      expect(panel).toHaveAttribute('aria-labelledby', tab.id)
    }
    expect(screen.getAllByRole('tabpanel', { hidden: true })).toHaveLength(3)
    expect(screen.getAllByRole('tabpanel')).toHaveLength(1)
  })

  it('cambia de pestaña con clic', async () => {
    const alCambiar = vi.fn()
    render(<PestanasDePrueba alCambiar={alCambiar} />)

    await userEvent.click(pestana('Herramientas e implementos'))

    expect(alCambiar).toHaveBeenCalledWith('herramientas')
    expect(pestana('Herramientas e implementos')).toHaveAttribute('aria-selected', 'true')
    expect(pestana('Material vegetal')).toHaveAttribute('aria-selected', 'false')
    expect(screen.getByRole('tabpanel', { name: 'Herramientas e implementos' })).toHaveTextContent(
      'Contenido de herramientas',
    )
  })

  it('cambia de pestaña con las flechas y mueve el foco', async () => {
    render(<PestanasDePrueba />)

    await userEvent.click(pestana('Material vegetal'))
    await userEvent.keyboard('{ArrowRight}')
    expect(pestana('Herramientas e implementos')).toHaveAttribute('aria-selected', 'true')
    expect(pestana('Herramientas e implementos')).toHaveFocus()

    await userEvent.keyboard('{ArrowRight}')
    await userEvent.keyboard('{ArrowRight}')
    expect(pestana('Material vegetal')).toHaveAttribute('aria-selected', 'true')
    expect(pestana('Material vegetal')).toHaveFocus()

    await userEvent.keyboard('{ArrowLeft}')
    expect(pestana('Abonos y compost')).toHaveAttribute('aria-selected', 'true')
    expect(pestana('Abonos y compost')).toHaveFocus()
  })

  it('va a la primera pestaña con Inicio y a la última con Fin', async () => {
    render(<PestanasDePrueba />)

    await userEvent.click(pestana('Material vegetal'))
    await userEvent.keyboard('{End}')
    expect(pestana('Abonos y compost')).toHaveAttribute('aria-selected', 'true')
    expect(pestana('Abonos y compost')).toHaveFocus()

    await userEvent.keyboard('{Home}')
    expect(pestana('Material vegetal')).toHaveAttribute('aria-selected', 'true')
    expect(pestana('Material vegetal')).toHaveFocus()
  })

  it('solo deja la pestaña activa en el orden de tabulación', () => {
    render(<PestanasDePrueba />)

    expect(pestana('Material vegetal')).toHaveAttribute('tabindex', '0')
    expect(pestana('Herramientas e implementos')).toHaveAttribute('tabindex', '-1')
    expect(pestana('Abonos y compost')).toHaveAttribute('tabindex', '-1')
  })
})
