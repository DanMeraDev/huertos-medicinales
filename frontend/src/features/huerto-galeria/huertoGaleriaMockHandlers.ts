import { http, HttpResponse } from 'msw'
import type { MedioGaleriaHuertoResponse, RegistrarVideoHuertoRequest } from './types'

export const mockGaleriaHuertoInicial: MedioGaleriaHuertoResponse[] = [
  {
    id: 101,
    tipo: 'FOTO',
    rutaFoto: 'huertos/allpa-1.jpg',
    youtubeUrl: null,
    youtubeVideoId: null,
    descripcion: 'Bancales de manzanilla y toronjil',
    orden: 1,
    creadoEn: '2026-12-10T10:00:00Z',
  },
  {
    id: 102,
    tipo: 'YOUTUBE',
    rutaFoto: null,
    youtubeUrl: 'https://www.youtube.com/watch?v=dQw4w9WgXcQ',
    youtubeVideoId: 'dQw4w9WgXcQ',
    descripcion: 'Recorrido comunitario',
    orden: 2,
    creadoEn: '2026-12-10T11:00:00Z',
  },
]

function extraerYoutubeId(url: string): string | null {
  const coincidencia = url.match(
    /(?:youtube\.com\/(?:watch\?v=|embed\/|shorts\/)|youtu\.be\/)([A-Za-z0-9_-]{11})/,
  )
  return coincidencia ? coincidencia[1] : null
}

export const huertoGaleriaMockHandlers = [
  http.get('*/api/huerto/galeria', () => HttpResponse.json(mockGaleriaHuertoInicial)),

  http.post('*/api/huerto/galeria/fotos', () => {
    const nuevo: MedioGaleriaHuertoResponse = {
      id: 201,
      tipo: 'FOTO',
      rutaFoto: 'huertos/nueva-foto.jpg',
      youtubeUrl: null,
      youtubeVideoId: null,
      descripcion: 'Zona de caléndula',
      orden: 3,
      creadoEn: '2026-12-11T10:00:00Z',
    }
    return HttpResponse.json(nuevo, { status: 201 })
  }),

  http.post('*/api/huerto/galeria/videos', async ({ request }) => {
    const cuerpo = (await request.json()) as RegistrarVideoHuertoRequest
    const videoId = extraerYoutubeId(cuerpo.youtubeUrl ?? '')
    if (!videoId) {
      return HttpResponse.json(
        { detail: 'Ingresa un enlace válido de YouTube' },
        { status: 400 },
      )
    }
    const nuevo: MedioGaleriaHuertoResponse = {
      id: 202,
      tipo: 'YOUTUBE',
      rutaFoto: null,
      youtubeUrl: `https://www.youtube.com/watch?v=${videoId}`,
      youtubeVideoId: videoId,
      descripcion: cuerpo.descripcion?.trim() || null,
      orden: 3,
      creadoEn: '2026-12-11T10:05:00Z',
    }
    return HttpResponse.json(nuevo, { status: 201 })
  }),

  http.delete('*/api/huerto/galeria/:id', () => new HttpResponse(null, { status: 204 })),
]
