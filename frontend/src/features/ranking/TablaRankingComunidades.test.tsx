import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it } from 'vitest'
import { TablaRankingComunidades } from './TablaRankingComunidades'
import type { RankingComunidad } from './types'

const COMUNIDADES_PRUEBA: RankingComunidad[] = [
  {
    posicion: 1,
    comunidadId: 1,
    nombreComunidad: 'Huerto Comunitario Allpa Kawsay',
    tipoOrganizacion: 'BARRIO',
    provincia: 'Pichincha',
    parroquia: 'Calderón',
    puntosComunidad: 350,
    miembrosActivos: 10,
    puntajeNormalizado: 35,
    tipoHuerto: 'INTEGRAL',
    disenoPrincipal: 'VERTICAL',
  },
  {
    posicion: 2,
    comunidadId: 2,
    nombreComunidad: 'Chakra Ancestral Sumak Muyu',
    tipoOrganizacion: 'COMITE_LOCAL',
    provincia: 'Imbabura',
    parroquia: 'Otavalo',
    puntosComunidad: 40,
    miembrosActivos: 2,
    puntajeNormalizado: 20,
    tipoHuerto: 'BASICO',
    disenoPrincipal: 'EN_TIERRA',
  },
  {
    posicion: 3,
    comunidadId: 3,
    nombreComunidad: 'Huerto Medicinal Yaku Allpa',
    tipoOrganizacion: 'FAMILIA',
    provincia: 'Pichincha',
    parroquia: 'Cumbayá',
    puntosComunidad: 25,
    miembrosActivos: 2,
    puntajeNormalizado: 12.5,
    tipoHuerto: null,
    disenoPrincipal: null,
  },
]

