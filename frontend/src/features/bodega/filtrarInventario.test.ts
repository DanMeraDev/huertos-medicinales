import { describe, expect, it } from 'vitest'
import { filtrarInventario } from './filtrarInventario'

const ITEMS = [
  { nombre: 'Azadón', categoria: 'HERRAMIENTA' },
  { nombre: 'Pala', categoria: 'HERRAMIENTA' },
  { nombre: 'Pala de punta', categoria: 'HERRAMIENTA' },
  { nombre: 'Tornillo', categoria: 'IMPLEMENTO' },
  { nombre: 'Papel de lija', categoria: 'IMPLEMENTO' },
]

function nombres(items: { nombre: string }[]) {
  return items.map((item) => item.nombre)
}

describe('filtrarInventario', () => {
  it('devuelve todos los registros con TODAS y sin texto', () => {
    expect(nombres(filtrarInventario(ITEMS, 'TODAS', ''))).toEqual([
      'Azadón',
      'Pala',
      'Pala de punta',
      'Tornillo',
      'Papel de lija',
    ])
  })

  it('filtra por categoría', () => {
    expect(nombres(filtrarInventario(ITEMS, 'IMPLEMENTO', ''))).toEqual(['Tornillo', 'Papel de lija'])
  })

  it('filtra por nombre que contiene el texto sin distinguir mayúsculas ni tildes', () => {
    expect(nombres(filtrarInventario(ITEMS, 'TODAS', 'AZADON'))).toEqual(['Azadón'])
    expect(nombres(filtrarInventario(ITEMS, 'TODAS', '  PALA '))).toEqual(['Pala', 'Pala de punta'])
    expect(nombres(filtrarInventario(ITEMS, 'TODAS', 'llo'))).toEqual(['Tornillo'])
  })

  it('combina la categoría con el texto', () => {
    expect(nombres(filtrarInventario(ITEMS, 'HERRAMIENTA', 'pa'))).toEqual(['Pala', 'Pala de punta'])
    expect(nombres(filtrarInventario(ITEMS, 'IMPLEMENTO', 'pala'))).toEqual([])
  })
})
