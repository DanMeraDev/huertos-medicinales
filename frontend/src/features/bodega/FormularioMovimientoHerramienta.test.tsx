import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { http, HttpResponse } from 'msw'
import { MemoryRouter } from 'react-router'
import { server } from '../../test/mocks/server'
import { FormularioMovimientoHerramienta } from './FormularioMovimientoHerramienta'

function renderizar() {
  render(
    <MemoryRouter>
      <FormularioMovimientoHerramienta modo="INGRESO" />
    </MemoryRouter>,
  )
}

function campoCategoria() {
  return screen.getByLabelText('Categoría')
}

function campoNombre() {
  return screen.getByRole('combobox', { name: 'Nombre' })
}

function campoCantidadActual() {
  return screen.getByLabelText('Cantidad actual')
}

function campoCantidadIngreso() {
  return screen.getByLabelText('Cantidad de ingreso')
}

async function escribirHerramienta(nombre: string) {
  await userEvent.selectOptions(campoCategoria(), 'HERRAMIENTA')
  await userEvent.type(campoNombre(), nombre)
}

async function elegirPala() {
  await escribirHerramienta('pa')
  await userEvent.click(await screen.findByRole('option', { name: 'Pala' }))
}

async function registrar() {
  await userEvent.click(screen.getByRole('button', { name: 'Registrar ingreso' }))
}

