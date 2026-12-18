import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { PiePaginaLegal } from './PiePaginaLegal'

describe('PiePaginaLegal', () => {
  it('muestra el texto institucional y los 3 enlaces legales', () => {
    render(
      <MemoryRouter>
        <PiePaginaLegal />
      </MemoryRouter>,
    )

    const pie = screen.getByRole('contentinfo')
    expect(pie).toHaveTextContent('© Hampi Muyu — Noctua Solutions · EPN')
    expect(within(pie).getByRole('link', { name: 'Referencias' })).toHaveAttribute('href', '/referencias')
    expect(within(pie).getByRole('button', { name: 'Términos y Condiciones' })).toBeInTheDocument()
    expect(
      within(pie).getByRole('button', { name: 'Protección de Datos (LOPDP)' }),
    ).toBeInTheDocument()
    expect(within(pie).getByRole('button', { name: 'Reglas del Foro' })).toBeInTheDocument()
  })

  it('abre la modal con el documento correcto al pulsar cada enlace legal', async () => {
    render(
      <MemoryRouter>
        <PiePaginaLegal />
      </MemoryRouter>,
    )

    await userEvent.click(screen.getByRole('button', { name: 'Términos y Condiciones' }))
    expect(
      screen.getByRole('dialog', { name: 'Términos y Condiciones de uso' }),
    ).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Cerrar' }))

    await userEvent.click(screen.getByRole('button', { name: 'Protección de Datos (LOPDP)' }))
    expect(
      screen.getByRole('dialog', { name: 'Protección de Datos Personales (LOPDP)' }),
    ).toBeInTheDocument()
    await userEvent.keyboard('{Escape}')

    await userEvent.click(screen.getByRole('button', { name: 'Reglas del Foro' }))
    expect(
      screen.getByRole('dialog', { name: 'Reglas de participación del Foro Comunitario' }),
    ).toBeInTheDocument()
  })
})
