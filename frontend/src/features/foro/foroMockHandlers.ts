import { http, HttpResponse } from 'msw'
import type {
  CategoriaForo,
  CrearHiloForoRequest,
  CrearMensajeForoRequest,
  HiloForoDetalleResponse,
  HiloForoResumenResponse,
  MensajeForoResponse,
} from './types'

interface HiloMockInterno extends HiloForoDetalleResponse {
  actualizadoEn: string
}

const HILOS_INICIALES: HiloMockInterno[] = [
  {
    id: 1,
    titulo: 'Riego recomendado para manzanilla en sierra alta',
    contenido: 'En nuestra comunidad estamos a 2800 msnm y queremos saber cada cuántos días regar.',
    categoria: 'CULTIVO',
    autorNombre: 'María P.',
    autorRol: 'RESPONSABLE_COMUNIDAD',
    creadoEn: '2026-12-10T14:00:00',
    actualizadoEn: '2026-12-11T09:30:00',
    mensajes: [
      {
        id: 101,
        contenido: 'Recomendamos riego ligero al amanecer evitando encharcamientos.',
        autorNombre: 'Carlos G.',
        autorRol: 'TECNICO_MSP',
        esNotaOficialMsp: true,
        creadoEn: '2026-12-11T09:30:00',
      },
      {
        id: 102,
        contenido: 'En nuestro huerto nos funcionó regar cada tres días en época seca.',
        autorNombre: 'Rosa L.',
        autorRol: 'USUARIO_FORO',
        esNotaOficialMsp: false,
        creadoEn: '2026-12-11T10:00:00',
      },
    ],
  },
  {
    id: 2,
    titulo: 'Cuidados de cosecha en luna menguante',
    contenido: 'Compartimos nuestra experiencia cosechando hierba luisa en menguante para conservar el aroma.',
    categoria: 'SABERES_ANCESTRALES',
    autorNombre: 'Luis M.',
    autorRol: 'TECNICO_SIS',
    creadoEn: '2026-12-09T16:20:00',
    actualizadoEn: '2026-12-09T16:20:00',
    mensajes: [],
  },
]

let hilosMock: HiloMockInterno[] = structuredClone(HILOS_INICIALES)
let siguienteHiloId = 3
let siguienteMensajeId = 103

export function reiniciarMocksForo(): void {
  hilosMock = structuredClone(HILOS_INICIALES)
  siguienteHiloId = 3
  siguienteMensajeId = 103
}

function normalizar(texto: string): string {
  return texto
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLowerCase()
}

const CATEGORIAS_VALIDAS: CategoriaForo[] = [
  'CULTIVO',
  'PLANTAS_MEDICINALES',
  'SABERES_ANCESTRALES',
  'GENERAL',
]

