import { render, screen, within } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { PodioComunidades } from './PodioComunidades'
import type { RankingComunidad } from './types'

const COMUNIDAD_BASE: RankingComunidad = {
  posicion: 1,
  comunidadId: 1,
  nombreComunidad: 'Huerto Comunitario Allpa Kawsay',
  tipoOrganizacion: 'BARRIO',
  provincia: 'Pichincha',
  parroquia: 'Calderón',
  puntosComunidad: 25,
  miembrosActivos: 2,
  puntajeNormalizado: 12.5,
  tipoHuerto: 'INTEGRAL',
  disenoPrincipal: 'VERTICAL',
}

const COMUNIDADES_PRUEBA: RankingComunidad[] = [
  COMUNIDAD_BASE,
  { ...COMUNIDAD_BASE, posicion: 2, comunidadId: 2, nombreComunidad: 'Chakra Sumak Muyu' },
  { ...COMUNIDAD_BASE, posicion: 3, comunidadId: 3, nombreComunidad: 'Huerto Yaku Allpa' },
  { ...COMUNIDAD_BASE, posicion: 4, comunidadId: 4, nombreComunidad: 'Huerto Verde Esperanza' },
]

function nombresDelPodio() {
  return screen.getAllByRole('heading', { level: 3 }).map((titulo) => titulo.textContent)
}

describe('PodioComunidades', () => {
  it('destaca el puntaje normalizado con dos decimales y su unidad', () => {
    render(<PodioComunidades comunidades={[COMUNIDAD_BASE]} />)

    const tarjeta = within(screen.getByRole('article'))
    expect(tarjeta.getByText('12.50')).toBeInTheDocument()
    expect(tarjeta.getByText('pts/vol')).toHaveAttribute('aria-hidden', 'true')
    expect(tarjeta.getByText('puntos por voluntario')).toBeInTheDocument()
  })

  it('muestra los puntos totales y los voluntarios activos', () => {
    render(<PodioComunidades comunidades={[COMUNIDAD_BASE]} />)

    expect(screen.getByRole('article')).toHaveTextContent('25 pts · 2 voluntarios')
  })

  it('muestra 0 voluntarios y 0.00 sin fallar', () => {
    render(
      <PodioComunidades
        comunidades={[{ ...COMUNIDAD_BASE, puntosComunidad: 0, miembrosActivos: 0, puntajeNormalizado: 0 }]}
      />,
    )

    expect(screen.getByText('0.00')).toBeInTheDocument()
    expect(screen.getByRole('article')).toHaveTextContent('0 pts · 0 voluntarios')
  })

  it('muestra solo las tres primeras comunidades en el orden recibido', () => {
    render(<PodioComunidades comunidades={COMUNIDADES_PRUEBA} />)

    expect(nombresDelPodio()).toEqual([
      'Huerto Comunitario Allpa Kawsay',
      'Chakra Sumak Muyu',
      'Huerto Yaku Allpa',
    ])
  })

  it('muestra solo las comunidades que hay cuando son menos de tres', () => {
    render(<PodioComunidades comunidades={COMUNIDADES_PRUEBA.slice(0, 2)} />)

    expect(nombresDelPodio()).toEqual(['Huerto Comunitario Allpa Kawsay', 'Chakra Sumak Muyu'])
  })
})
