import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { http, HttpResponse } from 'msw'
import { MemoryRouter, Route, Routes } from 'react-router'
import { guardarSesion } from '../../api/sesion'
import { server } from '../../test/mocks/server'
import { FormularioAceptacionLegal } from './FormularioAceptacionLegal'

function renderizarAceptacion() {
  render(
    <MemoryRouter initialEntries={['/aceptacion-legal']}>
      <Routes>
        <Route path="/aceptacion-legal" element={<FormularioAceptacionLegal />} />
        <Route path="/cambiar-clave" element={<p>Cambio de clave</p>} />
        <Route path="/mi-comunidad" element={<p>Panel de la comunidad</p>} />
        <Route path="/login" element={<p>Pantalla de login</p>} />
      </Routes>
    </MemoryRouter>,
  )
}

describe('FormularioAceptacionLegal', () => {
  beforeEach(() => {
    localStorage.clear()
    guardarSesion({
      token: 'token-jwt',
      rol: 'RESPONSABLE_COMUNIDAD',
      nombreCompleto: 'Rosa Quishpe',
      requiereCambioClave: false,
      requiereAceptacionLegal: true,
    })
  })

  it('muestra a Kinti, el mensaje de convivencia y mantiene el botón deshabilitado hasta marcar las 3 casillas', async () => {
    const usuario = userEvent.setup()
    renderizarAceptacion()

    expect(screen.getByText('Antes de continuar, revisa y acepta nuestras reglas de convivencia')).toBeInTheDocument()
    const botonAceptar = screen.getByRole('button', { name: 'Aceptar y continuar' })
    expect(botonAceptar).toBeDisabled()

    await usuario.click(screen.getByLabelText(/Acepto los Términos y Condiciones de uso de Hampi Muyu/i))
    expect(botonAceptar).toBeDisabled()

    await usuario.click(screen.getByLabelText(/Autorizo el tratamiento de mis datos personales conforme a la LOPDP/i))
    expect(botonAceptar).toBeDisabled()

    await usuario.click(screen.getByLabelText(/Acepto las Reglas de participación del Foro Comunitario/i))
    expect(botonAceptar).toBeEnabled()
  })

  it('envía la aceptación legal al backend y redirige al panel del rol cuando no requiere cambio de clave', async () => {
    let cuerpoRecibido: unknown = null
    server.use(
      http.put('*/api/usuarios/aceptacion-legal', async ({ request }) => {
        cuerpoRecibido = await request.json()
        return new HttpResponse(null, { status: 204 })
      }),
    )
    const usuario = userEvent.setup()
    renderizarAceptacion()

    await usuario.click(screen.getByLabelText(/Acepto los Términos y Condiciones de uso de Hampi Muyu/i))
    await usuario.click(screen.getByLabelText(/Autorizo el tratamiento de mis datos personales conforme a la LOPDP/i))
    await usuario.click(screen.getByLabelText(/Acepto las Reglas de participación del Foro Comunitario/i))
    await usuario.click(screen.getByRole('button', { name: 'Aceptar y continuar' }))

    expect(await screen.findByText('Panel de la comunidad')).toBeInTheDocument()
    expect(cuerpoRecibido).toEqual({
      aceptaTerminos: true,
      consentimientoDatos: true,
      aceptaReglasForo: true,
    })
  })

  it('redirige a cambiar-clave tras aceptar si el usuario también requiere cambio de clave', async () => {
    guardarSesion({
      token: 'token-jwt',
      rol: 'RESPONSABLE_COMUNIDAD',
      nombreCompleto: 'Rosa Quishpe',
      requiereCambioClave: true,
      requiereAceptacionLegal: true,
    })
    server.use(http.put('*/api/usuarios/aceptacion-legal', () => new HttpResponse(null, { status: 204 })))
    const usuario = userEvent.setup()
    renderizarAceptacion()

    await usuario.click(screen.getByLabelText(/Acepto los Términos y Condiciones de uso de Hampi Muyu/i))
    await usuario.click(screen.getByLabelText(/Autorizo el tratamiento de mis datos personales conforme a la LOPDP/i))
    await usuario.click(screen.getByLabelText(/Acepto las Reglas de participación del Foro Comunitario/i))
    await usuario.click(screen.getByRole('button', { name: 'Aceptar y continuar' }))

    expect(await screen.findByText('Cambio de clave')).toBeInTheDocument()
  })

  it('cierra sesión y vuelve al login al pulsar Cerrar sesión', async () => {
    const usuario = userEvent.setup()
    renderizarAceptacion()

    await usuario.click(screen.getByRole('button', { name: 'Cerrar sesión' }))

    expect(screen.getByText('Pantalla de login')).toBeInTheDocument()
    expect(localStorage.getItem('token')).toBeNull()
  })

  it('abre el modal de lectura al pulsar Leer', async () => {
    const usuario = userEvent.setup()
    renderizarAceptacion()

    const botonesLeer = screen.getAllByRole('button', { name: /^Leer/i })
    await usuario.click(botonesLeer[1])

    expect(
      screen.getByRole('dialog', { name: 'Protección de Datos Personales (LOPDP)' }),
    ).toBeInTheDocument()
  })
})
