import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { http, HttpResponse } from 'msw'
import { describe, expect, it } from 'vitest'
import { server } from '../../test/mocks/server'
import { GaleriaHuertoView } from './GaleriaHuertoView'
import type { MedioGaleriaHuertoResponse } from './types'

function crearListaMedios(cantidad: number): MedioGaleriaHuertoResponse[] {
  return Array.from({ length: cantidad }, (_, indice) => ({
    id: indice + 1,
    tipo: 'FOTO',
    rutaFoto: `huertos/foto-${indice + 1}.jpg`,
    youtubeVideoId: null,
    descripcion: `Elemento ${indice + 1}`,
    orden: indice + 1,
    creadoEn: '2026-12-10T10:00:00Z',
  }))
}

describe('GaleriaHuertoView', () => {
  it('lista elementos multimedia, muestra el contador y permite abrir el carrusel', async () => {
    const user = userEvent.setup()
    render(<GaleriaHuertoView />)

    expect(await screen.findByText('2 de 10 elementos multimedia')).toBeInTheDocument()
    expect(screen.getByText('Bancales de manzanilla y toronjil')).toBeInTheDocument()
    expect(screen.getByText('Recorrido comunitario')).toBeInTheDocument()

    const botonesCarrusel = screen.getAllByRole('button', { name: 'Ver en carrusel' })
    await user.click(botonesCarrusel[0])

    expect(screen.getByRole('dialog')).toBeInTheDocument()
    expect(screen.getByText('1 / 2')).toBeInTheDocument()
  })

  it('muestra estado vacío con KintiGuia cuando no hay elementos', async () => {
    server.use(http.get('*/api/comunidad/huerto/galeria', () => HttpResponse.json([])))
    render(<GaleriaHuertoView />)

    expect(await screen.findByText('0 de 10 elementos multimedia')).toBeInTheDocument()
    expect(screen.getByText('Aún no hay fotos ni videos de este huerto.')).toBeInTheDocument()
    expect(screen.getByAltText(/Kinti Guía/i)).toBeInTheDocument()
  })

  it('limita la descripción de fotos y videos a 200 caracteres', async () => {
    const user = userEvent.setup()
    render(<GaleriaHuertoView />)

    await screen.findByText('2 de 10 elementos multimedia')
    expect(screen.getByLabelText('Descripción (opcional)')).toHaveAttribute('maxLength', '200')

    await user.click(screen.getByRole('tab', { name: 'Agregar video de YouTube' }))
    expect(screen.getByLabelText('Descripción (opcional)')).toHaveAttribute('maxLength', '200')
  })

  it('muestra error y permite reintentar cuando falla la carga inicial', async () => {
    const user = userEvent.setup()
    let intentos = 0
    server.use(
      http.get('*/api/comunidad/huerto/galeria', () => {
        intentos += 1
        if (intentos === 1) {
          return HttpResponse.json({ detail: 'Error interno' }, { status: 500 })
        }
        return HttpResponse.json(crearListaMedios(1))
      }),
    )

    render(<GaleriaHuertoView />)

    expect(
      await screen.findByText('No se pudo cargar la multimedia del huerto. Intenta de nuevo.'),
    ).toBeInTheDocument()

    await user.click(screen.getByRole('button', { name: 'Reintentar' }))
    expect(await screen.findByText('1 de 10 elementos multimedia')).toBeInTheDocument()
  })

  it('permite subir una fotografía y agregar un video de YouTube', async () => {
    const user = userEvent.setup()
    render(<GaleriaHuertoView />)

    await screen.findByText('2 de 10 elementos multimedia')

    const archivo = new File(['contenido'], 'huerto.jpg', { type: 'image/jpeg' })
    const inputArchivo = document.querySelector('input[type="file"]') as HTMLInputElement
    await user.upload(inputArchivo, archivo)
    await user.type(screen.getByLabelText(/Descripción/i), 'Zona de caléndula')
    await user.click(screen.getByRole('button', { name: 'Subir fotografía' }))

    expect(await screen.findByText('Zona de caléndula')).toBeInTheDocument()
    expect(screen.getByText('3 de 10 elementos multimedia')).toBeInTheDocument()

    await user.click(screen.getByRole('tab', { name: 'Agregar video de YouTube' }))
    await user.type(
      screen.getByLabelText(/Enlace de YouTube/i),
      'https://www.youtube.com/watch?v=abcdefghijk',
    )
    await user.type(screen.getByLabelText(/Descripción/i), 'Cosecha semanal')
    await user.click(screen.getByRole('button', { name: 'Agregar video' }))

    expect(await screen.findByText('Cosecha semanal')).toBeInTheDocument()
    expect(screen.getByText('4 de 10 elementos multimedia')).toBeInTheDocument()
  })

  it('permite eliminar un elemento tras confirmar en el modal', async () => {
    const user = userEvent.setup()
    render(<GaleriaHuertoView />)

    await screen.findByText('2 de 10 elementos multimedia')
    const botonesEliminar = screen.getAllByRole('button', { name: 'Eliminar' })
    await user.click(botonesEliminar[0])

    expect(screen.getByRole('dialog')).toBeInTheDocument()
    await user.click(screen.getByRole('button', { name: 'Confirmar eliminación' }))

    await waitFor(() => {
      expect(screen.queryByText('Bancales de manzanilla y toronjil')).not.toBeInTheDocument()
    })
    expect(screen.getByText('1 de 10 elementos multimedia')).toBeInTheDocument()
  })

  it('bloquea la carga al alcanzar 10 elementos', async () => {
    server.use(http.get('*/api/comunidad/huerto/galeria', () => HttpResponse.json(crearListaMedios(10))))
    render(<GaleriaHuertoView />)

    expect(await screen.findByText('10 de 10 elementos multimedia')).toBeInTheDocument()
    expect(
      screen.getByText('La galería está completa. Elimina un elemento para agregar otro.'),
    ).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Subir fotografía' })).toBeDisabled()
  })
})
