import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { vi } from 'vitest'
import type { DirectorioComunidadResponse } from './comunidadesPublicoApi'
import { MapaComunidadesEcuador } from './MapaComunidadesEcuador'

const comunidadesDemo: DirectorioComunidadResponse[] = [
  {
    id: 1,
    nombre: 'Huerto Allpa Viva',
    nombreResponsable: 'Tránsito Amaguaña',
    telefonoContacto: '0991234567',
    correoContacto: 'allpa@huertos.gob.ec',
    totalMiembros: 14,
    provincia: 'Pichincha',
    parroquia: 'Calderón',
    direccion: 'Calle 1',
    latitud: -0.0987,
    longitud: -78.4321,
    altitudMsnm: 2650,
    tipoHuerto: 'BASICO',
    disenoPrincipal: 'EN_TIERRA',
    tipoCerca: 'CERCA_VIVA',
    totalMediosGaleria: 1,
  },
  {
    id: 2,
    nombre: 'Huerto Sumaq Sisa',
    nombreResponsable: 'Dolores Cacuango',
    telefonoContacto: '0997654321',
    correoContacto: 'sumaq@huertos.gob.ec',
    totalMiembros: 9,
    provincia: 'Imbabura',
    parroquia: 'Otavalo',
    direccion: 'Calle 2',
    latitud: 0.2345,
    longitud: -78.2612,
    altitudMsnm: 2550,
    tipoHuerto: 'INTEGRAL',
    disenoPrincipal: 'VERTICAL',
    tipoCerca: null,
    totalMediosGaleria: 0,
  },
  {
    id: 3,
    nombre: 'Huerto Sin Coordenadas',
    nombreResponsable: 'Matilde Hidalgo',
    telefonoContacto: '0981112233',
    correoContacto: 'sin@huertos.gob.ec',
    totalMiembros: 5,
    provincia: 'Loja',
    parroquia: 'Vilcabamba',
    direccion: 'Calle 3',
    latitud: 0,
    longitud: 0,
    altitudMsnm: 1500,
    tipoHuerto: 'INTEGRAL',
    disenoPrincipal: 'EN_PISO',
    tipoCerca: null,
    totalMediosGaleria: 0,
  },
]

describe('MapaComunidadesEcuador', () => {
  it('renderiza el mapa sin iframe, atribución OSM, filtros y contador de huertos', () => {
    const { container } = render(
      <MapaComunidadesEcuador
        comunidades={comunidadesDemo}
        comunidadesFiltradas={comunidadesDemo}
        provincia="TODAS"
        tipoHuerto="TODOS"
        alCambiarProvincia={vi.fn()}
        alCambiarTipoHuerto={vi.fn()}
        alLimpiarFiltros={vi.fn()}
        alSeleccionarComunidad={vi.fn()}
      />,
    )

    expect(
      screen.getByRole('application', { name: 'Mapa interactivo de huertos comunitarios del Ecuador' }),
    ).toBeInTheDocument()
    expect(container.querySelector('iframe')).not.toBeInTheDocument()
    expect(screen.getByText(/© OpenStreetMap/i)).toBeInTheDocument()
    expect(screen.getByText('Mostrando 3 de 3 huertos')).toBeInTheDocument()
    expect(screen.getByLabelText('Provincia')).toBeInTheDocument()
    expect(screen.getByLabelText('Tipo de huerto')).toBeInTheDocument()
    expect(container.querySelectorAll('.mapa-ecuador-bombita')).toHaveLength(2)
  })

  it('invoca alSeleccionarComunidad al activar con teclado una bombita del mapa', async () => {
    const user = userEvent.setup()
    const alSeleccionar = vi.fn()
    render(
      <MapaComunidadesEcuador
        comunidades={comunidadesDemo}
        comunidadesFiltradas={comunidadesDemo}
        provincia="TODAS"
        tipoHuerto="TODOS"
        alCambiarProvincia={vi.fn()}
        alCambiarTipoHuerto={vi.fn()}
        alLimpiarFiltros={vi.fn()}
        alSeleccionarComunidad={alSeleccionar}
      />,
    )

    const bombita = screen.getByRole('button', { name: 'Huerto Allpa Viva' })
    bombita.focus()
    await user.keyboard('{Enter}')

    expect(alSeleccionar).toHaveBeenCalledWith(comunidadesDemo[0])
  })

  it('muestra aviso y botón Limpiar filtros cuando no hay coincidencias', async () => {
    const user = userEvent.setup()
    const alLimpiar = vi.fn()
    render(
      <MapaComunidadesEcuador
        comunidades={comunidadesDemo}
        comunidadesFiltradas={[]}
        provincia="Loja"
        tipoHuerto="BASICO"
        alCambiarProvincia={vi.fn()}
        alCambiarTipoHuerto={vi.fn()}
        alLimpiarFiltros={alLimpiar}
        alSeleccionarComunidad={vi.fn()}
      />,
    )

    expect(screen.getByText('Mostrando 0 de 3 huertos')).toBeInTheDocument()
    expect(screen.getByText('No se encontraron comunidades con los filtros seleccionados')).toBeInTheDocument()
    const botones = screen.getAllByRole('button', { name: 'Limpiar filtros' })
    await user.click(botones[0])
    expect(alLimpiar).toHaveBeenCalledTimes(1)
  })
})
