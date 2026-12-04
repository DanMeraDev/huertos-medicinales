import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { FiltrosInventario, type FiltrosInventarioProps } from './FiltrosInventario'

const OPCIONES = [
  { valor: 'TODAS', etiqueta: 'Todas' },
  { valor: 'HERRAMIENTA', etiqueta: 'Herramientas' },
  { valor: 'IMPLEMENTO', etiqueta: 'Implementos' },
]

function renderizar(props: Partial<FiltrosInventarioProps> = {}) {
  const manejadores = {
    onCambiarCategoria: vi.fn(),
    onCambiarTexto: vi.fn(),
    onLimpiar: vi.fn(),
  }
  render(
    <FiltrosInventario
      opcionesCategoria={OPCIONES}
      categoria="TODAS"
      texto=""
      mostrando={5}
      total={5}
      etiquetaBusqueda="Buscar por nombre de herramienta"
      {...manejadores}
      {...props}
    />,
  )
  return manejadores
}

describe('FiltrosInventario', () => {
  it('muestra las opciones de categoría como grupo con la opción activa marcada', () => {
    renderizar({ categoria: 'HERRAMIENTA' })

    const grupo = screen.getByRole('radiogroup', { name: 'Categoría' })
    expect(within(grupo).getAllByRole('radio')).toHaveLength(3)
    expect(within(grupo).getByRole('radio', { name: 'Todas' })).not.toBeChecked()
    expect(within(grupo).getByRole('radio', { name: 'Herramientas' })).toBeChecked()
    expect(within(grupo).getByRole('radio', { name: 'Implementos' })).not.toBeChecked()
  })

  it('avisa el cambio de categoría', async () => {
    const { onCambiarCategoria } = renderizar()

    await userEvent.click(screen.getByRole('radio', { name: 'Implementos' }))

    expect(onCambiarCategoria).toHaveBeenCalledWith('IMPLEMENTO')
  })

  it('muestra la barra de búsqueda con su etiqueta accesible y máximo 100 caracteres', async () => {
    const { onCambiarTexto } = renderizar()

    const buscador = screen.getByRole('textbox', { name: 'Buscar por nombre de herramienta' })
    expect(buscador).toHaveAttribute('maxLength', '100')
    expect(screen.getByText('Buscar por nombre')).toBeInTheDocument()

    await userEvent.type(buscador, 'p')

    expect(onCambiarTexto).toHaveBeenCalledWith('p')
  })

  it('limpia el texto de búsqueda con su botón', async () => {
    const { onCambiarTexto } = renderizar({ texto: 'pala' })

    await userEvent.click(screen.getByRole('button', { name: 'Limpiar búsqueda' }))

    expect(onCambiarTexto).toHaveBeenCalledWith('')
  })

  it('no muestra el botón para limpiar la búsqueda si no hay texto', () => {
    renderizar()

    expect(screen.queryByRole('button', { name: 'Limpiar búsqueda' })).not.toBeInTheDocument()
  })

  it('anuncia el contador de resultados', () => {
    renderizar({ mostrando: 2, total: 5 })

    const contador = screen.getByText('Mostrando 2 de 5')
    expect(contador).toHaveAttribute('aria-live', 'polite')
  })

  it('avisa al pulsar Limpiar filtros', async () => {
    const { onLimpiar } = renderizar({ categoria: 'IMPLEMENTO', texto: 'pala' })

    await userEvent.click(screen.getByRole('button', { name: 'Limpiar filtros' }))

    expect(onLimpiar).toHaveBeenCalled()
  })
})
