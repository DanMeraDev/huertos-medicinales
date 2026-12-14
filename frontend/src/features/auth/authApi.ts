import { apiPost, apiPut } from '../../api/client'

export type Rol = 'TECNICO_SIS' | 'TECNICO_MSP' | 'RESPONSABLE_COMUNIDAD' | 'USUARIO_FORO'

export const PANEL_POR_ROL: Record<Rol, string> = {
  TECNICO_SIS: '/usuarios/nuevo',
  TECNICO_MSP: '/solicitudes',
  RESPONSABLE_COMUNIDAD: '/mi-comunidad',
  USUARIO_FORO: '/foro',
}

export interface LoginRequest {
  correo: string
  password: string
}

export interface LoginResponse {
  token: string
  tipoToken: string
  id: number
  correo: string
  nombreCompleto: string
  rol: Rol
  requiereCambioClave: boolean
  requiereAceptacionLegal: boolean
}

export const iniciarSesion = (credenciales: LoginRequest) =>
  apiPost<LoginResponse>('/publico/auth/login', credenciales)

export interface AceptarTerminosLegalesRequest {
  aceptaTerminos: boolean
  consentimientoDatos: boolean
  aceptaReglasForo: boolean
}

export const aceptarTerminosLegales = (datos: AceptarTerminosLegalesRequest) =>
  apiPut<void>('/usuarios/aceptacion-legal', datos)

export interface CambiarClaveRequest {
  passwordActual: string
  nuevaPassword: string
  confirmarPassword: string
}

export interface CambioClaveResponse {
  mensaje: string
  requiereCambioClave: boolean
}

export const cambiarClave = (datos: CambiarClaveRequest) =>
  apiPut<CambioClaveResponse>('/usuarios/cambiar-clave', datos)
