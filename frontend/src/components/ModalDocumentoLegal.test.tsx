import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { useState } from 'react'
import { ModalDocumentoLegal, type TipoDocumentoLegal } from './ModalDocumentoLegal'

function VisorDePrueba({ tipo = 'TERMINOS' }: { tipo?: TipoDocumentoLegal }) {
  const [abierto, setAbierto] = useState(false)
  return (
    <>
      <button type="button" onClick={() => setAbierto(true)}>
        Leer documento
      </button>
      <ModalDocumentoLegal abierto={abierto} tipoDocumento={tipo} alCerrar={() => setAbierto(false)} />
    </>
  )
}

describe('ModalDocumentoLegal', () => {
  afterEach(() => {
    vi.restoreAllMocks()
  })

  it('no muestra ningún diálogo cuando está cerrada', () => {
    render(<ModalDocumentoLegal abierto={false} tipoDocumento="TERMINOS" alCerrar={vi.fn()} />)

    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
  })

  it('muestra título, versión, vigencia y contenido completo del documento', async () => {
    render(<VisorDePrueba tipo="LOPDP" />)

    await userEvent.click(screen.getByRole('button', { name: 'Leer documento' }))

    const dialogo = screen.getByRole('dialog', { name: 'Protección de Datos Personales (LOPDP)' })
    expect(dialogo).toBeInTheDocument()
    expect(within(dialogo).getByText(/Versión 1\.0 · Vigente desde/i)).toBeInTheDocument()
    expect(
      within(dialogo).getByText(/Ley Orgánica de Protección de Datos Personales/i),
    ).toBeInTheDocument()
    expect(within(dialogo).getByRole('button', { name: 'Cerrar' })).toBeInTheDocument()
  })

  it('se cierra al pulsar Cerrar y devuelve el foco al elemento que la abrió', async () => {
    render(<VisorDePrueba tipo="TERMINOS" />)
    const disparador = screen.getByRole('button', { name: 'Leer documento' })

    await userEvent.click(disparador)
    expect(screen.getByRole('dialog')).toBeInTheDocument()

    await userEvent.click(screen.getByRole('button', { name: 'Cerrar' }))

    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
    expect(disparador).toHaveFocus()
  })

  it('se cierra al presionar Escape y devuelve el foco al elemento que la abrió', async () => {
    render(<VisorDePrueba tipo="REGLAS_FORO" />)
    const disparador = screen.getByRole('button', { name: 'Leer documento' })

    await userEvent.click(disparador)
    expect(screen.getByRole('dialog')).toBeInTheDocument()

    await userEvent.keyboard('{Escape}')

    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
    expect(disparador).toHaveFocus()
  })

  it('mantiene el foco dentro de la modal al tabular', async () => {
    render(<VisorDePrueba tipo="TERMINOS" />)

    await userEvent.click(screen.getByRole('button', { name: 'Leer documento' }))
    const dialogo = screen.getByRole('dialog')

    await userEvent.tab()
    expect(dialogo).toContainElement(document.activeElement as HTMLElement)
  })

  it('se muestra como BottomSheet en viewport móvil desde 360px', async () => {
    vi.stubGlobal(
      'matchMedia',
      vi.fn().mockImplementation((consulta: string) => ({
        matches: consulta.includes('max-width: 767px'),
        media: consulta,
        onchange: null,
        addListener: vi.fn(),
        removeListener: vi.fn(),
        addEventListener: vi.fn(),
        removeEventListener: vi.fn(),
        dispatchEvent: vi.fn(),
      })),
    )

    render(<VisorDePrueba tipo="TERMINOS" />)

    await userEvent.click(screen.getByRole('button', { name: 'Leer documento' }))

    const dialogo = screen.getByRole('dialog', { name: 'Términos y Condiciones de uso' })
    expect(dialogo).toHaveClass('bottom-sheet')
  })
})
