import { http, HttpResponse } from 'msw'
import type { RegistrarUsuarioForoRequest, UsuarioForoResponse } from './foroAuthApi'
import type {
  CategoriaForo,
  CrearHiloForoRequest,
  CrearMensajeForoRequest,
  EstadoModeracionForo,
  HiloForoDetalleResponse,
  HiloForoModeracionDetalleResponse,
  HiloForoResumenResponse,
  MensajeForoModeracionResponse,
  MensajeForoResponse,
  MotivoModeracionRequest,
  PublicacionModeracionResponse,
} from './types'

interface MensajeMockInterno extends MensajeForoModeracionResponse {
  oculto: boolean
  motivoOcultacion: string | null
  moderadoPorNombre: string | null
  moderadoEn: string | null
}

interface HiloMockInterno extends Omit<HiloForoModeracionDetalleResponse, 'mensajes'> {
  actualizadoEn: string
  oculto: boolean
  motivoOcultacion: string | null
  moderadoPorNombre: string | null
  moderadoEn: string | null
  mensajes: MensajeMockInterno[]
}

const HILOS_INICIALES: HiloMockInterno[] = [
  {
    id: 1,
    titulo: 'Riego recomendado para manzanilla en sierra alta',
    contenido: 'En nuestra comunidad estamos a 2800 msnm y queremos saber cada cuántos días regar.',
    categoria: 'CULTIVO',
    autorId: 10,
    autorNombre: 'María P.',
    autorRol: 'RESPONSABLE_COMUNIDAD',
    autorActivo: true,
    creadoEn: '2026-12-10T14:00:00',
    actualizadoEn: '2026-12-11T09:30:00',
    oculto: false,
    motivoOcultacion: null,
    moderadoPorNombre: null,
    moderadoEn: null,
    mensajes: [
      {
        id: 101,
        contenido: 'Recomendamos riego ligero al amanecer evitando encharcamientos.',
        autorId: 11,
        autorNombre: 'Carlos G.',
        autorRol: 'TECNICO_MSP',
        autorActivo: true,
        esNotaOficialMsp: true,
        creadoEn: '2026-12-11T09:30:00',
        oculto: false,
        motivoOcultacion: null,
        moderadoPorNombre: null,
        moderadoEn: null,
      },
      {
        id: 102,
        contenido: 'En nuestro huerto nos funcionó regar cada tres días en época seca.',
        autorId: 12,
        autorNombre: 'Rosa L.',
        autorRol: 'USUARIO_FORO',
        autorActivo: true,
        esNotaOficialMsp: false,
        creadoEn: '2026-12-11T10:00:00',
        oculto: false,
        motivoOcultacion: null,
        moderadoPorNombre: null,
        moderadoEn: null,
      },
    ],
  },
  {
    id: 2,
    titulo: 'Cuidados de cosecha en luna menguante',
    contenido: 'Compartimos nuestra experiencia cosechando hierba luisa en menguante para conservar el aroma.',
    categoria: 'SABERES_ANCESTRALES',
    autorId: 13,
    autorNombre: 'Luis M.',
    autorRol: 'TECNICO_SIS',
    autorActivo: true,
    creadoEn: '2026-12-09T16:20:00',
    actualizadoEn: '2026-12-09T16:20:00',
    oculto: false,
    motivoOcultacion: null,
    moderadoPorNombre: null,
    moderadoEn: null,
    mensajes: [],
  },
]

let hilosMock: HiloMockInterno[] = structuredClone(HILOS_INICIALES)
let siguienteHiloId = 3
let siguienteMensajeId = 103
let correosForoRegistrados = new Set<string>(['rosa@correo.com'])
let siguienteUsuarioForoId = 200

export function reiniciarMocksForo(): void {
  hilosMock = structuredClone(HILOS_INICIALES)
  siguienteHiloId = 3
  siguienteMensajeId = 103
  correosForoRegistrados = new Set<string>(['rosa@correo.com'])
  siguienteUsuarioForoId = 200
}

const REGEX_CORREO_MOCK = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const REGEX_PASSWORD_MOCK = /^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9]).{12,}$/

function esMayorDeEdadMock(fechaIso: string): boolean {
  const [anioTexto, mesTexto, diaTexto] = fechaIso.split('-')
  const anio = Number(anioTexto)
  const mes = Number(mesTexto)
  const dia = Number(diaTexto)
  if (!anio || !mes || !dia) {
    return false
  }
  const hoy = new Date()
  let edad = hoy.getFullYear() - anio
  const mesActual = hoy.getMonth() + 1
  if (mesActual < mes || (mesActual === mes && hoy.getDate() < dia)) {
    edad -= 1
  }
  return edad >= 18
}

