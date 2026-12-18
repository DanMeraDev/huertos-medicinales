import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router'
import { describe, expect, it, vi } from 'vitest'
import { ConfiguracionHuertoPage } from './ConfiguracionHuertoPage'

vi.mock('../features/huerto-configuracion/ConfiguracionHuertoView', () => ({
  ConfiguracionHuertoView: () => <div>Vista configuración huerto</div>,
}))

describe('ConfiguracionHuertoPage', () => {
  it('muestra la pestaña de configuración por defecto y permite cambiar a multimedia', async () => {
    const user = userEvent.setup()
    render(
      <MemoryRouter initialEntries={['/huerto/configuracion']}>
        <Routes>
          <Route path="/huerto/configuracion" element={<ConfiguracionHuertoPage />} />
        </Routes>
      </MemoryRouter>,
    )

    const tabConfig = screen.getByRole('tab', { name: 'Configuración del huerto' })
    const tabMulti = screen.getByRole('tab', { name: 'Multimedia del huerto' })
    expect(tabConfig).toHaveAttribute('aria-selected', 'true')
    expect(screen.getByText('Vista configuración huerto')).toBeInTheDocument()

    await user.click(tabMulti)
    expect(tabMulti).toHaveAttribute('aria-selected', 'true')
    expect(await screen.findByText('2 de 10 elementos multimedia')).toBeInTheDocument()
  })

  it('abre directamente la pestaña multimedia cuando llega con ?seccion=multimedia', async () => {
    render(
      <MemoryRouter initialEntries={['/huerto/configuracion?seccion=multimedia']}>
        <Routes>
          <Route path="/huerto/configuracion" element={<ConfiguracionHuertoPage />} />
        </Routes>
      </MemoryRouter>,
    )

    expect(screen.getByRole('tab', { name: 'Multimedia del huerto' })).toHaveAttribute(
      'aria-selected',
      'true',
    )
    expect(await screen.findByText('2 de 10 elementos multimedia')).toBeInTheDocument()
  })
})
