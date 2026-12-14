import { apiPost } from '../../api/client'

export interface RegistrarUsuarioForoRequest {
  nombreCompleto: string
  correo: string
  fechaNacimiento: string
  password: string
  confirmarPassword: string
  aceptaTerminos: boolean
  consentimientoDatos: boolean
  aceptaReglasForo: boolean
}

export interface UsuarioForoResponse {
  id: number
  nombreCompleto: string
  identificacion: string | null
  fechaNacimiento: string
  genero: string | null
  correo: string
  telefono: string | null
  rol: 'USUARIO_FORO'
  activo: boolean
  requiereCambioClave: boolean
  creadoEn: string
}

export const registrarUsuarioForo = (datos: RegistrarUsuarioForoRequest) =>
  apiPost<UsuarioForoResponse>('/publico/foro/registro', datos)