export const foroMockHandlers = [
  http.get('*/api/publico/foro/hilos', ({ request }) => {
    const url = new URL(request.url)
    const q = normalizar((url.searchParams.get('q') ?? '').trim())
    const categoriaParam = url.searchParams.get('categoria') ?? ''
    if (categoriaParam && !CATEGORIAS_VALIDAS.includes(categoriaParam as CategoriaForo)) {
      return HttpResponse.json({ detail: 'Categoría inválida' }, { status: 400 })
    }
    const page = Math.max(0, Number(url.searchParams.get('page') ?? '0'))
    const sizeSolicitado = Number(url.searchParams.get('size') ?? '10')
    const size = Math.min(50, Math.max(1, Number.isNaN(sizeSolicitado) ? 10 : sizeSolicitado))

    const filtrados = hilosMock
      .filter((hilo) => {
        const coincideCategoria = !categoriaParam || hilo.categoria === categoriaParam
        const coincideTexto =
          !q || normalizar(hilo.titulo).includes(q) || normalizar(hilo.contenido).includes(q)
        return coincideCategoria && coincideTexto
      })
      .sort((a, b) => b.actualizadoEn.localeCompare(a.actualizadoEn))

    const totalElementos = filtrados.length
    const totalPaginas = totalElementos === 0 ? 0 : Math.ceil(totalElementos / size)
    const inicio = page * size
    const contenido: HiloForoResumenResponse[] = filtrados.slice(inicio, inicio + size).map((h) => ({
      id: h.id,
      titulo: h.titulo,
      categoria: h.categoria,
      autorNombre: h.autorNombre,
      autorRol: h.autorRol,
      creadoEn: h.creadoEn,
      actualizadoEn: h.actualizadoEn,
      numeroRespuestas: h.mensajes.length,
    }))

    return HttpResponse.json({
      contenido,
      pagina: page,
      tamanio: size,
      totalElementos,
      totalPaginas,
    })
  }),

  http.get('*/api/publico/foro/hilos/:id', ({ params }) => {
    const id = Number(params.id)
    const hilo = hilosMock.find((item) => item.id === id)
    if (!hilo) {
      return HttpResponse.json({ detail: 'El hilo indicado no existe' }, { status: 404 })
    }
    const respuesta: HiloForoDetalleResponse = {
      id: hilo.id,
      titulo: hilo.titulo,
      contenido: hilo.contenido,
      categoria: hilo.categoria,
      autorNombre: hilo.autorNombre,
      autorRol: hilo.autorRol,
      creadoEn: hilo.creadoEn,
      mensajes: hilo.mensajes,
    }
    return HttpResponse.json(respuesta)
  }),

  http.post('*/api/foro/hilos', async ({ request }) => {
    const body = (await request.json()) as Partial<CrearHiloForoRequest>
    const errores: Record<string, string> = {}
    if (!body.categoria) errores.categoria = 'La categoría es obligatoria'
    const titulo = body.titulo?.trim() ?? ''
    const contenido = body.contenido?.trim() ?? ''
    if (!titulo) errores.titulo = 'El título es obligatorio'
    else if (titulo.length < 5 || titulo.length > 150) {
      errores.titulo = 'El título debe tener entre 5 y 150 caracteres'
    }
    if (!contenido) errores.contenido = 'El contenido es obligatorio'
    else if (contenido.length < 10 || contenido.length > 2000) {
      errores.contenido = 'El contenido debe tener entre 10 y 2000 caracteres'
    }
    if (Object.keys(errores).length > 0) {
      return HttpResponse.json({ detail: 'Datos inválidos', errores }, { status: 400 })
    }

    const ahora = '2026-12-12T15:30:00'
    const nuevo: HiloMockInterno = {
      id: siguienteHiloId++,
      titulo: body.titulo!.trim(),
      contenido: body.contenido!.trim(),
      categoria: body.categoria!,
      autorNombre: 'Ana T.',
      autorRol: 'USUARIO_FORO',
      creadoEn: ahora,
      actualizadoEn: ahora,
      mensajes: [],
    }
    hilosMock = [nuevo, ...hilosMock]
    return HttpResponse.json(
      {
        id: nuevo.id,
        titulo: nuevo.titulo,
        contenido: nuevo.contenido,
        categoria: nuevo.categoria,
        autorNombre: nuevo.autorNombre,
        autorRol: nuevo.autorRol,
        creadoEn: nuevo.creadoEn,
        mensajes: [],
      },
      { status: 201 },
    )
  }),

  http.post('*/api/foro/hilos/:id/mensajes', async ({ params, request }) => {
    const id = Number(params.id)
    const hilo = hilosMock.find((item) => item.id === id)
    if (!hilo) {
      return HttpResponse.json({ detail: 'El hilo indicado no existe' }, { status: 404 })
    }
    const body = (await request.json()) as Partial<CrearMensajeForoRequest>
    const contenido = body.contenido?.trim() ?? ''
    if (!contenido) {
      return HttpResponse.json(
        { detail: 'Datos inválidos', errores: { contenido: 'El contenido es obligatorio' } },
        { status: 400 },
      )
    }
    if (contenido.length < 10 || contenido.length > 2000) {
      return HttpResponse.json(
        {
          detail: 'Datos inválidos',
          errores: { contenido: 'El contenido debe tener entre 10 y 2000 caracteres' },
        },
        { status: 400 },
      )
    }
    const ahora = '2026-12-12T15:35:00'
    const mensaje: MensajeForoResponse = {
      id: siguienteMensajeId++,
      contenido,
      autorNombre: 'Ana T.',
      autorRol: 'USUARIO_FORO',
      esNotaOficialMsp: false,
      creadoEn: ahora,
    }
    hilo.mensajes.push(mensaje)
    hilo.actualizadoEn = ahora
    return HttpResponse.json(mensaje, { status: 201 })
  }),
]
