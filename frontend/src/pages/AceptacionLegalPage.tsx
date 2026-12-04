import { Navigate } from 'react-router'
import { useSesion } from '../api/sesion'
import { FormularioAceptacionLegal } from '../features/auth/FormularioAceptacionLegal'
import { PANEL_POR_ROL } from '../features/auth/authApi'
import './LoginPage.css'

export function AceptacionLegalPage() {
  const sesion = useSesion()

  if (!sesion) {
    return <Navigate to="/login" replace />
  }

  if (!sesion.requiereAceptacionLegal) {
    return (
      <Navigate
        to={sesion.requiereCambioClave ? '/cambiar-clave' : PANEL_POR_ROL[sesion.rol]}
        replace
      />
    )
  }

  return (
    <section className="login-pagina">
      <FormularioAceptacionLegal />
    </section>
  )
}
