import { useState } from 'react'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { BuscadorNombreBodega, type Opcion } from './BuscadorNombreBodega'

const OPCIONES: Opcion[] = [
  { id: 1, nombre: 'Pala' },
  { id: 2, nombre: 'Palanca' },
  { id: 3, nombre: 'Pala de punta' },
]

interface BuscadorDePruebaProps {
  buscar: (texto: string) => Promise<Opcion[]>
  onElegir?: (opcion: Opcion) => void
  deshabilitado?: boolean
}

function BuscadorDePrueba({ buscar, onElegir = vi.fn(), deshabilitado }: BuscadorDePruebaProps) {
  const [valor, setValor] = useState('')
  return (
    <BuscadorNombreBodega
      etiqueta="Nombre"
      valor={valor}
      onCambiarTexto={setValor}
      buscar={buscar}
      onElegir={(opcion) => {
        setValor(opcion.nombre)
        onElegir(opcion)
      }}
      deshabilitado={deshabilitado}
    />
  )
}

function crearBuscar(resultado: Opcion[]) {
  return vi.fn<(texto: string) => Promise<Opcion[]>>().mockResolvedValue(resultado)
}

function esperar(milisegundos: number) {
  return new Promise((resolver) => setTimeout(resolver, milisegundos))
}

function campoNombre() {
  return screen.getByRole('combobox', { name: 'Nombre' })
}

describe('BuscadorNombreBodega', () => {
  it('no busca con una sola letra', async () => {
    const buscar = crearBuscar(OPCIONES)
    render(<BuscadorDePrueba buscar={buscar} />)

    await userEvent.type(campoNombre(), 'p')
    await esperar(400)

    expect(buscar).not.toHaveBeenCalled()
    expect(screen.queryByRole('listbox')).not.toBeInTheDocument()
  })

  it('busca desde la segunda letra, una sola vez tras la espera, y muestra las coincidencias', async () => {
    const buscar = crearBuscar(OPCIONES)
    render(<BuscadorDePrueba buscar={buscar} />)

    await userEvent.type(campoNombre(), 'pa')

    expect(await screen.findByRole('option', { name: 'Pala' })).toBeInTheDocument()
    expect(screen.getAllByRole('option')).toHaveLength(3)
    expect(buscar).toHaveBeenCalledTimes(1)
    expect(buscar).toHaveBeenCalledWith('pa')
    expect(campoNombre()).toHaveAttribute('aria-expanded', 'true')
  })

  it('muestra como máximo 10 coincidencias', async () => {
    const muchas = Array.from({ length: 12 }, (_, indice) => ({ id: indice + 1, nombre: `Pala ${indice + 1}` }))
    render(<BuscadorDePrueba buscar={crearBuscar(muchas)} />)

    await userEvent.type(campoNombre(), 'pa')

    expect(await screen.findAllByRole('option')).toHaveLength(10)
  })

  it('recorre la lista con las flechas y elige con Enter', async () => {
    const buscar = crearBuscar(OPCIONES)
    const onElegir = vi.fn()
    render(<BuscadorDePrueba buscar={buscar} onElegir={onElegir} />)

    await userEvent.type(campoNombre(), 'pa')
    const opciones = await screen.findAllByRole('option')

    await userEvent.keyboard('{ArrowDown}{ArrowDown}{ArrowDown}{ArrowUp}')
    expect(campoNombre()).toHaveAttribute('aria-activedescendant', opciones[1].id)
    expect(opciones[1]).toHaveAttribute('aria-selected', 'true')

    await userEvent.keyboard('{Enter}')
    expect(onElegir).toHaveBeenCalledWith(OPCIONES[1])
    expect(campoNombre()).toHaveValue('Palanca')
    expect(screen.queryByRole('listbox')).not.toBeInTheDocument()

    await esperar(400)
    expect(buscar).toHaveBeenCalledTimes(1)
  })

  it('elige una coincidencia con un clic', async () => {
    const onElegir = vi.fn()
    render(<BuscadorDePrueba buscar={crearBuscar(OPCIONES)} onElegir={onElegir} />)

    await userEvent.type(campoNombre(), 'pa')
    await userEvent.click(await screen.findByRole('option', { name: 'Pala de punta' }))

    expect(onElegir).toHaveBeenCalledWith(OPCIONES[2])
    expect(campoNombre()).toHaveValue('Pala de punta')
  })

  it('cierra la lista con Escape sin elegir', async () => {
    const onElegir = vi.fn()
    render(<BuscadorDePrueba buscar={crearBuscar(OPCIONES)} onElegir={onElegir} />)

    await userEvent.type(campoNombre(), 'pa')
    await screen.findAllByRole('option')
    await userEvent.keyboard('{ArrowDown}{Escape}')

    expect(screen.queryByRole('listbox')).not.toBeInTheDocument()
    expect(campoNombre()).toHaveAttribute('aria-expanded', 'false')
    expect(campoNombre()).toHaveValue('pa')
    expect(onElegir).not.toHaveBeenCalled()
  })

  it('avisa cuando no hay coincidencias', async () => {
    render(<BuscadorDePrueba buscar={crearBuscar([])} />)

    await userEvent.type(campoNombre(), 'rastrillo')

    expect(await screen.findByText('Sin coincidencias en esta categoría')).toBeInTheDocument()
    expect(screen.queryByRole('option')).not.toBeInTheDocument()
  })

  it('bloquea el campo cuando está deshabilitado', () => {
    render(<BuscadorDePrueba buscar={crearBuscar(OPCIONES)} deshabilitado />)

    expect(campoNombre()).toBeDisabled()
  })
})