describe('FormularioMovimientoHerramienta', () => {
  it('habilita solo la categoría y el nombre hasta tener un nombre', async () => {
    renderizar()

    expect(campoCategoria()).toBeEnabled()
    expect(campoNombre()).toBeEnabled()
    expect(campoCantidadActual()).toBeDisabled()
    expect(campoCantidadIngreso()).toBeDisabled()

    await escribirHerramienta('Rastrillo')

    expect(campoCantidadActual()).toBeEnabled()
    expect(campoCantidadActual()).toHaveAttribute('readonly')
    expect(campoCantidadIngreso()).toBeEnabled()
  })

  it('al cambiar la categoría limpia el nombre y vuelve a bloquear las cantidades', async () => {
    renderizar()
    await escribirHerramienta('Pala')

    await userEvent.selectOptions(campoCategoria(), 'IMPLEMENTO')

    expect(campoNombre()).toHaveValue('')
    expect(campoCantidadActual()).toBeDisabled()
    expect(campoCantidadIngreso()).toBeDisabled()
  })

  it('al elegir una coincidencia muestra la cantidad actual y el total que quedará', async () => {
    renderizar()

    await elegirPala()

    expect(campoNombre()).toHaveValue('Pala')
    expect(campoCantidadActual()).toHaveValue('15')
    expect(screen.queryByText('Nueva herramienta')).not.toBeInTheDocument()

    await userEvent.type(campoCantidadIngreso(), '1')

    expect(screen.getByText('Quedarán 16 en bodega')).toBeInTheDocument()
  })

  it('usa la cantidad del registro existente cuando el nombre coincide aunque no se elija de la lista', async () => {
    renderizar()

    await escribirHerramienta('pala')

    await waitFor(() => expect(campoCantidadActual()).toHaveValue('15'))
    expect(screen.queryByText('Nueva herramienta')).not.toBeInTheDocument()
  })

  it('marca un nombre sin coincidencias como nueva herramienta con cantidad actual 0', async () => {
    renderizar()

    await escribirHerramienta('Rastrillo')

    expect(await screen.findByText('Sin coincidencias en esta categoría')).toBeInTheDocument()
    expect(screen.getByText('Nueva herramienta')).toBeInTheDocument()
    expect(campoCantidadActual()).toHaveValue('0')

    await userEvent.type(campoCantidadIngreso(), '3')

    expect(screen.getByText('Quedarán 3 en bodega')).toBeInTheDocument()
  })

  it('suma a una herramienta existente, avisa con el enlace al inventario y limpia el formulario', async () => {
    renderizar()
    await elegirPala()
    await userEvent.type(campoCantidadIngreso(), '1')

    await registrar()

    expect(await screen.findByRole('status')).toHaveTextContent('Ingreso registrado: Pala, 16 en bodega')
    expect(screen.getByRole('link', { name: 'Ver inventario' })).toHaveAttribute(
      'href',
      '/bodega/inventario?pestana=herramientas',
    )
    expect(campoCategoria()).toHaveValue('')
    expect(campoNombre()).toHaveValue('')
    expect(campoCantidadIngreso()).toHaveValue(null)
    expect(campoCantidadIngreso()).toBeDisabled()
  })

  it('crea una herramienta nueva y avisa con su cantidad', async () => {
    renderizar()
    await escribirHerramienta('Rastrillo')
    await userEvent.type(campoCantidadIngreso(), '3')

    await registrar()

    expect(await screen.findByRole('status')).toHaveTextContent('Rastrillo registrado en bodega: 3')
    expect(screen.getByRole('link', { name: 'Ver inventario' })).toBeInTheDocument()
  })

  it('pide confirmar cuando el nombre nuevo se parece a uno existente', async () => {
    renderizar()
    await escribirHerramienta('Palas')
    await userEvent.type(campoCantidadIngreso(), '1')

    await registrar()

    const dialogo = await screen.findByRole('dialog')
    expect(dialogo).toHaveTextContent('Ya tienes registrado algo parecido: Pala')
    expect(dialogo).toHaveTextContent('¿Es una herramienta distinta?')
    expect(screen.getByRole('button', { name: 'Usar Pala' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Sí, es distinta' })).toBeInTheDocument()
    expect(screen.queryByRole('status')).not.toBeInTheDocument()
  })

  it('"Usar Pala" cambia al registro existente sin guardar', async () => {
    renderizar()
    await escribirHerramienta('Palas')
    await userEvent.type(campoCantidadIngreso(), '1')
    await registrar()

    await userEvent.click(await screen.findByRole('button', { name: 'Usar Pala' }))

    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
    expect(campoNombre()).toHaveValue('Pala')
    expect(campoCantidadActual()).toHaveValue('15')
    expect(screen.getByText('Quedarán 16 en bodega')).toBeInTheDocument()
    expect(screen.queryByRole('status')).not.toBeInTheDocument()
  })

  it('"Sí, es distinta" crea la herramienta nueva', async () => {
    renderizar()
    await escribirHerramienta('Palas')
    await userEvent.type(campoCantidadIngreso(), '2')
    await registrar()

    await userEvent.click(await screen.findByRole('button', { name: 'Sí, es distinta' }))

    expect(await screen.findByRole('status')).toHaveTextContent('Palas registrado en bodega: 2')
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
  })

  it('muestra junto a cada campo los errores de validación del back', async () => {
    renderizar()

    await registrar()

    expect(await screen.findByText('La categoría es obligatoria')).toBeInTheDocument()
    expect(screen.getByText('El nombre de la herramienta o implemento es obligatorio')).toBeInTheDocument()
    expect(screen.getByText('La cantidad de ingreso es obligatoria')).toBeInTheDocument()
  })

  it('muestra el error de rango del back sin borrar los datos', async () => {
    renderizar()
    await escribirHerramienta('Rastrillo')
    await userEvent.type(campoCantidadIngreso(), '10000')

    await registrar()

    expect(await screen.findByText('La cantidad de ingreso debe estar entre 1 y 9999')).toBeInTheDocument()
    expect(campoCategoria()).toHaveValue('HERRAMIENTA')
    expect(campoNombre()).toHaveValue('Rastrillo')
    expect(campoCantidadIngreso()).toHaveValue(10000)
  })

  it.each([
    [404, 'No existe una comunidad asociada al usuario'],
    [409, 'Esta herramienta se acaba de registrar. Vuelve a buscarla para sumar el ingreso'],
  ])('muestra el error %i del back como notificación sin borrar los datos', async (estado, mensaje) => {
    server.use(
      http.post('*/api/bodega/herramientas/ingresos', () =>
        HttpResponse.json({ detail: mensaje }, { status: estado }),
      ),
    )
    renderizar()
    await escribirHerramienta('Rastrillo')
    await userEvent.type(campoCantidadIngreso(), '3')

    await registrar()

    expect(await screen.findByRole('alert')).toHaveTextContent(mensaje)
    expect(campoNombre()).toHaveValue('Rastrillo')
    expect(campoCantidadIngreso()).toHaveValue(3)
  })
})

describe('FormularioMovimientoHerramienta en modo REDUCCION', () => {
  function renderizarReduccion() {
    render(
      <MemoryRouter>
        <FormularioMovimientoHerramienta modo="REDUCCION" />
      </MemoryRouter>,
    )
  }

  function campoCantidadReducir() {
    return screen.getByLabelText('Cantidad a reducir')
  }

  async function pulsarReducir() {
    await userEvent.click(screen.getByRole('button', { name: 'Reducir cantidad' }))
  }

  it('mantiene cantidades bloqueadas hasta elegir de la lista y no muestra "Nueva herramienta"', async () => {
    renderizarReduccion()

    expect(campoCantidadActual()).toBeDisabled()
    expect(campoCantidadReducir()).toBeDisabled()

    await escribirHerramienta('Rastrillo')

    expect(screen.queryByText('Nueva herramienta')).not.toBeInTheDocument()
    expect(campoCantidadActual()).toBeDisabled()
    expect(campoCantidadReducir()).toBeDisabled()

    await userEvent.selectOptions(campoCategoria(), 'IMPLEMENTO')
    expect(campoNombre()).toHaveValue('')
    expect(campoCantidadActual()).toBeDisabled()
  })

  it('exige elegir una herramienta de la lista al enviar', async () => {
    renderizarReduccion()

    await escribirHerramienta('Pala')
    await pulsarReducir()

    expect(await screen.findByText('Elige una herramienta o implemento de la lista')).toBeInTheDocument()
  })

  it('bloquea la cantidad a reducir si la herramienta tiene cantidad 0', async () => {
    renderizarReduccion()

    await userEvent.selectOptions(campoCategoria(), 'HERRAMIENTA')
    await userEvent.type(campoNombre(), 'ma')
    await userEvent.click(await screen.findByRole('option', { name: 'Machete' }))

    expect(campoCantidadActual()).toHaveValue('0')
    expect(campoCantidadReducir()).toBeDisabled()
    expect(screen.getByText('No hay unidades en bodega para reducir')).toBeInTheDocument()
  })

  it('muestra vista previa con resta, confirmación con Cancelar y confirma la reducción', async () => {
    renderizarReduccion()
    await elegirPala()

    await userEvent.type(campoCantidadReducir(), '3')
    expect(screen.getByText('Quedarán 12 en bodega')).toBeInTheDocument()

    await pulsarReducir()
    expect(screen.getByRole('dialog')).toHaveTextContent('¿Reducir 3 de Pala? Quedarán 12 en bodega.')

    await userEvent.click(screen.getByRole('button', { name: 'Cancelar' }))
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
    expect(campoNombre()).toHaveValue('Pala')
    expect(campoCantidadReducir()).toHaveValue(3)

    await pulsarReducir()
    await userEvent.click(screen.getByRole('button', { name: 'Confirmar' }))

    expect(await screen.findByText('Cantidad reducida: Pala, 12 en bodega')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Ver inventario' })).toHaveAttribute(
      'href',
      '/bodega/inventario?pestana=herramientas',
    )
    expect(campoCategoria()).toHaveValue('')
    expect(campoNombre()).toHaveValue('')
  })

  it('si el back responde 400 por superar la cantidad actual muestra el error y actualiza la cantidad', async () => {
    server.use(
      http.get('*/api/bodega/herramientas/coincidencias', ({ request }) => {
        const texto = new URL(request.url).searchParams.get('texto') ?? ''
        const cantidad = texto === 'Pala' ? 10 : 15
        return HttpResponse.json([
          { id: 1, comunidadId: 1, categoria: 'HERRAMIENTA', nombre: 'Pala', cantidad, actualizadoEn: '2026-12-01T09:30:00' },
        ])
      }),
      http.post('*/api/bodega/herramientas/:id/reducciones', () =>
        HttpResponse.json(
          { detail: 'Solo hay 10 en bodega. No se puede reducir más de esa cantidad' },
          { status: 400 },
        ),
      ),
    )

    renderizarReduccion()
    await elegirPala()
    await userEvent.type(campoCantidadReducir(), '12')
    await pulsarReducir()
    await userEvent.click(screen.getByRole('button', { name: 'Confirmar' }))

    expect(
      await screen.findByText('Solo hay 10 en bodega. No se puede reducir más de esa cantidad'),
    ).toBeInTheDocument()
    await waitFor(() => expect(campoCantidadActual()).toHaveValue('10'))
  })
})
