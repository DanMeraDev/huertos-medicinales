import { normalizarTexto } from './normalizarTexto'

describe('normalizarTexto', () => {
  it('quita las tildes', () => {
    expect(normalizarTexto('Azadón')).toBe('azadon')
    expect(normalizarTexto('Palá')).toBe('pala')
  })

  it('pasa a minúsculas', () => {
    expect(normalizarTexto('PALA')).toBe('pala')
  })

  it('une los espacios repetidos y quita los de los extremos', () => {
    expect(normalizarTexto('  Pala   de  punta ')).toBe('pala de punta')
  })
})
