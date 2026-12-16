import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { fechaHoyEcuador } from './fechas'

describe('fechaHoyEcuador', () => {
  beforeEach(() => {
    vi.useFakeTimers()
  })

  afterEach(() => {
    vi.useRealTimers()
  })

  it('a las 20:30 de Ecuador devuelve la fecha del mismo día', () => {
    vi.setSystemTime(new Date('2026-12-17T01:30:00Z'))

    expect(fechaHoyEcuador()).toBe('2026-12-16')
  })

  it('pasada la medianoche de Ecuador devuelve el día siguiente', () => {
    vi.setSystemTime(new Date('2026-12-17T05:00:00Z'))

    expect(fechaHoyEcuador()).toBe('2026-12-17')
  })
})
