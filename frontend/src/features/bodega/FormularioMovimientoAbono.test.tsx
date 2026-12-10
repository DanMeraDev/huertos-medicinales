import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { http, HttpResponse } from 'msw'
import { MemoryRouter } from 'react-router'
import { server } from '../../test/mocks/server'
import { FormularioMovimientoAbono } from './FormularioMovimientoAbono'

function renderizar() {
  render(
    <MemoryRouter>
      <FormularioMovimientoAbono modo="INGRESO" />
    </MemoryRouter>,
  )
}

function campoCategoria() {
  return screen.getByLabelText('Categoría')
}

function campoNombre() {
  return screen.getByRole('combobox', { name: 'Nombre' })
}

function campoUnidad() {
  return screen.getByLabelText('Unidad')
}

function campoDescripcion() {
  return screen.getByLabelText('Descripción')
}

function campoCantidadActual() {
  return screen.getByLabelText('Cantidad actual')
}

function campoCantidadIngreso() {
  return screen.getByLabelText('Cantidad de ingreso')
}

async function escribirAbono(nombre: string) {
  await userEvent.selectOptions(campoCategoria(), 'ABONO_ORGANICO')
  await userEvent.type(campoNombre(), nombre)
}

async function elegirBokashi() {
  await escribirAbono('bok')
  await userEvent.click(await screen.findByRole('option', { name: 'Bokashi' }))
}

async function registrar() {
  await userEvent.click(screen.getByRole('button', { name: 'Registrar ingreso' }))
}