describe('TablaRankingComunidades', () => {
  it('renderiza la tabla con los encabezados y los datos de las comunidades', () => {
    render(<TablaRankingComunidades comunidades={COMUNIDADES_PRUEBA} />)

    expect(screen.getByRole('columnheader', { name: 'Posición' })).toBeInTheDocument()
    expect(screen.getByRole('columnheader', { name: 'Nombre de la Comunidad' })).toBeInTheDocument()
    expect(screen.getByRole('columnheader', { name: 'Provincia / Parroquia' })).toBeInTheDocument()
    expect(screen.getByRole('columnheader', { name: 'Tipo de Organización' })).toBeInTheDocument()
    expect(screen.getByRole('columnheader', { name: 'Puntos Acumulados' })).toBeInTheDocument()
    expect(screen.getByRole('columnheader', { name: 'Voluntarios activos' })).toBeInTheDocument()
    expect(screen.getByRole('columnheader', { name: 'Puntaje normalizado' })).toBeInTheDocument()

    expect(screen.getByText('Huerto Comunitario Allpa Kawsay')).toBeInTheDocument()
    expect(screen.getByText('Chakra Ancestral Sumak Muyu')).toBeInTheDocument()
    expect(screen.getByText('Pichincha / Calderón')).toBeInTheDocument()
    expect(screen.getByText('Imbabura / Otavalo')).toBeInTheDocument()
    expect(screen.getByText('Barrio')).toBeInTheDocument()
    expect(screen.getByText('350')).toBeInTheDocument()
  })

  it('filtra dinámicamente por provincia seleccionada', async () => {
    const usuario = userEvent.setup()
    render(<TablaRankingComunidades comunidades={COMUNIDADES_PRUEBA} />)

    const selectorProvincia = screen.getByLabelText(/provincia/i)
    await usuario.selectOptions(selectorProvincia, 'Imbabura')

    expect(screen.getByText('Chakra Ancestral Sumak Muyu')).toBeInTheDocument()
    expect(screen.queryByText('Huerto Comunitario Allpa Kawsay')).not.toBeInTheDocument()
    expect(screen.queryByText('Huerto Medicinal Yaku Allpa')).not.toBeInTheDocument()
  })

  it('filtra dinámicamente por búsqueda de nombre de comunidad', async () => {
    const usuario = userEvent.setup()
    render(<TablaRankingComunidades comunidades={COMUNIDADES_PRUEBA} />)

    const campoBuscar = screen.getByLabelText(/buscar/i)
    await usuario.type(campoBuscar, 'Yaku')

    expect(screen.getByText('Huerto Medicinal Yaku Allpa')).toBeInTheDocument()
    expect(screen.queryByText('Huerto Comunitario Allpa Kawsay')).not.toBeInTheDocument()
    expect(screen.queryByText('Chakra Ancestral Sumak Muyu')).not.toBeInTheDocument()
  })

  it('muestra mensaje motivacional cuando ninguna comunidad tiene puntos acumulados', () => {
    const comunidadesSinPuntos: RankingComunidad[] = [
      {
        posicion: 1,
        comunidadId: 10,
        nombreComunidad: 'Huerto Nuevo Amanecer',
        tipoOrganizacion: 'BARRIO',
        provincia: 'Guayas',
        parroquia: 'Tarqui',
        puntosComunidad: 0,
        miembrosActivos: 0,
        puntajeNormalizado: 0,
        tipoHuerto: null,
        disenoPrincipal: null,
      },
      {
        posicion: 2,
        comunidadId: 11,
        nombreComunidad: 'Chakra Verde',
        tipoOrganizacion: 'FAMILIA',
        provincia: 'Azuay',
        parroquia: 'Ricaurte',
        puntosComunidad: 0,
        miembrosActivos: 0,
        puntajeNormalizado: 0,
        tipoHuerto: null,
        disenoPrincipal: null,
      },
    ]

    render(<TablaRankingComunidades comunidades={comunidadesSinPuntos} />)

    expect(
      screen.getByText('¡Sé parte de la primera comunidad en sumar puntos ancestrales!'),
    ).toBeInTheDocument()
    expect(screen.getByText('Huerto Nuevo Amanecer')).toBeInTheDocument()
  })

  it('muestra los voluntarios activos y el puntaje normalizado con dos decimales', () => {
    render(<TablaRankingComunidades comunidades={COMUNIDADES_PRUEBA} />)

    const celdas = within(screen.getByRole('row', { name: /Yaku Allpa/ }))
      .getAllByRole('cell')
      .map((celda) => celda.textContent)

    expect(celdas).toHaveLength(7)
    expect(celdas.slice(4)).toEqual(['2', '25', '12.50'])
  })

  it('muestra 0 voluntarios y 0.00 cuando la comunidad no tiene voluntarios ni puntos', () => {
    render(
      <TablaRankingComunidades
        comunidades={[{ ...COMUNIDADES_PRUEBA[0], puntosComunidad: 0, miembrosActivos: 0, puntajeNormalizado: 0 }]}
      />,
    )

    const celdas = within(screen.getByRole('row', { name: /Allpa Kawsay/ }))
      .getAllByRole('cell')
      .map((celda) => celda.textContent)

    expect(celdas.slice(4)).toEqual(['0', '0', '0.00'])
  })

  it('conserva la posición del servidor al buscar por nombre', async () => {
    const usuario = userEvent.setup()
    render(<TablaRankingComunidades comunidades={COMUNIDADES_PRUEBA} />)

    await usuario.type(screen.getByLabelText(/buscar/i), 'Yaku')

    expect(screen.getAllByRole('row')).toHaveLength(2)
    expect(screen.getByRole('cell', { name: '#3' })).toBeInTheDocument()
  })

  it('conserva la posición del servidor al filtrar por provincia', async () => {
    const usuario = userEvent.setup()
    render(<TablaRankingComunidades comunidades={COMUNIDADES_PRUEBA} />)

    await usuario.selectOptions(screen.getByLabelText(/provincia/i), 'Imbabura')

    expect(screen.getAllByRole('row')).toHaveLength(2)
    expect(screen.getByRole('cell', { name: '#2' })).toBeInTheDocument()
  })

  it('vuelve a todas las provincias cuando la nueva lista no incluye la elegida', async () => {
    const usuario = userEvent.setup()
    const { rerender } = render(<TablaRankingComunidades comunidades={COMUNIDADES_PRUEBA} />)

    await usuario.selectOptions(screen.getByLabelText(/provincia/i), 'Imbabura')
    rerender(<TablaRankingComunidades comunidades={[COMUNIDADES_PRUEBA[0]]} />)

    expect(screen.getByLabelText(/provincia/i)).toHaveValue('TODAS')
    expect(screen.getByText('Huerto Comunitario Allpa Kawsay')).toBeInTheDocument()
  })

  it('muestra estado de carga cuando cargando es true', () => {
    render(<TablaRankingComunidades comunidades={[]} cargando />)

    expect(screen.getByText('Cargando…')).toBeInTheDocument()
  })
})
