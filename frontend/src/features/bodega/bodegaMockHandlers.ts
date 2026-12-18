import { http, HttpResponse } from 'msw'
import { normalizarTexto } from './normalizarTexto'
import type {
  AbonoResponse,
  HerramientaResponse,
  MaterialVegetalResponse,
  ReducirCantidadAbonoRequest,
  ReducirCantidadHerramientaRequest,
  RegistrarBajaMaterialRequest,
  RegistrarIngresoAbonoRequest,
  RegistrarIngresoHerramientaRequest,
  RegistrarMaterialVegetalRequest,
} from './types'

export const mockHerramientas: HerramientaResponse[] = [
  { id: 1, comunidadId: 1, categoria: 'HERRAMIENTA', nombre: 'Pala', cantidad: 15, actualizadoEn: '2026-12-01T09:30:00' },
  { id: 2, comunidadId: 1, categoria: 'HERRAMIENTA', nombre: 'Azadón', cantidad: 4, actualizadoEn: '2026-12-01T09:30:00' },
  { id: 3, comunidadId: 1, categoria: 'IMPLEMENTO', nombre: 'Tornillo', cantidad: 120, actualizadoEn: '2026-12-01T09:30:00' },
  { id: 4, comunidadId: 1, categoria: 'IMPLEMENTO', nombre: 'Manguera', cantidad: 2, actualizadoEn: '2026-12-01T09:30:00' },
]

const herramientaSinStock: HerramientaResponse = {
  id: 5,
  comunidadId: 1,
  categoria: 'HERRAMIENTA',
  nombre: 'Machete',
  cantidad: 0,
  actualizadoEn: '2026-11-28T16:45:00',
}

export const mockInventarioHerramientas: HerramientaResponse[] = [...mockHerramientas, herramientaSinStock].sort(
  (a, b) => a.nombre.localeCompare(b.nombre, 'es'),
)

export const herramientasConErrorHandler = http.get('*/api/bodega/comunidades/:comunidadId/herramientas', () =>
  HttpResponse.json({ detail: 'Error interno del servidor' }, { status: 500 }),
)

function validarIngresoHerramienta(cuerpo: RegistrarIngresoHerramientaRequest): Record<string, string> {
  const errores: Record<string, string> = {}
  if (!cuerpo.categoria) {
    errores.categoria = 'La categoría es obligatoria'
  }
  if (!cuerpo.nombre.trim()) {
    errores.nombre = 'El nombre de la herramienta o implemento es obligatorio'
  } else if (cuerpo.nombre.length > 100) {
    errores.nombre = 'El nombre admite hasta 100 caracteres'
  }
  if (cuerpo.cantidadIngreso === null) {
    errores.cantidadIngreso = 'La cantidad de ingreso es obligatoria'
  } else if (cuerpo.cantidadIngreso < 1 || cuerpo.cantidadIngreso > 9999) {
    errores.cantidadIngreso = 'La cantidad de ingreso debe estar entre 1 y 9999'
  }
  return errores
}

export const mockAbonos: AbonoResponse[] = [
  {
    id: 1,
    comunidadId: 1,
    categoria: 'ABONO_ORGANICO',
    nombre: 'Bokashi',
    unidad: 'KILOGRAMOS',
    descripcion: 'Abono fermentado de uso general',
    cantidad: 25,
    actualizadoEn: '2026-12-01T09:30:00',
  },
  {
    id: 2,
    comunidadId: 1,
    categoria: 'ABONO_ORGANICO',
    nombre: 'Biol',
    unidad: 'LITROS',
    descripcion: 'Fertilizante foliar líquido',
    cantidad: 12,
    actualizadoEn: '2026-12-01T09:30:00',
  },
  {
    id: 3,
    comunidadId: 1,
    categoria: 'COMPOST',
    nombre: 'Compost de cocina',
    unidad: 'KILOGRAMOS',
    descripcion: 'Compost maduro tamizado',
    cantidad: 40,
    actualizadoEn: '2026-12-01T09:30:00',
  },
  {
    id: 4,
    comunidadId: 1,
    categoria: 'ABONO_ORGANICO',
    nombre: 'Estiércol seco',
    unidad: 'KILOGRAMOS',
    descripcion: 'Abono sólido en espera de reposición',
    cantidad: 0,
    actualizadoEn: '2026-11-28T16:45:00',
  },
]

