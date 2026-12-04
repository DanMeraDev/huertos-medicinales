export function filtrarInventario<T extends { nombre: string; categoria: string }>(
  _items: T[],
  _categoria: string,
  _texto: string,
): T[] {
  return []
}