describe('FormularioMovimientoAbono', () => {
  it('habilita solo categoría y nombre al inicio y desbloquea los demás al escribir un nombre nuevo', async () => {
    renderizar()

    expect(campoCategoria()).toBeEnabled()
    expect(campoNombre()).toBeEnabled()
    expect(campoUnidad()).toBeDisabled()
    expect(campoDescripcion()).toBeDisabled()
    expect(campoCantidadActual()).toBeDisabled()
    expect(campoCantidadIngreso()).toBeDisabled()

    await escribirAbono('Humus de lombriz')

    expect(campoUnidad()).toBeEnabled()
    expect(campoUnidad()).toHaveValue('KILOGRAMOS')
    expect(campoDescripcion()).toBeEnabled()
    expect(campoCantidadActual()).toBeEnabled()
    expect(campoCantidadActual()).toHaveValue('0 kg')
    expect(campoCantidadIngreso()).toBeEnabled()
    expect(screen.getByText('Nuevo abono')).toBeInTheDocument()
    expect(
      screen.getByText('La unidad se define al crear el registro y no cambia después (kg para sólidos, L para líquidos)'),
    ).toBeInTheDocument()
  })

  it('al cambiar la categoría limpia el nombre y vuelve a bloquear los demás campos', async () => {
    renderizar()
    await escribirAbono('Bokashi')

    await userEvent.selectOptions(campoCategoria(), 'COMPOST')

    expect(campoNombre()).toHaveValue('')
    expect(campoUnidad()).toBeDisabled()
    expect(campoDescripcion()).toBeDisabled()
    expect(campoCantidadActual()).toBeDisabled()
    expect(campoCantidadIngreso()).toBeDisabled()
  })

  it('al elegir un abono existente muestra unidad y descripción solo lectura y suma decimales con coma o punto', async () => {
    renderizar()
    await elegirBokashi()

    expect(campoNombre()).toHaveValue('Bokashi')
    expect(campoUnidad()).toBeDisabled()
    expect(campoUnidad()).toHaveValue('KILOGRAMOS')
    expect(campoDescripcion()).toHaveAttribute('readonly')
    expect(campoDescripcion()).toHaveValue('Abono fermentado de uso general')
    expect(campoCantidadActual()).toHaveValue('25 kg')
    expect(screen.queryByText('Nuevo abono')).not.toBeInTheDocument()

    await userEvent.type(campoCantidadIngreso(), '10,5')
    expect(screen.getByText('Quedarán 35.5 kg en bodega')).toBeInTheDocument()

    await registrar()

    expect(await screen.findByText('Ingreso registrado: Bokashi, 35.5 kg en bodega')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Ver inventario' })).toHaveAttribute(
      'href',
      '/bodega/inventario?pestana=abonos',
    )
  })

  it('crea un abono nuevo con unidad en litros y muestra la notificación de registro', async () => {
    renderizar()
    await escribirAbono('Purín de ortiga')
    await userEvent.selectOptions(campoUnidad(), 'LITROS')
    await userEvent.type(campoDescripcion(), 'Extracto líquido fermentado')
    await userEvent.type(campoCantidadIngreso(), '20')

    expect(screen.getByText('Quedarán 20 L en bodega')).toBeInTheDocument()
    await registrar()

    expect(await screen.findByText('Purín de ortiga registrado en bodega: 20 L')).toBeInTheDocument()
  })

  it('muestra confirmación de nombre parecido antes de crear un abono nuevo', async () => {
    renderizar()
    await escribirAbono('Bokashis')
    await userEvent.type(campoCantidadIngreso(), '5')

    await registrar()

    expect(await screen.findByRole('dialog')).toHaveTextContent('Ya tienes registrado algo parecido: Bokashi')
    expect(screen.getByRole('button', { name: 'Usar Bokashi' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Sí, es distinto' })).toBeInTheDocument()

    await userEvent.click(screen.getByRole('button', { name: 'Usar Bokashi' }))
    await waitFor(() => expect(campoNombre()).toHaveValue('Bokashi'))
  })

  it('muestra junto a cada campo los errores de validación del back sin borrar datos', async () => {
    renderizar()

    await registrar()

    expect(await screen.findByText('La categoría es obligatoria')).toBeInTheDocument()
    expect(screen.getByText('El nombre del abono o compost es obligatorio')).toBeInTheDocument()
    expect(screen.getByText('La cantidad de ingreso es obligatoria')).toBeInTheDocument()
  })

  it('muestra el error 409 del back como notificación conservando los datos', async () => {
    server.use(
      http.post('*/api/bodega/abonos/ingresos', () =>
        HttpResponse.json(
          { detail: 'Este abono se acaba de registrar. Vuelve a buscarlo para sumar el ingreso' },
          { status: 409 },
        ),
      ),
    )
    renderizar()
    await escribirAbono('Humus nuevo')
    await userEvent.type(campoCantidadIngreso(), '4.5')

    await registrar()

    expect(await screen.findByRole('alert')).toHaveTextContent(
      'Este abono se acaba de registrar. Vuelve a buscarlo para sumar el ingreso',
    )
    expect(campoNombre()).toHaveValue('Humus nuevo')
    expect(campoCantidadIngreso()).toHaveValue('4.5')
  })
})

describe('FormularioMovimientoAbono en modo REDUCCION', () => {
  function renderizarReduccion() {
    render(
      <MemoryRouter>
        <FormularioMovimientoAbono modo="REDUCCION" />
      </MemoryRouter>,
    )
  }

  function campoCantidadReducir() {
    return screen.getByLabelText('Cantidad a reducir')
  }

  async function pulsarReducir() {
    await userEvent.click(screen.getByRole('button', { name: 'Reducir cantidad' }))
  }

  it('mantiene unidad, descripción y cantidades bloqueadas hasta elegir de la lista y no muestra "Nuevo abono"', async () => {
    renderizarReduccion()

    expect(campoUnidad()).toBeDisabled()
    expect(campoDescripcion()).toBeDisabled()
    expect(campoCantidadActual()).toBeDisabled()
    expect(campoCantidadReducir()).toBeDisabled()

    await escribirAbono('Humus nuevo')

    expect(screen.queryByText('Nuevo abono')).not.toBeInTheDocument()
    expect(campoUnidad()).toBeDisabled()
    expect(campoCantidadActual()).toBeDisabled()
    expect(campoCantidadReducir()).toBeDisabled()

    await userEvent.selectOptions(campoCategoria(), 'COMPOST')
    expect(campoNombre()).toHaveValue('')
    expect(campoCantidadActual()).toBeDisabled()
  })

  it('exige elegir un abono o compost de la lista al enviar', async () => {
    renderizarReduccion()

    await escribirAbono('Bokashi')
    await pulsarReducir()

    expect(await screen.findByText('Elige un abono o compost de la lista')).toBeInTheDocument()
  })

  it('bloquea la cantidad a reducir si el abono tiene cantidad 0', async () => {
    renderizarReduccion()

    await userEvent.selectOptions(campoCategoria(), 'ABONO_ORGANICO')
    await userEvent.type(campoNombre(), 'est')
    await userEvent.click(await screen.findByRole('option', { name: 'Estiércol seco' }))

    expect(campoCantidadActual()).toHaveValue('0 kg')
    expect(campoCantidadReducir()).toBeDisabled()
    expect(screen.getByText('No hay cantidad en bodega para reducir')).toBeInTheDocument()
  })

  it('muestra unidad y descripción solo lectura, acepta coma y punto, confirma/cancela y notifica', async () => {
    renderizarReduccion()
    await elegirBokashi()

    expect(campoUnidad()).toBeDisabled()
    expect(campoUnidad()).toHaveValue('KILOGRAMOS')
    expect(campoDescripcion()).toHaveAttribute('readonly')
    expect(campoDescripcion()).toHaveValue('Abono fermentado de uso general')
    expect(campoCantidadActual()).toHaveValue('25 kg')

    await userEvent.type(campoCantidadReducir(), '5,25')
    expect(screen.getByText('Quedarán 19.75 kg en bodega')).toBeInTheDocument()

    await pulsarReducir()
    expect(screen.getByRole('dialog')).toHaveTextContent('¿Reducir 5.25 kg de Bokashi? Quedarán 19.75 kg en bodega.')

    await userEvent.click(screen.getByRole('button', { name: 'Cancelar' }))
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
    expect(campoNombre()).toHaveValue('Bokashi')
    expect(campoCantidadReducir()).toHaveValue('5,25')

    await pulsarReducir()
    await userEvent.click(screen.getByRole('button', { name: 'Confirmar' }))

    expect(await screen.findByText('Cantidad reducida: Bokashi, 19.75 kg en bodega')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Ver inventario' })).toHaveAttribute(
      'href',
      '/bodega/inventario?pestana=abonos',
    )
    expect(campoCategoria()).toHaveValue('')
    expect(campoNombre()).toHaveValue('')
  })

  it('si el back responde 400 por superar la cantidad actual muestra el error y actualiza la cantidad real', async () => {
    server.use(
      http.get('*/api/bodega/abonos/coincidencias', ({ request }) => {
        const texto = new URL(request.url).searchParams.get('texto') ?? ''
        const cantidad = texto === 'Bokashi' ? 10 : 25
        return HttpResponse.json([
          {
            id: 1,
            comunidadId: 1,
            categoria: 'ABONO_ORGANICO',
            nombre: 'Bokashi',
            unidad: 'KILOGRAMOS',
            descripcion: 'Abono fermentado de uso general',
            cantidad,
            actualizadoEn: '2026-12-01T09:30:00',
          },
        ])
      }),
      http.post('*/api/bodega/abonos/:id/reducciones', () =>
        HttpResponse.json(
          { detail: 'Solo hay 10 kg en bodega. No se puede reducir más de esa cantidad' },
          { status: 400 },
        ),
      ),
    )

    renderizarReduccion()
    await elegirBokashi()
    await userEvent.type(campoCantidadReducir(), '15')
    await pulsarReducir()
    await userEvent.click(screen.getByRole('button', { name: 'Confirmar' }))

    expect(
      await screen.findByText('Solo hay 10 kg en bodega. No se puede reducir más de esa cantidad'),
    ).toBeInTheDocument()
    await waitFor(() => expect(campoCantidadActual()).toHaveValue('10 kg'))
  })
})