export const DESCRIPCION_LARGA_ABONO =
  'Compost maduro de residuos de cocina y hojas secas, tamizado y listo para mezclar con la tierra de las camas de siembra'

export const mockInventarioAbonos: AbonoResponse[] = [
  {
    id: 11,
    comunidadId: 1,
    categoria: 'ABONO_ORGANICO',
    nombre: 'Biol de alfalfa',
    unidad: 'LITROS',
    descripcion: 'Abono foliar líquido',
    cantidad: 20,
    actualizadoEn: '2026-12-02T08:15:00',
  },
  {
    id: 12,
    comunidadId: 1,
    categoria: 'ABONO_ORGANICO',
    nombre: 'Bokashi',
    unidad: 'KILOGRAMOS',
    descripcion: 'Abono fermentado de uso general',
    cantidad: 0,
    actualizadoEn: '2026-11-28T16:45:00',
  },
  {
    id: 13,
    comunidadId: 1,
    categoria: 'COMPOST',
    nombre: 'Compost de cocina',
    unidad: 'KILOGRAMOS',
    descripcion: DESCRIPCION_LARGA_ABONO,
    cantidad: 12.75,
    actualizadoEn: '2026-12-01T09:30:00',
  },
  {
    id: 14,
    comunidadId: 1,
    categoria: 'COMPOST',
    nombre: 'Compost húmedo',
    unidad: 'KILOGRAMOS',
    descripcion: null,
    cantidad: 8,
    actualizadoEn: '2026-12-01T09:30:00',
  },
  {
    id: 15,
    comunidadId: 1,
    categoria: 'ABONO_ORGANICO',
    nombre: 'Humus de lombriz',
    unidad: 'KILOGRAMOS',
    descripcion: 'Humus sólido tamizado',
    cantidad: 35.5,
    actualizadoEn: '2026-12-03T19:00:00',
  },
]

export const abonosConErrorHandler = http.get('*/api/bodega/comunidades/:comunidadId/abonos', () =>
  HttpResponse.json({ detail: 'Error interno del servidor' }, { status: 500 }),
)

function validarIngresoAbono(cuerpo: RegistrarIngresoAbonoRequest): Record<string, string> {
  const errores: Record<string, string> = {}
  if (!cuerpo.categoria) {
    errores.categoria = 'La categoría es obligatoria'
  }
  if (!cuerpo.nombre.trim()) {
    errores.nombre = 'El nombre del abono o compost es obligatorio'
  } else if (cuerpo.nombre.length > 100) {
    errores.nombre = 'El nombre admite hasta 100 caracteres'
  }
  if (!cuerpo.unidad) {
    errores.unidad = 'La unidad es obligatoria'
  }
  if (cuerpo.descripcion && cuerpo.descripcion.length > 300) {
    errores.descripcion = 'La descripción admite hasta 300 caracteres'
  }
  if (cuerpo.cantidadIngreso === null) {
    errores.cantidadIngreso = 'La cantidad de ingreso es obligatoria'
  } else if (cuerpo.cantidadIngreso <= 0 || cuerpo.cantidadIngreso > 9999.99) {
    errores.cantidadIngreso = 'La cantidad de ingreso debe ser mayor a 0 y menor o igual a 9999.99'
  } else if (Math.round(cuerpo.cantidadIngreso * 100) !== cuerpo.cantidadIngreso * 100) {
    errores.cantidadIngreso = 'La cantidad admite hasta 2 decimales'
  }
  return errores
}

