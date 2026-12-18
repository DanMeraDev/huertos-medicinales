import { describe, expect, it } from 'vitest'
import { formatearCantidadAbono, leerCantidadDecimal } from './formatearCantidadAbono'

describe('formatearCantidadAbono', () => {
  it('formatea cantidades enteras y decimales con su unidad sin ceros sobrantes', () => {
    expect(formatearCantidadAbono(25, 'KILOGRAMOS')).toBe('25 kg')
    expect(formatearCantidadAbono(35.5, 'KILOGRAMOS')).toBe('35.5 kg')
    expect(formatearCantidadAbono(20.25, 'LITROS')).toBe('20.25 L')
  })

  it('lee decimales con coma o punto', () => {
    expect(leerCantidadDecimal('10,5')).toBe(10.5)
    expect(leerCantidadDecimal('10.5')).toBe(10.5)
    expect(leerCantidadDecimal('  ')).toBeNull()
    expect(leerCantidadDecimal('abc')).toBeNull()
  })
})
