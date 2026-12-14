import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { beforeEach, describe, expect, it } from 'vitest'
import App from '../App'
import { cerrarSesion, guardarSesion } from '../api/sesion'
import { reiniciarMocksForo } from '../features/foro/foroMockHandlers'

function renderizarAppEn(ruta: string) {
  render(
    <MemoryRouter initialEntries={[ruta]}>
      <App />
    </MemoryRouter>,
  )
}

describe('RegistroForoPage y flujo en LoginPage', () => {
  beforeEach(() => {
    cerrarSesion()
    reiniciarMocksForo()
  })

  it('muestra el enlace Crear cuenta para el Foro en /login y lleva a /foro/registro', async () => {
    const usuario = userEvent.setup()
    renderizarAppEn('/login')

    const enlace = screen.getByRole('link', { name: 'Crear cuenta para el Foro' })
    expect(enlace).toHaveAttribute('href', '/foro/registro')

    await usuario.click(enlace)
    expect(
      screen.getByRole('heading', { level: 1, name: 'Crear cuenta para el Foro' }),
    ).toBeInTheDocument()
  })

  it('registra una cuenta en /foro/registro, lleva a /login y muestra la notificación de éxito', async () => {
    const usuario = userEvent.setup()
    renderizarAppEn('/foro/registro')

    await usuario.type(screen.getByLabelText('Nombre completo'), 'Lucía Gómez')
    await usuario.type(screen.getByLabelText('Correo electrónico'), 'lucia.gomez@correo.com')
    await usuario.type(screen.getByLabelText('Fecha de nacimiento'), '1997-08-20')
    await usuario.type(screen.getByLabelText('Contraseña'), 'ClaveSegura123')
    await usuario.type(screen.getByLabelText('Confirmar contraseña'), 'ClaveSegura123')
    await usuario.click(screen.getByLabelText('Acepto los Términos y Condiciones'))
    await usuario.click(
      screen.getByLabelText('Autorizo el tratamiento de mis datos personales (LOPDP)'),
    )
    await usuario.click(screen.getByLabelText('Acepto las Reglas de participación del Foro'))
    await usuario.click(screen.getByRole('button', { name: 'Crear cuenta' }))

    expect(await screen.findByRole('status')).toHaveTextContent(
      'Tu cuenta fue creada. Ya puedes iniciar sesión.',
    )
    expect(screen.getByRole('button', { name: 'Iniciar sesión' })).toBeInTheDocument()
  })

  it('redirige a /foro si un USUARIO_FORO ya autenticado entra a /foro/registro', async () => {
    guardarSesion({
      token: 'token-foro',
      rol: 'USUARIO_FORO',
      nombreCompleto: 'Ana Torres',
    })

    renderizarAppEn('/foro/registro')

    expect(
      await screen.findByText('Riego recomendado para manzanilla en sierra alta'),
    ).toBeInTheDocument()
    expect(
      screen.queryByRole('heading', { level: 1, name: 'Crear cuenta para el Foro' }),
    ).not.toBeInTheDocument()
  })

  it('redirige a /mi-comunidad si un RESPONSABLE_COMUNIDAD ya autenticado entra a /foro/registro', async () => {
    guardarSesion({
      token: 'token-responsable',
      rol: 'RESPONSABLE_COMUNIDAD',
      nombreCompleto: 'Rosa Quishpe',
    })

    renderizarAppEn('/foro/registro')

    expect(await screen.findByRole('heading', { name: 'Mi Comunidad' })).toBeInTheDocument()
    expect(
      screen.queryByRole('heading', { level: 1, name: 'Crear cuenta para el Foro' }),
    ).not.toBeInTheDocument()
  })
})