export const mockInventarioBodega: MaterialVegetalResponse[] = [
  {
    id: 1,
    comunidadId: 1,
    plantaId: 1,
    nombreComunPlanta: 'Manzanilla',
    nombreCientificoPlanta: 'Matricaria chamomilla',
    tipoMaterial: 'SEMILLAS',
    cantidadDisponible: 500,
    unidadMedida: 'GRAMOS',
    loteOrigen: 'Lote MZ-2026-A',
    fechaIngreso: '2026-11-10',
  },
  {
    id: 2,
    comunidadId: 1,
    plantaId: 2,
    nombreComunPlanta: 'Menta',
    nombreCientificoPlanta: 'Mentha spicata',
    tipoMaterial: 'ESQUEJES',
    cantidadDisponible: 25,
    unidadMedida: 'UNIDADES',
    loteOrigen: 'Donación vivero local',
    fechaIngreso: '2026-11-11',
  },
]

export const bodegaMockHandlers = [
  http.get('*/api/bodega/comunidades/:comunidadId/material-vegetal', ({ params }) => {
    const comunidadId = Number(params.comunidadId)
    if (comunidadId === 999) {
      return HttpResponse.json(
        { detail: 'No tiene permisos para consultar el inventario de otra comunidad' },
        { status: 403 },
      )
    }
    if (comunidadId === 2) {
      return HttpResponse.json([])
    }
    return HttpResponse.json(
      mockInventarioBodega.map((item) => ({ ...item, comunidadId })),
    )
  }),

  http.post('*/api/bodega/material-vegetal', async ({ request }) => {
    const cuerpo = (await request.json()) as RegistrarMaterialVegetalRequest

    if (!cuerpo.cantidad || cuerpo.cantidad <= 0) {
      return HttpResponse.json(
        {
          detail: 'La cantidad debe ser mayor a cero',
          errores: { cantidad: 'La cantidad debe ser mayor a cero' },
        },
        { status: 400 },
      )
    }

    if (cuerpo.plantaId === 999) {
      return HttpResponse.json(
        { detail: 'La planta seleccionada no existe en el catálogo' },
        { status: 404 },
      )
    }

    return HttpResponse.json(
      {
        id: 101,
        comunidadId: 1,
        plantaId: cuerpo.plantaId,
        nombreComunPlanta: cuerpo.plantaId === 2 ? 'Menta' : 'Manzanilla',
        nombreCientificoPlanta: cuerpo.plantaId === 2 ? 'Mentha spicata' : 'Matricaria chamomilla',
        tipoMaterial: cuerpo.tipoMaterial,
        cantidadDisponible: cuerpo.cantidad,
        unidadMedida: cuerpo.unidadMedida,
        loteOrigen: cuerpo.loteOrigen ?? '',
        fechaIngreso: cuerpo.fechaIngreso,
      },
      { status: 201 },
    )
  }),

  http.post('*/api/bodega/material-vegetal/:id/bajas', async ({ params, request }) => {
    const id = Number(params.id)
    const cuerpo = (await request.json()) as RegistrarBajaMaterialRequest

    if (!cuerpo.cantidadBaja || cuerpo.cantidadBaja <= 0) {
      return HttpResponse.json(
        { detail: 'La cantidad a dar de baja debe ser mayor a cero' },
        { status: 400 },
      )
    }

    if (!cuerpo.causaFracaso) {
      return HttpResponse.json(
        { detail: 'Debe seleccionar una causa de fracaso válida para el registro de la baja' },
        { status: 400 },
      )
    }

    if (id === 999) {
      return HttpResponse.json(
        { detail: 'El material vegetal indicado no existe en bodega' },
        { status: 404 },
      )
    }

    const itemExistente = mockInventarioBodega.find((item) => item.id === id)
    if (itemExistente && cuerpo.cantidadBaja > itemExistente.cantidadDisponible) {
      return HttpResponse.json(
        { detail: 'La cantidad a dar de baja supera el stock disponible en bodega' },
        { status: 400 },
      )
    }

    return HttpResponse.json(
      {
        id: 501,
        bodegaMaterialId: id,
        cantidadBaja: cuerpo.cantidadBaja,
        causaFracaso: cuerpo.causaFracaso,
        observacion: cuerpo.observacion,
        fechaBaja: '2026-11-12T10:00:00',
      },
      { status: 201 },
    )
  }),

  http.get('*/api/bodega/comunidades/:comunidadId/herramientas', ({ params }) => {
    const comunidadId = Number(params.comunidadId)
    if (comunidadId === 2) {
      return HttpResponse.json([])
    }
    return HttpResponse.json(mockInventarioHerramientas.map((herramienta) => ({ ...herramienta, comunidadId })))
  }),

  http.get('*/api/bodega/comunidades/:comunidadId/abonos', ({ params }) => {
    const comunidadId = Number(params.comunidadId)
    if (comunidadId === 2) {
      return HttpResponse.json([])
    }
    return HttpResponse.json(mockInventarioAbonos.map((abono) => ({ ...abono, comunidadId })))
  }),

  http.get('*/api/bodega/herramientas/coincidencias', ({ request }) => {
    const parametros = new URL(request.url).searchParams
    const categoria = parametros.get('categoria')
    const texto = normalizarTexto(parametros.get('texto') ?? '')
    if (texto.length < 2) {
      return HttpResponse.json([])
    }
    return HttpResponse.json(
      mockInventarioHerramientas
        .filter((herramienta) => herramienta.categoria === categoria)
        .filter((herramienta) => normalizarTexto(herramienta.nombre).includes(texto))
        .slice(0, 10),
    )
  }),

  http.post('*/api/bodega/herramientas/ingresos', async ({ request }) => {
    const cuerpo = (await request.json()) as RegistrarIngresoHerramientaRequest
    const errores = validarIngresoHerramienta(cuerpo)
    if (Object.keys(errores).length > 0) {
      return HttpResponse.json({ detail: 'Datos no válidos', errores }, { status: 400 })
    }

    const existente = mockHerramientas.find(
      (herramienta) =>
        herramienta.categoria === cuerpo.categoria &&
        normalizarTexto(herramienta.nombre) === normalizarTexto(cuerpo.nombre),
    )
    if (existente) {
      return HttpResponse.json({
        herramienta: { ...existente, cantidad: existente.cantidad + Number(cuerpo.cantidadIngreso) },
        nueva: false,
      })
    }

    return HttpResponse.json(
      {
        herramienta: {
          id: 100,
          comunidadId: 1,
          categoria: cuerpo.categoria,
          nombre: cuerpo.nombre.trim().replace(/\s+/g, ' '),
          cantidad: cuerpo.cantidadIngreso,
          actualizadoEn: '2026-12-03T10:00:00',
        },
        nueva: true,
      },
      { status: 201 },
    )
  }),

  http.get('*/api/bodega/abonos/coincidencias', ({ request }) => {
    const parametros = new URL(request.url).searchParams
    const categoria = parametros.get('categoria')
    const texto = normalizarTexto(parametros.get('texto') ?? '')
    if (texto.length < 2) {
      return HttpResponse.json([])
    }
    return HttpResponse.json(
      mockAbonos
        .filter((abono) => abono.categoria === categoria)
        .filter((abono) => normalizarTexto(abono.nombre).includes(texto))
        .slice(0, 10),
    )
  }),

  http.post('*/api/bodega/abonos/ingresos', async ({ request }) => {
    const cuerpo = (await request.json()) as RegistrarIngresoAbonoRequest
    const errores = validarIngresoAbono(cuerpo)
    if (Object.keys(errores).length > 0) {
      return HttpResponse.json({ detail: 'Datos no válidos', errores }, { status: 400 })
    }

    const existente = mockAbonos.find(
      (abono) =>
        abono.categoria === cuerpo.categoria &&
        normalizarTexto(abono.nombre) === normalizarTexto(cuerpo.nombre),
    )
    if (existente) {
      return HttpResponse.json({
        abono: {
          ...existente,
          cantidad: Number((existente.cantidad + Number(cuerpo.cantidadIngreso)).toFixed(2)),
        },
        nueva: false,
      })
    }

    return HttpResponse.json(
      {
        abono: {
          id: 200,
          comunidadId: 1,
          categoria: cuerpo.categoria,
          nombre: cuerpo.nombre.trim().replace(/\s+/g, ' '),
          unidad: cuerpo.unidad,
          descripcion: cuerpo.descripcion.trim() || null,
          cantidad: cuerpo.cantidadIngreso,
          actualizadoEn: '2026-12-03T10:00:00',
        },
        nueva: true,
      },
      { status: 201 },
    )
  }),

  http.post('*/api/bodega/herramientas/:id/reducciones', async ({ params, request }) => {
    const id = Number(params.id)
    const cuerpo = (await request.json()) as ReducirCantidadHerramientaRequest
    const herramienta = mockInventarioHerramientas.find((item) => item.id === id)
    if (!herramienta) {
      return HttpResponse.json(
        { detail: 'La herramienta o implemento no existe en la bodega de tu comunidad' },
        { status: 404 },
      )
    }
    if (!cuerpo.cantidadReducir) {
      return HttpResponse.json(
        { detail: 'Datos no válidos', errores: { cantidadReducir: 'La cantidad a reducir es obligatoria' } },
        { status: 400 },
      )
    }
    if (cuerpo.cantidadReducir < 1) {
      return HttpResponse.json(
        { detail: 'Datos no válidos', errores: { cantidadReducir: 'La cantidad a reducir debe ser al menos 1' } },
        { status: 400 },
      )
    }
    if (cuerpo.cantidadReducir > herramienta.cantidad) {
      return HttpResponse.json(
        { detail: `Solo hay ${herramienta.cantidad} en bodega. No se puede reducir más de esa cantidad` },
        { status: 400 },
      )
    }
    return HttpResponse.json({
      ...herramienta,
      cantidad: herramienta.cantidad - cuerpo.cantidadReducir,
    })
  }),

  http.post('*/api/bodega/abonos/:id/reducciones', async ({ params, request }) => {
    const id = Number(params.id)
    const cuerpo = (await request.json()) as ReducirCantidadAbonoRequest
    const abono = mockAbonos.find((item) => item.id === id)
    if (!abono) {
      return HttpResponse.json(
        { detail: 'El abono o compost no existe en la bodega de tu comunidad' },
        { status: 404 },
      )
    }
    if (cuerpo.cantidadReducir === null || cuerpo.cantidadReducir === undefined) {
      return HttpResponse.json(
        { detail: 'Datos no válidos', errores: { cantidadReducir: 'La cantidad a reducir es obligatoria' } },
        { status: 400 },
      )
    }
    if (cuerpo.cantidadReducir <= 0) {
      return HttpResponse.json(
        { detail: 'Datos no válidos', errores: { cantidadReducir: 'La cantidad a reducir debe ser mayor a 0' } },
        { status: 400 },
      )
    }
    if (Math.round(cuerpo.cantidadReducir * 100) !== cuerpo.cantidadReducir * 100) {
      return HttpResponse.json(
        { detail: 'Datos no válidos', errores: { cantidadReducir: 'La cantidad admite hasta 2 decimales' } },
        { status: 400 },
      )
    }
    if (cuerpo.cantidadReducir > abono.cantidad) {
      const unidad = abono.unidad === 'KILOGRAMOS' ? 'kg' : 'L'
      const cantidad = Number(abono.cantidad.toFixed(2))
      return HttpResponse.json(
        { detail: `Solo hay ${cantidad} ${unidad} en bodega. No se puede reducir más de esa cantidad` },
        { status: 400 },
      )
    }
    return HttpResponse.json({
      ...abono,
      cantidad: Number((abono.cantidad - cuerpo.cantidadReducir).toFixed(2)),
    })
  }),
]
