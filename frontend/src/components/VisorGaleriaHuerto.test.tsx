import { fireEvent, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { VisorGaleriaHuerto, type MedioGaleriaItem } from './VisorGaleriaHuerto'

const MEDIOS_EJEMPLO: MedioGaleriaItem[] = [
  {
    id: 1,
    tipo: 'FOTO',
    rutaFoto: 'huertos/foto-1.jpg',
    youtubeVideoId: null,
    descripcion: 'Camas elevadas de manzanilla',
    orden: 1,
  },
  {
    id: 2,
    tipo: 'YOUTUBE',
    rutaFoto: null,
    youtubeVideoId: 'dQw4w9WgXcQ',
    descripcion: 'Recorrido por el huerto',
    orden: 2,
  },
]

describe('VisorGaleriaHuerto', () => {
  it('muestra la fotografía con urlFoto, contador y navega al video con botones y teclado', async () => {
    const user = userEvent.setup()
    render(<VisorGaleriaHuerto items={MEDIOS_EJEMPLO} />)

    expect(screen.getByText('1 / 2')).toBeInTheDocument()
    const imagen = screen.getByRole('img', { name: 'Camas elevadas de manzanilla' })
    expect(imagen).toHaveAttribute('src', '/api/publico/fotos/huertos/foto-1.jpg')

    await user.click(screen.getByRole('button', { name: 'Siguiente' }))
    expect(screen.getByText('2 / 2')).toBeInTheDocument()
    const iframe = screen.getByTitle('Recorrido por el huerto')
    expect(iframe).toHaveAttribute('src', 'https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ')
    const enlace = screen.getByRole('link', { name: 'Ver en YouTube' })
    expect(enlace).toHaveAttribute('href', 'https://www.youtube.com/watch?v=dQw4w9WgXcQ')
    expect(enlace).toHaveAttribute('rel', 'noopener noreferrer')

    fireEvent.keyDown(screen.getByRole('region', { name: 'Galería multimedia del huerto' }), {
      key: 'ArrowLeft',
    })
    expect(screen.getByText('1 / 2')).toBeInTheDocument()
  })

  it('muestra KintiGuia de alerta si la lista está vacía o el contenido no está disponible', () => {
    render(<VisorGaleriaHuerto items={[]} />)

    expect(screen.getByText('Este contenido no está disponible en este momento :(')).toBeInTheDocument()
    expect(screen.getByAltText(/Kinti Guía/i)).toBeInTheDocument()
  })

  it('ejecuta alCerrar cuando se presiona Cerrar', async () => {
    const user = userEvent.setup()
    const alCerrar = vi.fn()
    render(<VisorGaleriaHuerto items={MEDIOS_EJEMPLO} indiceInicial={1} alCerrar={alCerrar} />)

    expect(screen.getByText('2 / 2')).toBeInTheDocument()
    await user.click(screen.getByRole('button', { name: 'Cerrar' }))
    expect(alCerrar).toHaveBeenCalledTimes(1)
  })

  it('navega con flechas del teclado inmediatamente al montarse sin requerir clic previo', () => {
    render(<VisorGaleriaHuerto items={MEDIOS_EJEMPLO} />)

    expect(screen.getByText('1 / 2')).toBeInTheDocument()

    fireEvent.keyDown(document.body, { key: 'ArrowRight' })
    expect(screen.getByText('2 / 2')).toBeInTheDocument()

    fireEvent.keyDown(document.body, { key: 'ArrowLeft' })
    expect(screen.getByText('1 / 2')).toBeInTheDocument()
  })
})
