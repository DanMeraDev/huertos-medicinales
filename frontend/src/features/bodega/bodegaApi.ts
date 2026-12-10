import { apiGet, apiPost, type PaginaResponse } from '../../api/client'
import type {
  AbonoResponse,
  BajaMaterialResponse,
  CategoriaAbono,
  CategoriaHerramienta,
  HerramientaResponse,
  IngresoAbonoResponse,
  IngresoHerramientaResponse,
  MaterialVegetalResponse,
  PlantaResumen,
  ReducirCantidadAbonoRequest,
  ReducirCantidadHerramientaRequest,
  RegistrarBajaMaterialRequest,
  RegistrarIngresoAbonoRequest,
  RegistrarIngresoHerramientaRequest,
  RegistrarMaterialVegetalRequest,
} from './types'

export function registrarMaterialVegetal(data: RegistrarMaterialVegetalRequest): Promise<MaterialVegetalResponse> {
  return apiPost<MaterialVegetalResponse>('/bodega/material-vegetal', data)
}

export async function obtenerPlantasActivas(): Promise<PlantaResumen[]> {
  const respuesta = await apiGet<PaginaResponse<PlantaResumen>>('/publico/plantas?page=0&size=100')
  return respuesta.contenido
}

export function obtenerInventarioPorComunidad(comunidadId: number): Promise<MaterialVegetalResponse[]> {
  return apiGet<MaterialVegetalResponse[]>(`/bodega/comunidades/${comunidadId}/material-vegetal`)
}

export function registrarBajaMaterial(
  id: number,
  data: RegistrarBajaMaterialRequest,
): Promise<BajaMaterialResponse> {
  return apiPost<BajaMaterialResponse>(`/bodega/material-vegetal/${id}/bajas`, data)
}

export function buscarCoincidenciasHerramienta(
  categoria: CategoriaHerramienta,
  texto: string,
): Promise<HerramientaResponse[]> {
  return apiGet<HerramientaResponse[]>(
    `/bodega/herramientas/coincidencias?categoria=${categoria}&texto=${encodeURIComponent(texto)}`,
  )
}

export function obtenerHerramientasPorComunidad(comunidadId: number): Promise<HerramientaResponse[]> {
  return apiGet<HerramientaResponse[]>(`/bodega/comunidades/${comunidadId}/herramientas`)
}

export function registrarIngresoHerramienta(
  data: RegistrarIngresoHerramientaRequest,
): Promise<IngresoHerramientaResponse> {
  return apiPost<IngresoHerramientaResponse>('/bodega/herramientas/ingresos', data)
}

export function reducirCantidadHerramienta(
  id: number,
  data: ReducirCantidadHerramientaRequest,
): Promise<HerramientaResponse> {
  return apiPost<HerramientaResponse>(`/bodega/herramientas/${id}/reducciones`, data)
}

export function buscarCoincidenciasAbono(
  categoria: CategoriaAbono,
  texto: string,
): Promise<AbonoResponse[]> {
  return apiGet<AbonoResponse[]>(
    `/bodega/abonos/coincidencias?categoria=${categoria}&texto=${encodeURIComponent(texto)}`,
  )
}

export function obtenerAbonosPorComunidad(comunidadId: number): Promise<AbonoResponse[]> {
  return apiGet<AbonoResponse[]>(`/bodega/comunidades/${comunidadId}/abonos`)
}

export function registrarIngresoAbono(
  data: RegistrarIngresoAbonoRequest,
): Promise<IngresoAbonoResponse> {
  return apiPost<IngresoAbonoResponse>('/bodega/abonos/ingresos', data)
}

export function reducirCantidadAbono(
  id: number,
  data: ReducirCantidadAbonoRequest,
): Promise<AbonoResponse> {
  return apiPost<AbonoResponse>(`/bodega/abonos/${id}/reducciones`, data)
}
