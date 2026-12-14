import { beforeEach, describe, expect, it } from 'vitest'
import { http, HttpResponse } from 'msw'
import { ApiError } from '../../api/client'
import { server } from '../../test/mocks/server'
import { registrarUsuarioForo, type RegistrarUsuarioForoRequest } from './foroAuthApi'
import { reiniciarMocksForo } from './foroMockHandlers'

const SOLICITUD_VALIDA: RegistrarUsuarioForoRequest = {
  nombreCompleto: 'María Fernanda Paredes',
  correo: 'maria.paredes@correo.com',
  fechaNacimiento: '1998-05-14',
  password: 'ClaveSegura123',
  confirmarPassword: 'ClaveSegura123',
  aceptaTerminos: true,
  consentimientoDatos: true,
  aceptaReglasForo: true,
}

describe('foroAuthApi', () => {
  beforeEach(() => {
    reiniciarMocksForo()
  })

  it('envía POST /api/publico/foro/registro sin campo rol y retorna el usuario creado', async () => {
    let cuerpoEnviado: Record<string, unknown> | null = null
    server.use(
      http.post('*/api/publico/foro/registro', async ({ request }) => {
        cuerpoEnviado = (await request.json()) as Record<string, unknown>
        return HttpResponse.json(
          {
            id: 41,
            nombreCompleto: 'María Fernanda Paredes',
            identificacion: null,
            fechaNacimiento: '1998-05-14',
            genero: null,
            correo: 'maria.paredes@correo.com',
            telefono: null,
            rol: 'USUARIO_FORO',
            activo: true,
            requiereCambioClave: false,
            creadoEn: '2026-12-13T18:00:00',
          },
          { status: 201 },
        )
      }),
    )

    const respuesta = await registrarUsuarioForo(SOLICITUD_VALIDA)

    expect(cuerpoEnviado).toEqual(SOLICITUD_VALIDA)
    expect(cuerpoEnviado).not.toHaveProperty('rol')
    expect(respuesta.rol).toBe('USUARIO_FORO')
    expect(respuesta.activo).toBe(true)
    expect(respuesta.requiereCambioClave).toBe(false)
    expect(respuesta.identificacion).toBeNull()
    expect(respuesta.genero).toBeNull()
    expect(respuesta.telefono).toBeNull()
    expect(respuesta).not.toHaveProperty('password')
  })

  it('responde 201 desde el handler MSW por defecto y rechaza el segundo intento con el mismo correo con 409', async () => {
    const creado = await registrarUsuarioForo(SOLICITUD_VALIDA)
    expect(creado.rol).toBe('USUARIO_FORO')
    expect(creado.correo).toBe('maria.paredes@correo.com')

    await expect(
      registrarUsuarioForo({
        ...SOLICITUD_VALIDA,
        correo: 'MARIA.PAREDES@CORREO.COM',
      }),
    ).rejects.toMatchObject({
      status: 409,
      message: 'Ya existe un usuario registrado con el correo electrónico ingresado',
    })
  })

  it('retorna 400 con errores por campo cuando faltan aceptaciones legales en el handler MSW', async () => {
    let errorCapturado: unknown = null
    try {
      await registrarUsuarioForo({
        ...SOLICITUD_VALIDA,
        aceptaTerminos: false,
        consentimientoDatos: false,
        aceptaReglasForo: false,
      })
    } catch (error) {
      errorCapturado = error
    }

    expect(errorCapturado).toBeInstanceOf(ApiError)
    const apiError = errorCapturado as ApiError
    expect(apiError.status).toBe(400)
    expect(apiError.errores).toEqual({
      aceptaTerminos: 'Debe aceptar los Términos y Condiciones',
      consentimientoDatos: 'Debe autorizar el tratamiento de datos personales bajo los términos de la LOPDP',
      aceptaReglasForo: 'Debe aceptar las Reglas de participación del Foro',
    })
  })
})
