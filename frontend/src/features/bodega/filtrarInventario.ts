import { normalizarTexto } from './normalizarTexto'

export const TODAS_LAS_CATEGORIAS = 'TODAS'

export function filtrarInventario<T extends { nombre: string; categoria: string }>(
  items: T[],
  categoria: string,
  texto: string,
): T[] {
  const textoBuscado = normalizarTexto(texto)
  return items.filter(
    (item) =>
      (categoria === TODAS_LAS_CATEGORIAS || item.categoria === categoria) &&
      normalizarTexto(item.nombre).includes(textoBuscado),
  )
}
