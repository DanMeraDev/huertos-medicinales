import { raizNombre } from './raizNombre'

describe('raizNombre', () => {
  it('quita la "s" final', () => {
    expect(raizNombre('palas')).toBe('pala')
    expect(raizNombre('mangueras')).toBe('manguera')
  })

  it('quita el "es" final', () => {
    expect(raizNombre('azadones')).toBe('azadon')
  })

  it('deja igual un nombre en singular', () => {
    expect(raizNombre('pala')).toBe('pala')
  })

  it('trabaja sobre el nombre normalizado', () => {
    expect(raizNombre('  Azadones ')).toBe('azadon')
  })

  it('usa el nombre completo si quedarían menos de 2 letras', () => {
    expect(raizNombre('as')).toBe('as')
  })
})
