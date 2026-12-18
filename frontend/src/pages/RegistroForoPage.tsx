import { Navigate, useNavigate } from 'react-router'
import { useSesion } from '../api/sesion'
import { PANEL_POR_ROL } from '../features/auth/authApi'
import { RegistroForoForm } from '../features/foro/RegistroForoForm'
import './LoginPage.css'

export function RegistroForoPage() {
  const sesion = useSesion()
  const navegar = useNavigate()

  if (sesion) {
    return <Navigate to={PANEL_POR_ROL[sesion.rol]} replace />
  }

  return (
    <section className="login-pagina">
      <RegistroForoForm
        alRegistrar={() =>
          navegar('/login', {
            state: { mensajeExito: 'Tu cuenta fue creada. Ya puedes iniciar sesión.' },
          })
        }
      />
    </section>
  )
}
