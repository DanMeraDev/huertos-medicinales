import { Link, useLocation } from 'react-router'
import { Notificacion } from '../components/Notificacion'
import { LoginForm } from '../features/auth/LoginForm'
import './LoginPage.css'

interface EstadoLogin {
  mensajeExito?: string
}

function obtenerMensajeExito(estado: unknown): string | null {
  if (typeof estado !== 'object' || estado === null) {
    return null
  }
  const { mensajeExito } = estado as EstadoLogin
  return typeof mensajeExito === 'string' && mensajeExito.trim() ? mensajeExito : null
}

export function LoginPage() {
  const ubicacion = useLocation()
  const mensajeExito = obtenerMensajeExito(ubicacion.state)

  return (
    <section className="login-pagina">
      {mensajeExito && <Notificacion tipo="exito" mensaje={mensajeExito} />}
      <LoginForm />
      <p className="login-pie-foro">
        ¿Aún no tienes cuenta ciudadana?{' '}
        <Link to="/foro/registro" className="login-enlace-foro">
          Crear cuenta para el Foro
        </Link>
      </p>
    </section>
  )
}
