import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { http, HttpResponse } from 'msw'
import { vi } from 'vitest'
import { server } from '../../test/mocks/server'
import type { DirectorioComunidadResponse } from './comunidadesPublicoApi'
import { FichaComunidadMapaModal } from './FichaComunidadMapaModal'

const comunidadBase: DirectorioComunidadResponse = {
  id: 3,
  nombre: 'Huerto Comunitario Allpa Viva',
  nombreResponsable: 'Segundo Tránsito Amaguaña',
  telefonoContacto: '0991234567',
  correoContacto: 'comunidad.allpa@huertos.gob.ec',
  totalMiembros: 14,
  provincia: 'Pichincha',
  parroquia: 'Calderón',
  direccion: 'Calle de las Rosas',
  latitud: -0.0987123,
  longitud: -78.4321456,
  altitudMsnm: 2650,
  tipoHuerto: 'INTEGRAL',
  disenoPrincipal: 'VERTICAL',
  tipoCerca: 'CERCA_VIVA',
  totalMediosGaleria: 2,
}

describe('FichaComunidadMapaModal', () => {
  it('muestra la multimedia destacada, la ficha legible y abre el carrusel al pulsar Ver galería completa', async () => {
    const user = userEvent.setup()
    server.use(
      http.get('*/api/publico/comunidades/3/galeria', () =>
        HttpResponse.json([
          {
            id: 10,
            tipo: 'FOTO',
            rutaFoto: 'huertos/foto1.jpg',
            youtubeVideoId: null,
            descripcion: 'Bancal principal de manzanilla',
            orden: 1,
            creadoEn: '2026-12-10T10:00:00',
          },
          {
            id: 11,
            tipo: 'YOUTUBE',
            rutaFoto: null,
            youtubeVideoId: 'dQw4w9WgXcQ',
            descripcion: 'Recorrido por el huerto',
            orden: 2,
            creadoEn: '2026-12-10T10:05:00',
          },
        ]),
      ),
    )

    render(<FichaComunidadMapaModal comunidad={comunidadBase} alCerrar={vi.fn()} />)

    expect(await screen.findByAltText('Bancal principal de manzanilla')).toHaveAttribute(
      'src',
      '/api/publico/fotos/huertos/foto1.jpg',
    )
    expect(screen.getByText('Integral')).toBeInTheDocument()
    expect(screen.getByText('Vertical')).toBeInTheDocument()
    expect(screen.getByText('Cerca viva')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: '0991234567' })).toHaveAttribute('href', 'tel:0991234567')
    expect(screen.getByRole('link', { name: 'comunidad.allpa@huertos.gob.ec' })).toHaveAttribute(
      'href',
      'mailto:comunidad.allpa@huertos.gob.ec',
    )

    const botonGaleria = screen.getByRole('button', { name: 'Ver galería completa' })
    expect(botonGaleria).toBeEnabled()
    await user.click(botonGaleria)

    expect(screen.getByText('1 / 2')).toBeInTheDocument()
    await user.click(screen.getByRole('button', { name: 'Siguiente' }))
    expect(screen.getByText('2 / 2')).toBeInTheDocument()
    expect(screen.getByTitle('Recorrido por el huerto')).toHaveAttribute(
      'src',
      'https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ',
    )
    expect(screen.getByRole('link', { name: 'Ver en YouTube' })).toHaveAttribute(
      'href',
      'https://www.youtube.com/watch?v=dQw4w9WgXcQ',
    )

    await user.click(screen.getByRole('button', { name: 'Volver a la ficha' }))
    expect(screen.getByText('Integral')).toBeInTheDocument()
  })

  it('muestra Kinti sin multimedia y deshabilita Ver galería completa cuando la galería está vacía', async () => {
    const sinCerca: DirectorioComunidadResponse = { ...comunidadBase, tipoCerca: null, totalMediosGaleria: 0 }
    render(<FichaComunidadMapaModal comunidad={sinCerca} alCerrar={vi.fn()} />)

    expect(await screen.findByText('Esta comunidad aún no ha subido multimedia')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Ver galería completa' })).toBeDisabled()
    expect(screen.queryByText('Tipo de cerca:')).not.toBeInTheDocument()
  })

  it('muestra mensaje de fallback con Kinti cuando falla la petición de galería y conserva la ficha', async () => {
    server.use(
      http.get('*/api/publico/comunidades/3/galeria', () =>
        HttpResponse.json({ detail: 'Error interno' }, { status: 500 }),
      ),
    )

    render(<FichaComunidadMapaModal comunidad={comunidadBase} alCerrar={vi.fn()} />)

    expect(await screen.findByText('Este contenido no está disponible en este momento :(')).toBeInTheDocument()
    expect(screen.getByText('Segundo Tránsito Amaguaña')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Ver galería completa' })).toBeDisabled()
  })

  it('cierra el modal al pulsar Escape', async () => {
    const user = userEvent.setup()
    const alCerrar = vi.fn()
    render(<FichaComunidadMapaModal comunidad={comunidadBase} alCerrar={alCerrar} />)

    await screen.findByText('Esta comunidad aún no ha subido multimedia')
    await user.keyboard('{Escape}')

    expect(alCerrar).toHaveBeenCalledTimes(1)
  })
})
