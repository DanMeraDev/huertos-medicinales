import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { SeccionChecklistPasos } from './SeccionChecklistPasos'
import {
  obtenerPasosChecklistSaber,
  type PasoChecklistDto,
} from './actividadesAncestralesApi'

vi.mock('./actividadesAncestralesApi', () => ({
  obtenerPasosChecklistSaber: vi.fn(),
}))

const mockObtenerPasos = vi.mocked(obtenerPasosChecklistSaber)

const pasosSaberTres: PasoChecklistDto[] = [
  { id: 101, saberAncestralId: 3, orden: 1, descripcion: 'Retira la maleza con machete.' },
  { id: 102, saberAncestralId: 3, orden: 2, descripcion: 'Deja reposar la tierra 15 días.' },
]

const pasosSaberCinco: PasoChecklistDto[] = [
  { id: 201, saberAncestralId: 5, orden: 1, descripcion: 'Coloca un letrero en cada espacio.' },
]

describe('SeccionChecklistPasos', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('lista los pasos del saber en orden con las casillas desmarcadas', async () => {
    mockObtenerPasos.mockResolvedValue(pasosSaberTres)
    const alCambiar = vi.fn()

    render(<SeccionChecklistPasos saberId={3} alCambiar={alCambiar} />)

    expect(await screen.findByText('Retira la maleza con machete.')).toBeInTheDocument()
    expect(screen.getByText('Deja reposar la tierra 15 días.')).toBeInTheDocument()

    const casillas = screen.getAllByRole('checkbox')
    expect(casillas).toHaveLength(2)
    expect(casillas[0]).not.toBeChecked()
    expect(casillas[1]).not.toBeChecked()
    expect(alCambiar).toHaveBeenLastCalledWith([
      { pasoId: 101, realizado: false, observacion: null },
      { pasoId: 102, realizado: false, observacion: null },
    ])
  })

  it('oculta y vuelve a mostrar el campo de observación al alternar la casilla', async () => {
    const user = userEvent.setup()
    mockObtenerPasos.mockResolvedValue(pasosSaberTres)
    const alCambiar = vi.fn()

    render(<SeccionChecklistPasos saberId={3} alCambiar={alCambiar} />)

    await screen.findByText('Retira la maleza con machete.')
    expect(screen.getAllByLabelText('¿Por qué no se realizó?')).toHaveLength(2)

    await user.click(screen.getAllByRole('checkbox')[0])
    expect(screen.getAllByLabelText('¿Por qué no se realizó?')).toHaveLength(1)

    await user.click(screen.getAllByRole('checkbox')[0])
    expect(screen.getAllByLabelText('¿Por qué no se realizó?')).toHaveLength(2)
  })

  it('guarda la observación del paso desmarcado con un máximo de 300 caracteres', async () => {
    const user = userEvent.setup()
    mockObtenerPasos.mockResolvedValue(pasosSaberTres)
    const alCambiar = vi.fn()

    render(<SeccionChecklistPasos saberId={3} alCambiar={alCambiar} />)

    await screen.findByText('Retira la maleza con machete.')
    const campos = screen.getAllByLabelText('¿Por qué no se realizó?')
    expect(campos[0]).toHaveAttribute('maxlength', '300')

    await user.type(campos[0], 'No había agua en la comunidad')

    expect(alCambiar).toHaveBeenLastCalledWith([
      { pasoId: 101, realizado: false, observacion: 'No había agua en la comunidad' },
      { pasoId: 102, realizado: false, observacion: null },
    ])
  })

  it('reinicia el checklist al cambiar de saber', async () => {
    mockObtenerPasos.mockImplementation((saberId) =>
      Promise.resolve(saberId === 3 ? pasosSaberTres : pasosSaberCinco),
    )
    const alCambiar = vi.fn()
    const { rerender } = render(<SeccionChecklistPasos saberId={3} alCambiar={alCambiar} />)

    await screen.findByText('Retira la maleza con machete.')
    await userEvent.setup().click(screen.getAllByRole('checkbox')[0])
    expect(alCambiar).toHaveBeenLastCalledWith([
      { pasoId: 101, realizado: true, observacion: null },
      { pasoId: 102, realizado: false, observacion: null },
    ])

    rerender(<SeccionChecklistPasos saberId={5} alCambiar={alCambiar} />)

    expect(await screen.findByText('Coloca un letrero en cada espacio.')).toBeInTheDocument()
    expect(screen.queryByText('Retira la maleza con machete.')).not.toBeInTheDocument()
    expect(screen.getAllByRole('checkbox')).toHaveLength(1)
    expect(screen.getAllByRole('checkbox')[0]).not.toBeChecked()
    expect(alCambiar).toHaveBeenLastCalledWith([{ pasoId: 201, realizado: false, observacion: null }])
  })

  it('muestra la fuente del MSP debajo de los pasos', async () => {
    mockObtenerPasos.mockResolvedValue(pasosSaberTres)

    render(<SeccionChecklistPasos saberId={3} alCambiar={vi.fn()} />)

    await screen.findByText('Retira la maleza con machete.')
    expect(screen.getByText(/fuente: msp \(2017\)/i)).toBeInTheDocument()
  })

  it('asocia cada casilla con el texto del paso para lectores de pantalla', async () => {
    mockObtenerPasos.mockResolvedValue(pasosSaberTres)

    render(<SeccionChecklistPasos saberId={3} alCambiar={vi.fn()} />)

    await screen.findByText('Retira la maleza con machete.')
    const casillas = screen.getAllByRole('checkbox')
    expect(casillas[0]).toHaveAccessibleDescription('Retira la maleza con machete.')
    expect(casillas[1]).toHaveAccessibleDescription('Deja reposar la tierra 15 días.')
  })

  it('no renderiza nada cuando el saber aún no tiene pasos', async () => {
    mockObtenerPasos.mockResolvedValue([])

    render(<SeccionChecklistPasos saberId={9} alCambiar={vi.fn()} />)

    await vi.waitFor(() => expect(mockObtenerPasos).toHaveBeenCalledWith(9))
    expect(screen.queryByRole('checkbox')).not.toBeInTheDocument()
    expect(screen.queryByRole('heading', { name: 'Pasos recomendados por el MSP' })).not.toBeInTheDocument()
  })
})
