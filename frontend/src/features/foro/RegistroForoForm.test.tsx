import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { http, HttpResponse } from 'msw'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { server } from '../../test/mocks/server'
import { reiniciarMocksForo } from './foroMockHandlers'
import { RegistroForoForm } from './RegistroForoForm'

async function llenarFormularioValido(
  usuario: ReturnType<typeof userEvent.setup>,
  overrides: {
    nombreCompleto?: string
    correo?: string
    fechaNacimiento?: string
    password?: string
    confirmarPassword?: string
    marcarCasillas?: boolean
  } = {},
) {
  const {
    nombreCompleto = 'María Fernanda Paredes',
    correo = 'maria.paredes@correo.com',
    fechaNacimiento = '1998-05-14',
    password = 'ClaveSegura123',
    confirmarPassword = 'ClaveSegura123',
    marcarCasillas = true,
  } = overrides

  if (nombreCompleto) {
    await usuario.type(screen.getByLabelText('Nombre completo'), nombreCompleto)
  }
  if (correo) {
    await usuario.type(screen.getByLabelText('Correo electrónico'), correo)
  }
  if (fechaNacimiento) {
    await usuario.type(screen.getByLabelText('Fecha de nacimiento'), fechaNacimiento)
  }
  if (password) {
    await usuario.type(screen.getByLabelText('Contraseña'), password)
  }
  if (confirmarPassword) {
    await usuario.type(screen.getByLabelText('Confirmar contraseña'), confirmarPassword)
  }
  if (marcarCasillas) {
    await usuario.click(screen.getByLabelText('Acepto los Términos y Condiciones'))
    await usuario.click(
      screen.getByLabelText('Autorizo el tratamiento de mis datos personales (LOPDP)'),
    )
    await usuario.click(screen.getByLabelText('Acepto las Reglas de participación del Foro'))
  }
}

