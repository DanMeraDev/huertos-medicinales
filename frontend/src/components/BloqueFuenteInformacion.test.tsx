import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { BloqueFuenteInformacion } from './BloqueFuenteInformacion'

const AVISO_MEDICO =
  'Esta información es educativa y no reemplaza la consulta médica. Ante síntomas graves, acuda al establecimiento de salud del MSP más cercano.'

function renderConRouter(ui: React.ReactElement) {
  return render(<MemoryRouter>{ui}</MemoryRouter>)
}

describe('BloqueFuenteInformacion', () => {
  it('muestra el título, la fuente APA, el aviso médico y el enlace a referencias', () => {
    renderConRouter(
      <BloqueFuenteInformacion fuenteInformacion="Ministerio de Salud Pública del Ecuador. (2017). Implementación de huertos medicinales en los establecimientos de salud del primer nivel de atención. Lineamientos. Quito: MSP." />,
    )

    expect(screen.getByRole('heading', { level: 4, name: 'Fuente de información' })).toBeInTheDocument()
    expect(
      screen.getByText('Ministerio de Salud Pública del Ecuador. (2017). Implementación de huertos medicinales en los establecimientos de salud del primer nivel de atención. Lineamientos. Quito: MSP.'),
    ).toBeInTheDocument()
    expect(screen.getByText(AVISO_MEDICO)).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Ver todas las referencias' })).toHaveAttribute('href', '/referencias')
  })

  it('oculta el aviso médico cuando mostrarAvisoMedico es false', () => {
    renderConRouter(
      <BloqueFuenteInformacion
        fuenteInformacion="Meeus, J. (1998). Astronomical Algorithms. Willmann-Bell."
        mostrarAvisoMedico={false}
      />,
    )

    expect(screen.getByText('Meeus, J. (1998). Astronomical Algorithms. Willmann-Bell.')).toBeInTheDocument()
    expect(screen.queryByText(AVISO_MEDICO)).not.toBeInTheDocument()
  })

  it('oculta el enlace cuando enlaceVerTodas es false', () => {
    renderConRouter(
      <BloqueFuenteInformacion
        fuenteInformacion="Ministerio de Salud Pública del Ecuador. (2017)."
        enlaceVerTodas={false}
      />,
    )

    expect(screen.queryByRole('link', { name: 'Ver todas las referencias' })).not.toBeInTheDocument()
  })

  it('muestra el texto de respaldo y el aviso médico cuando la fuente es nula o vacía', () => {
    renderConRouter(<BloqueFuenteInformacion fuenteInformacion={null} />)

    expect(screen.getByText('Fuente en revisión por el MSP')).toBeInTheDocument()
    expect(screen.getByText(AVISO_MEDICO)).toBeInTheDocument()
  })

  it('muestra el texto de respaldo cuando la fuente solo tiene espacios', () => {
    renderConRouter(<BloqueFuenteInformacion fuenteInformacion="   " />)

    expect(screen.getByText('Fuente en revisión por el MSP')).toBeInTheDocument()
  })

  it('muestra contenido con etiquetas HTML como texto plano sin ejecutarlo', () => {
    const fuenteConScript = '<script>alert(1)</script>'
    const { container } = renderConRouter(<BloqueFuenteInformacion fuenteInformacion={fuenteConScript} />)

    expect(screen.getByText(fuenteConScript)).toBeInTheDocument()
    expect(container.querySelector('script')).toBeNull()
  })
})