function esFechaAnteriorAHoyMock(fechaIso: string): boolean {
  const [anioTexto, mesTexto, diaTexto] = fechaIso.split('-')
  const anio = Number(anioTexto)
  const mes = Number(mesTexto)
  const dia = Number(diaTexto)
  if (!anio || !mes || !dia) {
    return false
  }
  const hoy = new Date()
  const hoySinHora = new Date(hoy.getFullYear(), hoy.getMonth(), hoy.getDate())
  const fecha = new Date(anio, mes - 1, dia)
  return fecha.getTime() < hoySinHora.getTime()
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
  http.post('*/api/publico/foro/registro', async ({ request }) => {
    const body = (await request.json()) as Partial<RegistrarUsuarioForoRequest>
    const errores: Record<string, string> = {}

    const nombreCompleto = body.nombreCompleto?.trim() ?? ''
    if (!nombreCompleto) errores.nombreCompleto = 'El nombre completo es obligatorio'
    else if (nombreCompleto.length > 120) {
      errores.nombreCompleto = 'El nombre completo admite hasta 120 caracteres'
    }

    const correo = body.correo?.trim() ?? ''
    if (!correo) errores.correo = 'El correo es obligatorio'
    else if (correo.length > 180) errores.correo = 'El correo admite hasta 180 caracteres'
    else if (!REGEX_CORREO_MOCK.test(correo)) errores.correo = 'Formato de correo inválido'

    const fechaNacimiento = body.fechaNacimiento?.trim() ?? ''
    if (!fechaNacimiento) errores.fechaNacimiento = 'La fecha de nacimiento es obligatoria'
    else if (!esFechaAnteriorAHoyMock(fechaNacimiento)) {
      errores.fechaNacimiento = 'La fecha de nacimiento debe ser anterior a hoy'
    }

    const password = body.password ?? ''
    if (!password.trim()) errores.password = 'La contraseña es obligatoria'
    else if (!REGEX_PASSWORD_MOCK.test(password)) {
      errores.password =
        'La contraseña debe tener al menos 12 caracteres, incluyendo al menos una mayúscula, una minúscula y un número'
    }

    const confirmarPassword = body.confirmarPassword ?? ''
    if (!confirmarPassword.trim()) {
      errores.confirmarPassword = 'La confirmación de la contraseña es obligatoria'
    }

    if (!body.aceptaTerminos) errores.aceptaTerminos = 'Debe aceptar los Términos y Condiciones'
    if (!body.consentimientoDatos) {
      errores.consentimientoDatos =
        'Debe autorizar el tratamiento de datos personales bajo los términos de la LOPDP'
    }
    if (!body.aceptaReglasForo) {
      errores.aceptaReglasForo = 'Debe aceptar las Reglas de participación del Foro'
    }

    if (Object.keys(errores).length > 0) {
      return HttpResponse.json({ detail: 'Datos inválidos', errores }, { status: 400 })
    }

    if (password !== confirmarPassword) {
      return HttpResponse.json(
        { detail: 'La contraseña y su confirmación no coinciden' },
        { status: 400 },
      )
    }

    if (!esMayorDeEdadMock(fechaNacimiento)) {
      return HttpResponse.json(
        { detail: 'El usuario debe ser mayor de 18 años para ser registrado en la plataforma' },
        { status: 400 },
      )
    }

    const correoNormalizado = correo.toLowerCase()
    if (correosForoRegistrados.has(correoNormalizado)) {
      return HttpResponse.json(
        { detail: 'Ya existe un usuario registrado con el correo electrónico ingresado' },
        { status: 409 },
      )
    }

    correosForoRegistrados.add(correoNormalizado)
    const creado: UsuarioForoResponse = {
      id: siguienteUsuarioForoId++,
      nombreCompleto,
      identificacion: null,
      fechaNacimiento,
      genero: null,
      correo: correoNormalizado,
      telefono: null,
      rol: 'USUARIO_FORO',
      activo: true,
      requiereCambioClave: false,
      creadoEn: '2026-12-13T18:00:00',
    }
    return HttpResponse.json(creado, { status: 201 })
  }),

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
        if (hilo.oculto) return false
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
      numeroRespuestas: h.mensajes.filter((m) => !m.oculto).length,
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
    const hilo = hilosMock.find((item) => item.id === id && !item.oculto)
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
      mensajes: hilo.mensajes
        .filter((m) => !m.oculto)
        .map(({ id: mId, contenido, autorNombre, autorRol, esNotaOficialMsp, creadoEn }) => ({
          id: mId,
          contenido,
          autorNombre,
          autorRol,
          esNotaOficialMsp,
          creadoEn,
        })),
    }
    return HttpResponse.json(respuesta)
  }),

  http.get('*/api/msp/foro/hilos/:id', ({ params }) => {
    const id = Number(params.id)
    const hilo = hilosMock.find((item) => item.id === id && !item.oculto)
    if (!hilo) {
      return HttpResponse.json({ detail: 'El hilo indicado no existe' }, { status: 404 })
    }
    const respuesta: HiloForoModeracionDetalleResponse = {
      id: hilo.id,
      titulo: hilo.titulo,
      contenido: hilo.contenido,
      categoria: hilo.categoria,
      autorId: hilo.autorId,
      autorNombre: hilo.autorNombre,
      autorRol: hilo.autorRol,
      autorActivo: hilo.autorActivo,
      creadoEn: hilo.creadoEn,
      mensajes: hilo.mensajes
        .filter((m) => !m.oculto)
        .map(({ id: mId, contenido, autorId, autorNombre, autorRol, autorActivo, esNotaOficialMsp, creadoEn }) => ({
          id: mId,
          contenido,
          autorId,
          autorNombre,
          autorRol,
          autorActivo,
          esNotaOficialMsp,
          creadoEn,
        })),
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
      autorId: 14,
      autorNombre: 'Ana T.',
      autorRol: 'USUARIO_FORO',
      autorActivo: true,
      creadoEn: ahora,
      actualizadoEn: ahora,
      oculto: false,
      motivoOcultacion: null,
      moderadoPorNombre: null,
      moderadoEn: null,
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
    const esOficial = Boolean(body.esNotaOficialMsp)
    const mensajeInterno: MensajeMockInterno = {
      id: siguienteMensajeId++,
      contenido,
      autorId: esOficial ? 11 : 14,
      autorNombre: esOficial ? 'Carlos G.' : 'Ana T.',
      autorRol: esOficial ? 'TECNICO_MSP' : 'USUARIO_FORO',
      autorActivo: true,
      esNotaOficialMsp: esOficial,
      creadoEn: ahora,
      oculto: false,
      motivoOcultacion: null,
      moderadoPorNombre: null,
      moderadoEn: null,
    }
    hilo.mensajes.push(mensajeInterno)
    hilo.actualizadoEn = ahora
    const respuestaMensaje: MensajeForoResponse = {
      id: mensajeInterno.id,
      contenido: mensajeInterno.contenido,
      autorNombre: mensajeInterno.autorNombre,
      autorRol: mensajeInterno.autorRol,
      esNotaOficialMsp: mensajeInterno.esNotaOficialMsp,
      creadoEn: mensajeInterno.creadoEn,
    }
    return HttpResponse.json(respuestaMensaje, { status: 201 })
  }),

  http.get('*/api/msp/foro/publicaciones', ({ request }) => {
    const url = new URL(request.url)
    const estado = (url.searchParams.get('estado') ?? 'TODAS') as EstadoModeracionForo
    if (!['TODAS', 'VISIBLES', 'OCULTAS'].includes(estado)) {
      return HttpResponse.json({ detail: 'Estado de moderación inválido' }, { status: 400 })
    }
    const page = Math.max(0, Number(url.searchParams.get('page') ?? '0'))
    const sizeSolicitado = Number(url.searchParams.get('size') ?? '10')
    const size = Math.min(50, Math.max(1, Number.isNaN(sizeSolicitado) ? 10 : sizeSolicitado))

    const publicaciones: PublicacionModeracionResponse[] = []
    for (const hilo of hilosMock) {
      publicaciones.push({
        id: hilo.id,
        tipo: 'HILO',
        hiloId: hilo.id,
        tituloHilo: hilo.titulo,
        extractoContenido: hilo.contenido.slice(0, 140),
        autorId: hilo.autorId,
        autorNombre: hilo.autorNombre,
        autorRol: hilo.autorRol,
        autorActivo: hilo.autorActivo,
        creadoEn: hilo.creadoEn,
        oculto: hilo.oculto,
        motivoOcultacion: hilo.motivoOcultacion,
        moderadoPorNombre: hilo.moderadoPorNombre,
        moderadoEn: hilo.moderadoEn,
      })
      for (const mensaje of hilo.mensajes) {
        publicaciones.push({
          id: mensaje.id,
          tipo: 'MENSAJE',
          hiloId: hilo.id,
          tituloHilo: hilo.titulo,
          extractoContenido: mensaje.contenido.slice(0, 140),
          autorId: mensaje.autorId,
          autorNombre: mensaje.autorNombre,
          autorRol: mensaje.autorRol,
          autorActivo: mensaje.autorActivo,
          creadoEn: mensaje.creadoEn,
          oculto: mensaje.oculto,
          motivoOcultacion: mensaje.motivoOcultacion,
          moderadoPorNombre: mensaje.moderadoPorNombre,
          moderadoEn: mensaje.moderadoEn,
        })
      }
    }

    const filtradas = publicaciones
      .filter((pub) => {
        if (estado === 'VISIBLES') return !pub.oculto
        if (estado === 'OCULTAS') return pub.oculto
        return true
      })
      .sort((a, b) => b.creadoEn.localeCompare(a.creadoEn))

    const totalElementos = filtradas.length
    const totalPaginas = totalElementos === 0 ? 0 : Math.ceil(totalElementos / size)
    const inicio = page * size

    return HttpResponse.json({
      contenido: filtradas.slice(inicio, inicio + size),
      pagina: page,
      tamanio: size,
      totalElementos,
      totalPaginas,
    })
  }),

  http.patch('*/api/msp/foro/hilos/:id/ocultar', async ({ params, request }) => {
    const body = (await request.json()) as Partial<MotivoModeracionRequest>
    const motivo = body.motivo?.trim() ?? ''
    if (!motivo) {
      return HttpResponse.json(
        { detail: 'Datos inválidos', errores: { motivo: 'El motivo es obligatorio' } },
        { status: 400 },
      )
    }
    if (motivo.length > 300) {
      return HttpResponse.json(
        { detail: 'Datos inválidos', errores: { motivo: 'El motivo no puede superar los 300 caracteres' } },
        { status: 400 },
      )
    }
    const id = Number(params.id)
    const hilo = hilosMock.find((item) => item.id === id)
    if (!hilo) {
      return HttpResponse.json({ detail: 'El hilo indicado no existe' }, { status: 404 })
    }
    hilo.oculto = true
    hilo.motivoOcultacion = motivo
    hilo.moderadoPorNombre = 'Carlos G.'
    hilo.moderadoEn = '2026-12-13T19:00:00'
    return new HttpResponse(null, { status: 204 })
  }),

  http.patch('*/api/msp/foro/mensajes/:id/ocultar', async ({ params, request }) => {
    const body = (await request.json()) as Partial<MotivoModeracionRequest>
    const motivo = body.motivo?.trim() ?? ''
    if (!motivo) {
      return HttpResponse.json(
        { detail: 'Datos inválidos', errores: { motivo: 'El motivo es obligatorio' } },
        { status: 400 },
      )
    }
    if (motivo.length > 300) {
      return HttpResponse.json(
        { detail: 'Datos inválidos', errores: { motivo: 'El motivo no puede superar los 300 caracteres' } },
        { status: 400 },
      )
    }
    const id = Number(params.id)
    for (const hilo of hilosMock) {
      const mensaje = hilo.mensajes.find((item) => item.id === id)
      if (mensaje) {
        mensaje.oculto = true
        mensaje.motivoOcultacion = motivo
        mensaje.moderadoPorNombre = 'Carlos G.'
        mensaje.moderadoEn = '2026-12-13T19:05:00'
        return new HttpResponse(null, { status: 204 })
      }
    }
    return HttpResponse.json({ detail: 'La respuesta indicada no existe' }, { status: 404 })
  }),

  http.patch('*/api/msp/foro/usuarios/:id/suspender', async ({ params, request }) => {
    const body = (await request.json()) as Partial<MotivoModeracionRequest>
    const motivo = body.motivo?.trim() ?? ''
    if (!motivo) {
      return HttpResponse.json(
        { detail: 'Datos inválidos', errores: { motivo: 'El motivo es obligatorio' } },
        { status: 400 },
      )
    }
    if (motivo.length > 300) {
      return HttpResponse.json(
        { detail: 'Datos inválidos', errores: { motivo: 'El motivo no puede superar los 300 caracteres' } },
        { status: 400 },
      )
    }
    const usuarioId = Number(params.id)
    let encontrado = false
    for (const hilo of hilosMock) {
      if (hilo.autorId === usuarioId) {
        if (hilo.autorRol !== 'USUARIO_FORO') {
          return HttpResponse.json({ detail: 'Solo se pueden suspender cuentas de usuario del foro' }, { status: 400 })
        }
        hilo.autorActivo = false
        encontrado = true
      }
      for (const mensaje of hilo.mensajes) {
        if (mensaje.autorId === usuarioId) {
          if (mensaje.autorRol !== 'USUARIO_FORO') {
            return HttpResponse.json({ detail: 'Solo se pueden suspender cuentas de usuario del foro' }, { status: 400 })
          }
          mensaje.autorActivo = false
          encontrado = true
        }
      }
    }
    if (!encontrado) {
      return HttpResponse.json({ detail: 'El usuario indicado no existe' }, { status: 404 })
    }
    return new HttpResponse(null, { status: 204 })
  }),
]
