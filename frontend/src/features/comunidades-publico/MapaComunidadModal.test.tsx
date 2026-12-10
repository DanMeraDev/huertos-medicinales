import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { vi } from 'vitest'
import type { DirectorioComunidadResponse } from './comunidadesPublicoApi'
import { MapaComunidadModal } from './MapaComunidadModal'

const comunidadBase: DirectorioComunidadResponse = {
  id: 3,
  nombre: 'Huerto Comunitario Allpa Viva',
  nombreResponsable: 'Segundo Tránsito Amaguaña',
  telefonoContacto: '0991234567',
  correoContacto: 'comunidad.allpa@huertos.gob.ec',
  totalMiembros: 14,
  provincia: 'Pichincha',
  parroquia: 'Calderón',
  direccion: 'Calle de las Rosas y Pasaje Los Pinos, lote 14',
  latitud: -0.0987123,
  longitud: -78.4321456,
  altitudMsnm: 2650,
  tipoHuerto: 'INTEGRAL',
  disenoPrincipal: 'VERTICAL',
  tipoCerca: 'CERCA_VIVA',
  totalMediosGaleria: 2,
}

describe('MapaComunidadModal', () => {
  it('no renderiza nada cuando no hay comunidad seleccionada', () => {
    const { container } = render(<MapaComunidadModal comunidad={null} alCerrar={vi.fn()} />)

    expect(container).toBeEmptyDOMElement()
  })

  it('renderiza MapaUbicacion con Leaflet sin iframe y con atribución de OpenStreetMap', () => {
    const { container } = render(<MapaComunidadModal comunidad={comunidadBase} alCerrar={vi.fn()} />)

    const mapa = screen.getByRole('application', { name: 'Mapa de Huerto Comunitario Allpa Viva' })
    expect(mapa).toBeInTheDocument()
    expect(mapa).toHaveClass('mapa-ubicacion-solo-lectura')
    expect(mapa.querySelector('.mapa-ubicacion-marcador')).toBeInTheDocument()
    expect(container.querySelector('iframe')).not.toBeInTheDocument()
    expect(screen.getByText(/© OpenStreetMap/i)).toBeInTheDocument()
  })

  it('muestra el mensaje de respaldo cuando la comunidad no tiene coordenadas', () => {
    const sinCoordenadas: DirectorioComunidadResponse = {
      ...comunidadBase,
      latitud: null,
      longitud: null,
      altitudMsnm: null,
    }
    const { container } = render(<MapaComunidadModal comunidad={sinCoordenadas} alCerrar={vi.fn()} />)

    expect(screen.getByText('Ubicación en mapa en proceso de georreferenciación')).toBeInTheDocument()
    expect(screen.getByText('No registrada')).toBeInTheDocument()
    expect(screen.queryByRole('application')).not.toBeInTheDocument()
    expect(container.querySelector('iframe')).not.toBeInTheDocument()
  })

  it('muestra el mensaje de respaldo cuando las coordenadas están fuera de los límites del Ecuador', () => {
    const fueraDeLimites: DirectorioComunidadResponse = {
      ...comunidadBase,
      latitud: 0,
      longitud: 0,
    }
    const { container } = render(<MapaComunidadModal comunidad={fueraDeLimites} alCerrar={vi.fn()} />)

    expect(screen.getByText('Ubicación en mapa en proceso de georreferenciación')).toBeInTheDocument()
    expect(screen.queryByRole('application')).not.toBeInTheDocument()
    expect(container.querySelector('iframe')).not.toBeInTheDocument()
  })

  it('invoca alCerrar al pulsar el botón Cerrar', async () => {
    const user = userEvent.setup()
    const alCerrar = vi.fn()
    render(<MapaComunidadModal comunidad={comunidadBase} alCerrar={alCerrar} />)

    await user.click(screen.getByRole('button', { name: 'Cerrar' }))

    expect(alCerrar).toHaveBeenCalledTimes(1)
  })
})