describe('RegistroForoForm', () => {
  beforeEach(() => {
    reiniciarMocksForo()
  })

  it('muestra los 5 campos en orden, las 3 casillas legales sin marcar y el botón Crear cuenta', () => {
    render(<RegistroForoForm alRegistrar={vi.fn()} />)

    const nombre = screen.getByLabelText('Nombre completo')
    const correo = screen.getByLabelText('Correo electrónico')
    const fecha = screen.getByLabelText('Fecha de nacimiento')
    const clave = screen.getByLabelText('Contraseña')
    const confirmar = screen.getByLabelText('Confirmar contraseña')

    expect(nombre.compareDocumentPosition(correo) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy()
    expect(correo.compareDocumentPosition(fecha) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy()
    expect(fecha.compareDocumentPosition(clave) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy()
    expect(clave.compareDocumentPosition(confirmar) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy()

    expect(screen.getByLabelText('Acepto los Términos y Condiciones')).not.toBeChecked()
    expect(
      screen.getByLabelText('Autorizo el tratamiento de mis datos personales (LOPDP)'),
    ).not.toBeChecked()
    expect(
      screen.getByLabelText('Acepto las Reglas de participación del Foro'),
    ).not.toBeChecked()
    expect(screen.getByRole('button', { name: 'Crear cuenta' })).toBeInTheDocument()
  })

  it('abre los documentos legales en modal sin perder datos escritos ni marcar las casillas', async () => {
    const usuario = userEvent.setup()
    render(<RegistroForoForm alRegistrar={vi.fn()} />)

    await usuario.type(screen.getByLabelText('Nombre completo'), 'Carlos Andrade')
    await usuario.click(screen.getByRole('button', { name: 'Leer Términos y Condiciones' }))

    expect(screen.getByRole('dialog')).toBeInTheDocument()
    expect(screen.getByRole('heading', { name: /términos y condiciones/i })).toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: 'Cerrar' }))

    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
    expect(screen.getByLabelText('Nombre completo')).toHaveValue('Carlos Andrade')
    expect(screen.getByLabelText('Acepto los Términos y Condiciones')).not.toBeChecked()
  })

  it('muestra los mensajes exactos junto a cada campo y casilla cuando se envía vacío', async () => {
    const usuario = userEvent.setup()
    const alRegistrar = vi.fn()
    render(<RegistroForoForm alRegistrar={alRegistrar} />)

    await usuario.click(screen.getByRole('button', { name: 'Crear cuenta' }))

    expect(screen.getByText('El nombre completo es obligatorio')).toBeInTheDocument()
    expect(screen.getByText('El correo es obligatorio')).toBeInTheDocument()
    expect(screen.getByText('La fecha de nacimiento es obligatoria')).toBeInTheDocument()
    expect(screen.getByText('La contraseña es obligatoria')).toBeInTheDocument()
    expect(screen.getByText('La confirmación de la contraseña es obligatoria')).toBeInTheDocument()
    expect(screen.getByText('Debe aceptar los Términos y Condiciones')).toBeInTheDocument()
    expect(
      screen.getByText('Debe autorizar el tratamiento de datos personales bajo los términos de la LOPDP'),
    ).toBeInTheDocument()
    expect(screen.getByText('Debe aceptar las Reglas de participación del Foro')).toBeInTheDocument()
    expect(alRegistrar).not.toHaveBeenCalled()
  })

  it('valida formato de correo, menor de edad, contraseña débil y confirmación distinta conservando los datos', async () => {
    const usuario = userEvent.setup()
    const hoy = new Date()
    const anioMenor = hoy.getFullYear() - 16
    const fechaMenor = `${anioMenor}-01-15`

    render(<RegistroForoForm alRegistrar={vi.fn()} />)

    await llenarFormularioValido(usuario, {
      correo: 'correo-invalido',
      fechaNacimiento: fechaMenor,
      password: 'debil',
      confirmarPassword: 'otra',
    })
    await usuario.click(screen.getByRole('button', { name: 'Crear cuenta' }))

    expect(screen.getByText('Formato de correo inválido')).toBeInTheDocument()
    expect(
      screen.getByText('El usuario debe ser mayor de 18 años para ser registrado en la plataforma'),
    ).toBeInTheDocument()
    expect(
      screen.getByText(
        'La contraseña debe tener al menos 12 caracteres, incluyendo al menos una mayúscula, una minúscula y un número',
      ),
    ).toBeInTheDocument()
    expect(screen.getByText('La contraseña y su confirmación no coinciden')).toBeInTheDocument()
    expect(screen.getByLabelText('Nombre completo')).toHaveValue('María Fernanda Paredes')
    expect(screen.getByLabelText('Correo electrónico')).toHaveValue('correo-invalido')
  })

  it('registra al ciudadano y ejecuta alRegistrar al recibir 201 Created', async () => {
    const usuario = userEvent.setup()
    const alRegistrar = vi.fn()
    render(<RegistroForoForm alRegistrar={alRegistrar} />)

    await llenarFormularioValido(usuario)
    await usuario.click(screen.getByRole('button', { name: 'Crear cuenta' }))

    await waitFor(() => {
      expect(alRegistrar).toHaveBeenCalledTimes(1)
    })
  })

  it('muestra el error 409 de correo duplicado conservando los datos del formulario', async () => {
    const usuario = userEvent.setup()
    const alRegistrar = vi.fn()
    render(<RegistroForoForm alRegistrar={alRegistrar} />)

    await llenarFormularioValido(usuario, { correo: 'rosa@correo.com' })
    await usuario.click(screen.getByRole('button', { name: 'Crear cuenta' }))

    expect(await screen.findByRole('alert')).toHaveTextContent(
      'Ya existe un usuario registrado con el correo electrónico ingresado',
    )
    expect(screen.getByLabelText('Nombre completo')).toHaveValue('María Fernanda Paredes')
    expect(screen.getByLabelText('Correo electrónico')).toHaveValue('rosa@correo.com')
    expect(alRegistrar).not.toHaveBeenCalled()
  })

  it('muestra errores de servidor devueltos en ProblemDetail junto a cada campo', async () => {
    server.use(
      http.post('*/api/publico/foro/registro', () =>
        HttpResponse.json(
          {
            detail: 'Datos inválidos',
            errores: {
              correo: 'Formato de correo inválido',
              aceptaReglasForo: 'Debe aceptar las Reglas de participación del Foro',
            },
          },
          { status: 400 },
        ),
      ),
    )

    const usuario = userEvent.setup()
    render(<RegistroForoForm alRegistrar={vi.fn()} />)

    await llenarFormularioValido(usuario)
    await usuario.click(screen.getByRole('button', { name: 'Crear cuenta' }))

    expect(await screen.findByText('Formato de correo inválido')).toBeInTheDocument()
    expect(
      screen.getByText('Debe aceptar las Reglas de participación del Foro'),
    ).toBeInTheDocument()
  })
})
