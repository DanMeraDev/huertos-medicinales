export const CENTRO_ECUADOR: [number, number] = [-1.5, -78.5]
export const ZOOM_ECUADOR = 6
export const ZOOM_MINIMO_ECUADOR = 5
export const LIMITES_ECUADOR: [[number, number], [number, number]] = [
  [-5.2, -92.4],
  [2, -75],
]

export function tieneCoordenadasEnEcuador(
  latitud: number | null,
  longitud: number | null,
): latitud is number {
  return (
    latitud !== null &&
    longitud !== null &&
    Number.isFinite(latitud) &&
    Number.isFinite(longitud) &&
    latitud >= LIMITES_ECUADOR[0][0] &&
    latitud <= LIMITES_ECUADOR[1][0] &&
    longitud >= LIMITES_ECUADOR[0][1] &&
    longitud <= LIMITES_ECUADOR[1][1]
  )
}
