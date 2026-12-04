import { normalizarTexto } from './normalizarTexto'

const LETRAS_MINIMAS = 2
const TERMINACIONES_PLURAL = ['es', 's']

export function raizNombre(nombre: string): string {
  const normalizado = normalizarTexto(nombre)
  const terminacion = TERMINACIONES_PLURAL.find(
    (final) => normalizado.endsWith(final) && normalizado.length - final.length >= LETRAS_MINIMAS,
  )
  return terminacion ? normalizado.slice(0, -terminacion.length) : normalizado
}
